package com.shop.api.services;

import com.shop.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** /carts: create a cart for a user from product lines, read a cart, list a user's carts. */
public class CartService {

    private final ApiClient client;

    public CartService(ApiClient client) {
        this.client = client;
    }

    public Response add(int userId, List<Map<String, Object>> products) {
        return given().spec(client.spec())
                .body(Map.of("userId", userId, "products", products))
                .post("/carts/add");
    }

    public Response get(int id) {
        return given().spec(client.spec()).get("/carts/{id}", id);
    }

    public Response forUser(int userId) {
        return given().spec(client.spec()).get("/carts/user/{userId}", userId);
    }

    public Response list(int limit, int skip) {
        return given().spec(client.spec()).queryParam("limit", limit).queryParam("skip", skip).get("/carts");
    }

    /** PUT /carts/{id}: merge true adds the products to the cart, merge false replaces them. */
    public Response update(int id, boolean merge, List<Map<String, Object>> products) {
        return given().spec(client.spec()).body(Map.of("merge", merge, "products", products)).put("/carts/{id}", id);
    }

    public Response delete(int id) {
        return given().spec(client.spec()).delete("/carts/{id}", id);
    }

    /** POST /carts/add with an arbitrary body, for requests that leave fields out. */
    public Response addRaw(Map<String, Object> body) {
        return given().spec(client.spec()).body(body).post("/carts/add");
    }
}
