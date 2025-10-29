package app.controllers.impl;

import app.config.HibernateConfig;
import app.controllers.IController;
import app.daos.impl.TripDAO;
import app.dtos.TripDTO;
import io.javalin.http.Context;
import jakarta.persistence.EntityManagerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;

public class TripController implements IController<TripDTO, Integer> {

    private final TripDAO dao;

    public TripController() {
        EntityManagerFactory emf = HibernateConfig.getEntityManagerFactory();
        this.dao = TripDAO.getInstance(emf);
    }

    // ====== IController methods (CRUD) ======

    @Override
    public void read(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .get();

        TripDTO tripDTO = dao.read(id);
        if (tripDTO == null) {
            ctx.status(404);
            return;
        }

        // Include packing items (as brief requires) without changing your DTO:
        String category = safeString(getCategory(tripDTO));
        List<Map<String, Object>> packingItems = category.isEmpty() ? List.of() : fetchPackingItems(category);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("trip", tripDTO);
        payload.put("packingItems", packingItems);

        ctx.res().setStatus(200);
        ctx.json(payload);
    }

    @Override
    public void readAll(Context ctx) {
        String category = ctx.queryParam("category");

        if (category == null || category.isBlank()) {
            var all = dao.readAll();
            ctx.res().setStatus(200);
            ctx.json(all, TripDTO.class);
            return;
        }

        var filtered = dao.readAllByCategory(category.trim());
        ctx.res().setStatus(200);
        ctx.json(filtered, TripDTO.class);
    }

    @Override
    public void create(Context ctx) {
        TripDTO jsonRequest = ctx.bodyAsClass(TripDTO.class);
        TripDTO tripDTO = dao.create(jsonRequest);
        ctx.res().setStatus(201);
        ctx.json(tripDTO, TripDTO.class);
    }

    @Override
    public void update(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        TripDTO tripDTO = dao.update(id, validateEntity(ctx));
        if (tripDTO == null) {
            ctx.status(404);
            return;
        }
        ctx.res().setStatus(200);
        ctx.json(tripDTO, TripDTO.class);
    }

    @Override
    public void delete(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid id").get();
        dao.delete(id);
        ctx.res().setStatus(204);
    }

    @Override
    public boolean validatePrimaryKey(Integer integer) {
        return dao.validatePrimaryKey(integer);
    }

    @Override
    public TripDTO validateEntity(Context ctx) {
        return ctx.bodyValidator(TripDTO.class)
                .check(s -> s.getTripName() != null && !s.getTripName().isEmpty(), "Trip name must be set")
                .check(s -> s.getCategory() != null, "Category must be set")
                .get();
    }

    // ====== Extra handlers for US-3 ======

    // PUT /trips/{tripId}/guides/{guideId}  (link existing guide to trip)
    public void linkGuide(Context ctx) {
        int tripId = ctx.pathParamAsClass("tripId", Integer.class).check(this::validatePrimaryKey, "Invalid trip id").get();
        int guideId = ctx.pathParamAsClass("guideId", Integer.class).get(); // guide validation happens in DAO link

        dao.linkGuideToTrip(tripId, guideId);
        ctx.res().setStatus(204);
    }

    // GET /trips/guides/totalprice
    public void totalPricePerGuide(Context ctx) {
        var data = dao.totalPricePerGuide();
        ctx.res().setStatus(200);
        ctx.json(data);
    }

    // GET /trips/{id}/packing  -> returns the list of items from the external API
    public void packing(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Not a valid key")
                .get();

        TripDTO dto = dao.read(id);
        if (dto == null) {
            ctx.status(404);
            return;
        }

        String category = safeString(getCategory(dto));
        if (category.isEmpty()) {
            ctx.res().setStatus(200);
            ctx.json(java.util.List.of());
            return;
        }

        var items = fetchPackingItems(category);
        ctx.res().setStatus(200);
        ctx.json(items);  // forwards fields: name, weightInGrams, quantity, description, category, buyingOptions[]
    }


    // GET /trips/{id}/packing/weight
    public void packingWeight(Context ctx) {
        int id = ctx.pathParamAsClass("id", Integer.class)
                .check(this::validatePrimaryKey, "Not a valid key")
                .get();

        TripDTO dto = dao.read(id);
        if (dto == null) {
            ctx.status(404);
            return;
        }

        String category = safeString(getCategory(dto));
        if (category.isEmpty()) {
            // No category -> weight 0 (simple MVP behavior)
            ctx.res().setStatus(200);
            ctx.json(Map.of("tripId", id, "totalWeightInGrams", 0L));
            return;
        }

        List<Map<String, Object>> items = fetchPackingItems(category);

        long total = 0L;
        for (Map<String, Object> it : items) {
            Number w = asNumber(it.get("weightInGrams")); // may be null/missing
            Number q = asNumber(it.get("quantity"));      // may be null/missing
            long weight = (w == null ? 0L : w.longValue());
            long qty    = (q == null ? 1L : q.longValue());
            total += weight * qty;
        }

        ctx.res().setStatus(200);
        ctx.json(Map.of("tripId", id, "totalWeightInGrams", total));
    }

    // helper: safely coerce to Number
    private static Number asNumber(Object o) {
        if (o instanceof Number) return (Number) o;
        if (o == null) return null;
        try { return Long.parseLong(String.valueOf(o)); } catch (Exception e) { return null; }
    }


    // ====== Packing API (inline) ======
    private static final String PACKING_BASE = "https://packingapi.cphbusinessapps.dk/packinglist/";
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    private static final ObjectMapper OM = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private static List<Map<String, Object>> fetchPackingItems(String category) {
        try {
            HttpRequest req = HttpRequest.newBuilder(URI.create(PACKING_BASE + category.toLowerCase()))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();
            HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() < 200 || resp.statusCode() >= 300) return List.of();

            JsonNode root = OM.readTree(resp.body());
            JsonNode items = root.get("items");
            if (items == null || !items.isArray()) return List.of();

            List<Map<String, Object>> out = new ArrayList<>();
            items.forEach(n -> out.add(OM.convertValue(n, Map.class)));
            return out;
        } catch (Exception e) {
            return List.of();
        }
    }

    private static String safeString(String s) {
        return s == null ? "" : s.trim();
    }

    // Use reflection to avoid breaking if your TripDTO names change while you refactor template fields.
    private static String getCategory(TripDTO dto) {
        try {
            var m = dto.getClass().getMethod("getCategory");
            Object val = m.invoke(dto);
            return val == null ? null : String.valueOf(val);
        } catch (Exception ignore) {
            return null;
        }
    }
}
