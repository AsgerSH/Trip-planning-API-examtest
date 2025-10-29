package integration;
import io.restassured.common.mapper.TypeRef;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class GuideApiTest extends BaseApiTest {

    @Test
    void getAllGuides_ok() {
        given()
                .when().get("/guides")
                .then().statusCode(200)
                .body("size()", greaterThan(0));
    }

    @Test
    void getGuideById_ok() {
        // fetch first existing guide id (robust to DTO field names)
        List<Map<String, Object>> guides =
                given().when().get("/guides")
                        .then().statusCode(200)
                        .extract().as(new TypeRef<List<Map<String, Object>>>(){});

        // We expect Populator to have inserted at least one
        Integer id = extractId(guides.get(0));

        given()
                .when().get("/guides/{id}", id)
                .then().statusCode(200)
                .body("templateId", anyOf(nullValue(), equalTo(id))) // tolerate naming
                .body("guideId", anyOf(nullValue(), equalTo(id)))
                .body("id", anyOf(nullValue(), equalTo(id)));
    }

    // -------- helper to cope with DTO naming differences --------
    private static Integer extractId(Map<String, Object> m) {
        Object v = firstNonNull(
                m.get("guideId"),
                m.get("templateId"),
                m.get("id")
        );
        if (v instanceof Number n) return n.intValue();
        return Integer.valueOf(String.valueOf(v));
    }

    private static Object firstNonNull(Object... values) {
        for (Object v : values) if (v != null) return v;
        throw new IllegalStateException("No id-like field found in DTO");
    }

    @Test
    void updateGuide_unauthorized() {
        Integer id = given().when().get("/guides").then().extract().path("[0].templateId");
        if (id == null) id = given().when().get("/guides").then().extract().path("[0].guideId");
        if (id == null) id = given().when().get("/guides").then().extract().path("[0].id");

        given().contentType("application/json")
                .body("{\"templateName\":\"Updated Guide\"}")
                .when().put("/guides/{id}", id)
                .then().statusCode(anyOf(is(401), is(403)));
    }

    @Test
    void deleteGuide_unauthorized() {
        Integer id = given().when().get("/guides").then().extract().path("[0].templateId");
        if (id == null) id = given().when().get("/guides").then().extract().path("[0].guideId");
        if (id == null) id = given().when().get("/guides").then().extract().path("[0].id");

        given()
                .when().delete("/guides/{id}", id)
                .then().statusCode(anyOf(is(401), is(403)));
    }

}
