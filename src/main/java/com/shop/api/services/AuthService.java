package com.shop.api.services;

import com.shop.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** /auth: login returns a JWT access token; /auth/me returns the user behind a bearer token. */
public class AuthService {

    private final ApiClient client;

    public AuthService(ApiClient client) {
        this.client = client;
    }

    public Response login(String username, String password) {
        return given().spec(client.spec())
                .body(Map.of("username", username, "password", password, "expiresInMins", 30))
                .post("/auth/login");
    }

    public String accessToken(String username, String password) {
        return login(username, password).then().statusCode(200).extract().path("accessToken");
    }

    public Response me(String token) {
        var spec = given().spec(client.spec());
        if (token != null) {
            spec.header("Authorization", "Bearer " + token);
        }
        return spec.get("/auth/me");
    }

    /** POST /auth/login with an arbitrary body, for requests that leave fields out. */
    public Response loginWith(Map<String, Object> body) {
        return given().spec(client.spec()).body(body).post("/auth/login");
    }

    /** POST /auth/refresh: trades a refresh token for a new pair of tokens. A null token sends an empty body. */
    public Response refresh(String refreshToken) {
        Map<String, Object> body = refreshToken == null
                ? Map.of()
                : Map.of("refreshToken", refreshToken, "expiresInMins", 30);
        return given().spec(client.spec()).body(body).post("/auth/refresh");
    }
}
