package com.portfolio.api.tests;

import com.portfolio.api.utils.TestDataBuilder;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * REST Assured API tests for User endpoints on Reqres.in.
 * Covers GET, POST, and PUT operations with both success and error responses.
 */
@DisplayName("User API Tests")
class UserApiTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://reqres.in";
    }

    @Test
    @DisplayName("GET /api/users/2 - Should return user details with 200 status")
    void getExistingUser_shouldReturn200WithUserData() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/users/2")
        .then()
            .statusCode(200)
            .body("data.id", equalTo(2))
            .body("data.email", notNullValue())
            .body("data.first_name", notNullValue())
            .body("data.last_name", notNullValue())
            .body("data.avatar", startsWith("https://"));
    }

    @Test
    @DisplayName("GET /api/users/999 - Should return 404 for non-existent user")
    void getNonExistentUser_shouldReturn404() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/users/999")
        .then()
            .statusCode(404)
            .body(equalTo("{}"));
    }

    @Test
    @DisplayName("POST /api/users - Should create a new user and return 201")
    void createUser_shouldReturn201WithCreatedUser() {
        TestDataBuilder.User user = TestDataBuilder.aUser()
            .withName("John Doe")
            .withJob("QA Engineer")
            .build();

        given()
            .contentType(ContentType.JSON)
            .body(String.format("{\"name\":\"%s\",\"job\":\"%s\"}", user.name(), user.job()))
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .body("name", equalTo("John Doe"))
            .body("job", equalTo("QA Engineer"))
            .body("id", notNullValue())
            .body("createdAt", notNullValue());
    }

    @Test
    @DisplayName("PUT /api/users/2 - Should update user and return 200 with updatedAt")
    void updateUser_shouldReturn200WithUpdatedTimestamp() {
        TestDataBuilder.User user = TestDataBuilder.aUser()
            .withName("Jane Updated")
            .withJob("Senior QA Engineer")
            .build();

        given()
            .contentType(ContentType.JSON)
            .body(String.format("{\"name\":\"%s\",\"job\":\"%s\"}", user.name(), user.job()))
        .when()
            .put("/api/users/2")
        .then()
            .statusCode(200)
            .body("name", equalTo("Jane Updated"))
            .body("job", equalTo("Senior QA Engineer"))
            .body("updatedAt", notNullValue());
    }
}
