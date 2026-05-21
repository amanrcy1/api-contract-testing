package com.portfolio.api.tests;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * JSON Schema validation tests for Reqres.in API responses.
 * Validates response structures against defined JSON Schema draft-07 definitions.
 */
@DisplayName("Schema Validation Tests")
class SchemaValidationTest {

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = "https://reqres.in";
    }

    @Test
    @DisplayName("GET /api/users/2 - Response should match user-response-schema.json")
    void getSingleUser_shouldMatchUserResponseSchema() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/users/2")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/user-response-schema.json"));
    }

    @Test
    @DisplayName("GET /api/users?page=1 - Response should match user-list-response-schema.json")
    void getUserList_shouldMatchUserListResponseSchema() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get("/api/users?page=1")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/user-list-response-schema.json"));
    }

    @Test
    @DisplayName("POST /api/users - Response should match create-user-response-schema.json")
    void createUser_shouldMatchCreateUserResponseSchema() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"name\":\"Schema Test User\",\"job\":\"Validator\"}")
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .body(matchesJsonSchemaInClasspath("schemas/create-user-response-schema.json"));
    }
}
