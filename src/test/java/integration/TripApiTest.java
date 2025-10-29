package integration;
import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class TripApiTest extends BaseApiTest {

    @Test
    void getAllTrips_ok() {
        given()
        .when().get("/trips")
        .then().statusCode(200)
               .body("size()", greaterThan(0));
    }

    @Test
    void filterByCategory_ok() {
        given().queryParam("category", "beach")
        .when().get("/trips")
        .then().statusCode(200)
               .body("$", instanceOf(java.util.List.class));
               // (Don’t assert non-empty—external/populator may vary)
    }

    @Test
    void packingItemsEndpoint_ok() {
        Integer id = given().when().get("/trips").then().extract().path("[0].tripId");
        given()
        .when().get("/trips/{id}/packing", id)
        .then().statusCode(200)
               .body("$", instanceOf(java.util.List.class));
    }

    @Test
    void packingWeightEndpoint_ok() {
        Integer id = given().when().get("/trips").then().extract().path("[0].tripId");
        given()
        .when().get("/trips/{id}/packing/weight", id)
        .then().statusCode(200)
               .body("tripId", equalTo(id))
               .body("totalWeightInGrams", anyOf(
                   instanceOf(Integer.class), instanceOf(Long.class),
                   instanceOf(Float.class), instanceOf(Double.class)
               ));
    }

    @Test
    void totalPricePerGuide_ok() {
        given()
        .when().get("/trips/guides/totalprice")
        .then().statusCode(200)
               .body("$", instanceOf(java.util.List.class));
    }

    @Test
    void read_missingTrip_404() {
        given()
        .when().get("/trips/{id}", 999999)
        .then().statusCode(404);
    }

    // Writes should be forbidden/unauthorized until US-8 (JWT)
    @Test
    void createTrip_unauthorized() {
        given().body("{\"tripName\":\"X\",\"category\":\"beach\"}")
               .contentType("application/json")
        .when().post("/trips")
        .then().statusCode(anyOf(is(401), is(403)));
    }

    // Trip-by-ID includes packing data

    @Test
    void getTripById_includesPackingArray_ok() {
        // Get a real id from /trips (robust to DTO id field names)
        var trips = given().when().get("/trips")
                .then().statusCode(200)
                .extract().as(new io.restassured.common.mapper.TypeRef<java.util.List<java.util.Map<String,Object>>>(){});

        Integer id = extractId(trips.get(0)); // helper below

        given()
                .when().get("/trips/{id}", id)
                .then().statusCode(200)
                .body("trip", org.hamcrest.Matchers.notNullValue())
                .body("packingItems", org.hamcrest.Matchers.notNullValue())
                .body("packingItems", org.hamcrest.Matchers.instanceOf(java.util.List.class));
    }

    // --- helper (put inside the same test class) ---
    private static Integer extractId(java.util.Map<String,Object> m) {
        Object v = firstNonNull(m.get("tripId"), m.get("templateId"), m.get("id"));
        if (v instanceof Number n) return n.intValue();
        return Integer.valueOf(String.valueOf(v));
    }
    private static Object firstNonNull(Object... vs) {
        for (Object v : vs) if (v != null) return v;
        throw new IllegalStateException("No id-like field on TripDTO");
    }

    @Test
    void updateTrip_unauthorized() {
        Integer id = given().when().get("/trips").then().extract().path("[0].tripId");
        given()
                .contentType("application/json")
                .body("{\"tripName\":\"Updated\",\"category\":\"beach\"}")
                .when().put("/trips/{id}", id)
                .then().statusCode(anyOf(is(401), is(403)));
    }

    @Test
    void deleteTrip_unauthorized() {
        Integer id = given().when().get("/trips").then().extract().path("[0].tripId");
        given()
                .when().delete("/trips/{id}", id)
                .then().statusCode(anyOf(is(401), is(403)));
    }

    @Test
    void linkGuide_unauthorized() {
        // pick existing ids safely
        Integer tripId = given().when().get("/trips").then().extract().path("[0].tripId");
        Integer guideId = given().when().get("/guides").then().extract().path("[0].templateId"); // or guideId/id depending on DTO
        if (guideId == null) guideId = given().when().get("/guides").then().extract().path("[0].guideId");
        if (guideId == null) guideId = given().when().get("/guides").then().extract().path("[0].id");

        given()
                .when().put("/trips/{tripId}/guides/{guideId}", tripId, guideId)
                .then().statusCode(anyOf(is(401), is(403)));
    }


}
