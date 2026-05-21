package com.portfolio.api.contracts.consumer;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import io.restassured.RestAssured;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Consumer-driven contract tests for the UserService API.
 * 
 * These tests define the expectations that the UserConsumer has
 * of the UserService provider. Pact files are generated to the
 * pacts/ directory and can be used for provider verification.
 */
@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "UserService")
public class UserServiceConsumerTest {

    /**
     * Interaction 1: Consumer expects to retrieve a single user by ID.
     * GET /api/users/2 should return user data with id, email, first_name, last_name.
     */
    @Pact(consumer = "UserConsumer")
    public V4Pact getUserByIdPact(PactDslWithProvider builder) {
        return builder
            .given("a user with ID 2 exists")
            .uponReceiving("a request to get user by ID")
                .path("/api/users/2")
                .method("GET")
            .willRespondWith()
                .status(200)
                .headers(java.util.Map.of("Content-Type", "application/json; charset=utf-8"))
                .body(new PactDslJsonBody()
                    .object("data")
                        .integerType("id", 2)
                        .stringType("email", "janet.weaver@reqres.in")
                        .stringType("first_name", "Janet")
                        .stringType("last_name", "Weaver")
                        .stringType("avatar", "https://reqres.in/img/faces/2-image.jpg")
                    .closeObject()
                    .object("support")
                        .stringType("url")
                        .stringType("text")
                    .closeObject()
                )
            .toPact(V4Pact.class);
    }

    /**
     * Interaction 2: Consumer expects to create a new user.
     * POST /api/users should return 201 with id and createdAt.
     */
    @Pact(consumer = "UserConsumer")
    public V4Pact createUserPact(PactDslWithProvider builder) {
        return builder
            .given("the user service is available")
            .uponReceiving("a request to create a new user")
                .path("/api/users")
                .method("POST")
                .headers(java.util.Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringType("name", "John Doe")
                    .stringType("job", "QA Engineer")
                )
            .willRespondWith()
                .status(201)
                .headers(java.util.Map.of("Content-Type", "application/json; charset=utf-8"))
                .body(new PactDslJsonBody()
                    .stringType("name", "John Doe")
                    .stringType("job", "QA Engineer")
                    .stringType("id")
                    .stringType("createdAt")
                )
            .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "getUserByIdPact")
    void testGetUserById(MockServer mockServer) {
        given()
            .baseUri(mockServer.getUrl())
        .when()
            .get("/api/users/2")
        .then()
            .statusCode(200)
            .body("data.id", equalTo(2))
            .body("data.email", notNullValue())
            .body("data.first_name", notNullValue())
            .body("data.last_name", notNullValue());
    }

    @Test
    @PactTestFor(pactMethod = "createUserPact")
    void testCreateUser(MockServer mockServer) {
        given()
            .baseUri(mockServer.getUrl())
            .contentType("application/json")
            .body("{\"name\": \"John Doe\", \"job\": \"QA Engineer\"}")
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("createdAt", notNullValue())
            .body("name", equalTo("John Doe"))
            .body("job", equalTo("QA Engineer"));
    }
}
