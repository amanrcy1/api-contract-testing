package com.portfolio.api.utils;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static io.restassured.RestAssured.given;

/**
 * Authentication utility for API tests.
 * Handles token acquisition from Reqres.in and provides
 * authenticated request specifications with Bearer token.
 * Implements token caching to avoid repeated auth calls.
 */
public class AuthHelper {

    private static final Logger LOG = LoggerFactory.getLogger(AuthHelper.class);
    private static final String BASE_URL = "https://reqres.in";
    private static final String LOGIN_ENDPOINT = "/api/login";

    // Valid credentials for Reqres.in (documented in their API)
    private static final String DEFAULT_EMAIL = "eve.holt@reqres.in";
    private static final String DEFAULT_PASSWORD = "cityslicka";

    // Cached token to avoid repeated auth calls
    private static String cachedToken;
    private static long tokenTimestamp;
    private static final long TOKEN_TTL_MS = 300_000; // 5 minutes cache

    /**
     * Acquires an authentication token from Reqres.in POST /api/login.
     * Uses default valid credentials.
     *
     * @return the authentication token string
     */
    public static String getAuthToken() {
        return getAuthToken(DEFAULT_EMAIL, DEFAULT_PASSWORD);
    }

    /**
     * Acquires an authentication token from Reqres.in POST /api/login.
     *
     * @param email    the user email
     * @param password the user password
     * @return the authentication token string
     */
    public static String getAuthToken(String email, String password) {
        if (isCachedTokenValid()) {
            LOG.debug("Using cached auth token");
            return cachedToken;
        }

        LOG.info("Acquiring new auth token from {}{}", BASE_URL, LOGIN_ENDPOINT);

        Response response = given()
                .baseUri(BASE_URL)
                .contentType("application/json")
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\"}", email, password))
                .when()
                .post(LOGIN_ENDPOINT);

        if (response.statusCode() == 200) {
            cachedToken = response.jsonPath().getString("token");
            tokenTimestamp = System.currentTimeMillis();
            LOG.info("Auth token acquired successfully");
            return cachedToken;
        } else {
            String error = response.jsonPath().getString("error");
            LOG.error("Failed to acquire auth token: {} - {}", response.statusCode(), error);
            throw new RuntimeException("Authentication failed: " + error);
        }
    }

    /**
     * Creates an authenticated RequestSpecification with Bearer token.
     * Automatically acquires a token if not cached.
     *
     * @return a RequestSpecification pre-configured with auth header and base URI
     */
    public static RequestSpecification authenticatedRequest() {
        String token = getAuthToken();
        return given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .contentType("application/json");
    }

    /**
     * Creates an authenticated RequestSpecification with a specific token.
     * Useful for testing invalid/expired token scenarios.
     *
     * @param token the token to use in the Authorization header
     * @return a RequestSpecification pre-configured with the provided token
     */
    public static RequestSpecification requestWithToken(String token) {
        return given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .contentType("application/json");
    }

    /**
     * Creates a base RequestSpecification without authentication.
     *
     * @return a RequestSpecification with base URI and content type set
     */
    public static RequestSpecification unauthenticatedRequest() {
        return given()
                .baseUri(BASE_URL)
                .contentType("application/json");
    }

    /**
     * Invalidates the cached token, forcing a fresh acquisition on next call.
     */
    public static void invalidateToken() {
        cachedToken = null;
        tokenTimestamp = 0;
        LOG.info("Auth token cache invalidated");
    }

    private static boolean isCachedTokenValid() {
        return cachedToken != null
                && (System.currentTimeMillis() - tokenTimestamp) < TOKEN_TTL_MS;
    }
}
