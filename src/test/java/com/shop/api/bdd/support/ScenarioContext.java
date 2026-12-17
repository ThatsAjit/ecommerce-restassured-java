package com.shop.api.bdd.support;

import com.shop.api.client.ApiClient;
import com.shop.api.client.TrafficLogFilter;
import com.shop.api.services.AuthService;
import com.shop.api.services.CartService;
import com.shop.api.services.UserService;
import com.shop.api.services.ProductService;
import io.restassured.response.Response;

/** Per-scenario state injected into step classes by PicoContainer: services, the last response and the token. */
public class ScenarioContext {

    private final TrafficLogFilter traffic = new TrafficLogFilter();
    private final ApiClient client = new ApiClient(traffic);
    private final AuthService auth = new AuthService(client);
    private final ProductService products = new ProductService(client);
    private final CartService carts = new CartService(client);
    private final UserService users = new UserService(client);

    private Response lastResponse;
    private String token;

    public TrafficLogFilter traffic() {
        return traffic;
    }

    public AuthService auth() {
        return auth;
    }

    public ProductService products() {
        return products;
    }

    public UserService users() {
        return users;
    }

    public CartService carts() {
        return carts;
    }

    public Response lastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("No request has been sent yet in this scenario");
        }
        return lastResponse;
    }

    public void lastResponse(Response response) {
        this.lastResponse = response;
    }

    public String token() {
        return token;
    }

    public void token(String token) {
        this.token = token;
    }
}
