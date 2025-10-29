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
        int id = ctx.pathParamAsClass("id", Integer.class).check(this::validatePrimaryKey, "Not a valid key").get();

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
        // Optional: support ?category=... (keeps DAO unchanged)
        String categoryFilter = ctx.queryParam("category");
        var all = dao.readAll();

        if (categoryFilter == null || categoryFilter.isBlank()) {
            ctx.res().setStatus(200);
            ctx.json(all, TripDTO.class);
            return;
        }

        String wanted = categoryFilter.trim().toLowerCase();
        var filtered = all.stream()
                .filter(t -> {
                    String c = safeString(getCategory(t));
                    return !c.isEmpty() && c.equals(wanted);
                })
                .toList();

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
            // On failure/timeout just return empty array; controller still returns 200 with packingItems: []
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
