package com.shop.api.services;

import com.shop.api.client.ApiClient;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

/** /products: catalogue listing, search, categories and the simulated add/update/delete writes. */
public class ProductService {

    private final ApiClient client;

    public ProductService(ApiClient client) {
        this.client = client;
    }

    public Response list(int limit, int skip) {
        return given().spec(client.spec()).queryParam("limit", limit).queryParam("skip", skip).get("/products");
    }

    public Response listSorted(String sortBy, String order, int limit) {
        return given().spec(client.spec())
                .queryParam("sortBy", sortBy).queryParam("order", order).queryParam("limit", limit)
                .get("/products");
    }

    public Response get(int id) {
        return given().spec(client.spec()).get("/products/{id}", id);
    }

    public Response search(String query) {
        return given().spec(client.spec()).queryParam("q", query).get("/products/search");
    }

    public Response categoryList() {
        return given().spec(client.spec()).get("/products/category-list");
    }

    public Response byCategory(String category) {
        return given().spec(client.spec()).get("/products/category/{category}", category);
    }

    public Response add(Map<String, Object> product) {
        return given().spec(client.spec()).body(product).post("/products/add");
    }

    public Response update(int id, Map<String, Object> fields) {
        return given().spec(client.spec()).body(fields).put("/products/{id}", id);
    }

    public Response delete(int id) {
        return given().spec(client.spec()).delete("/products/{id}", id);
    }

    /** GET /products/{id}?select=a,b: only the named fields plus the id. */
    public Response getSelected(int id, String fields) {
        return given().spec(client.spec()).queryParam("select", fields).get("/products/{id}", id);
    }

    /** GET /products/search with paging and a field selection. */
    public Response searchPaged(String query, int limit, int skip, String fields) {
        return given().spec(client.spec())
                .queryParam("q", query).queryParam("limit", limit).queryParam("skip", skip).queryParam("select", fields)
                .get("/products/search");
    }
}
