package com.portfolio.api.tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * REST Assured API tests for order-related and additional user endpoints on Reqres.in.
 * Covers GET with pagination, DELETE, and error scenarios for registration.
 */
@DisplayName("Order API Tests")
class OrderApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://reqres.in";
    }

    @Test
    @DisplayName("GET /api/users?page=2 - Should return paginated user list with 200 status")
    void getUsersPage2_shouldReturn200WithPaginationData() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("page", 2)
        .when()
            .get("/api/users")
        .then()
            .statusCode(200)
            .body("page", equalTo(2))
            .body("per_page", greaterThan(0))
            .body("total", greaterThan(0))
            .body("data", hasSize(greaterThan(0)))
            .body("data[0].id", notNullValue())
            .body("data[0].email", notNullValue());
    }

    @Test
    @DisplayName("DELETE /api/users/2 - Should return 204 No Content")
    void deleteUser_shouldReturn204NoContent() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .delete("/api/users/2")
        .then()
            .statusCode(204);
    }

    @Test
    @DisplayName("POST /api/register - Should return 400 when password is missing")
    void registerWithMissingPassword_shouldReturn400WithError() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"eve.holt@reqres.in\"}")
        .when()
            .post("/api/register")
        .then()
            .statusCode(400)
            .body("error", equalTo("Missing password"));
    }
}
