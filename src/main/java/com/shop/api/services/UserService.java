package com.shop.api.services;

import com.shop.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** /users: the customer directory, paged listing, single customer, search, attribute filter and the simulated add. */
public class UserService {
    private final ApiClient client;

    public UserService(ApiClient client) {
        this.client = client;
    }

    public Response list(int limit, int skip) {
        return given().spec(client.spec()).queryParam("limit", limit).queryParam("skip", skip).get("/users");
    }

    public Response get(int id) {
        return given().spec(client.spec()).get("/users/{id}", id);
    }

    public Response search(String query) {
        return given().spec(client.spec()).queryParam("q", query).get("/users/search");
    }

    public Response filter(String key, String value) {
        return given().spec(client.spec()).queryParam("key", key).queryParam("value", value).get("/users/filter");
    }

    public Response add(Map<String, Object> customer) {
        return given().spec(client.spec()).body(customer).post("/users/add");
    }
}
