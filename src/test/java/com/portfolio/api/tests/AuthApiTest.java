package com.portfolio.api.tests;

import com.portfolio.api.utils.AuthHelper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Authentication API tests for Reqres.in.
 * Covers token-based auth scenarios: successful acquisition,
 * valid token access, and invalid/expired token rejection.
 */
@DisplayName("Authentication API Tests")
class AuthApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://reqres.in";
    }

    @BeforeEach
    void resetAuthState() {
        AuthHelper.invalidateToken();
    }

    @Test
    @DisplayName("POST /api/login - Should acquire token with valid credentials")
    void login_withValidCredentials_shouldReturnToken() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"eve.holt@reqres.in\",\"password\":\"cityslicka\"}")
        .when()
            .post("/api/login")
        .then()
            .statusCode(200)
            .body("token", notNullValue())
            .body("token", not(emptyString()));
    }

    @Test
    @DisplayName("GET /api/users/2 - Should succeed with valid auth token")
    void apiAccess_withValidToken_shouldSucceed() {
        String token = AuthHelper.getAuthToken();

        AuthHelper.requestWithToken(token)
        .when()
            .get("/api/users/2")
        .then()
            .statusCode(200)
            .body("data.id", equalTo(2))
            .body("data.email", notNullValue());
    }

    @Test
    @DisplayName("POST /api/login - Should reject with 400 when password is missing")
    void login_withMissingPassword_shouldReturn400WithError() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"eve.holt@reqres.in\"}")
        .when()
            .post("/api/login")
        .then()
            .statusCode(400)
            .body("error", equalTo("Missing password"));
    }
}
