
package integration;

import io.restassured.common.mapper.TypeRef;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class SecurityApiTest extends BaseApiTest {

    // Change this if your login route is different (e.g. "/login")
    private static final String LOGIN_PATH = "/auth/login";

    private String login(String username, String password) {
        Map<String, Object> body = Map.of("username", username, "password", password);

        Map<String, Object> json =
                given().contentType("application/json").body(body)
                        .when().post(LOGIN_PATH)
                        .then().statusCode(200)
                        .extract().as(new TypeRef<Map<String, Object>>(){});

        Object tok = json.get("token");
        if (tok == null) tok = json.get("jwt");
        if (tok == null) tok = json.get("access_token");
        return String.valueOf(tok);
    }

    @Test
    void login_returnsJwt_ok() {
        String token = login("admin", "test123");
        // crude check: looks like a JWT
        org.junit.jupiter.api.Assertions.assertEquals(3, token.split("\\.").length);
    }

    @Test
    void admin_can_create_trip_201() {
        String token = login("admin", "test123");

        given().contentType("application/json")
                .header("Authorization", "Bearer " + token)
                .body(Map.of(
                        "tripName", "Secured Trip",
                        "category", "beach"
                ))
                .when().post("/trips")
                .then().statusCode(anyOf(is(201), is(200)));
    }

    @Test
    void user_cannot_create_trip_denied() {
        String token = login("user", "test123");

        given().contentType("application/json")
                .header("Authorization", "Bearer " + token)
                .body(Map.of("tripName", "Nope", "category", "beach"))
                .when().post("/trips")
                .then().statusCode(anyOf(is(401), is(403)));
    }


    @Test
    void missing_token_on_protected_endpoint_401() {
        given().contentType("application/json")
                .body(Map.of(
                        "tripName", "Nope",
                        "category", "beach"
                ))
                .when().post("/trips")
                .then().statusCode(401);
    }

    @Test
    void invalid_token_401() {
        given().contentType("application/json")
                .header("Authorization", "Bearer " + "this.is.not.valid")
                .body(Map.of("tripName", "Nope", "category", "beach"))
                .when().post("/trips")
                .then().statusCode(401);
    }
}
