package com.shop.api.bdd.steps;

import com.shop.api.bdd.support.ScenarioContext;
import com.shop.api.config.ConfigReader;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertNotNull;

/** Token refresh, and the requests the shop refuses or answers with an empty result. */
public class SessionSteps {

    private final ScenarioContext ctx;
    private String accessToken;
    private String refreshToken;

    public SessionSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I have logged in as the demo user and kept both tokens")
    public void iHaveLoggedInAndKeptBothTokens() {
        Response r = ctx.auth().login(ConfigReader.get("demo.username"), ConfigReader.get("demo.password"));
        assertEquals(r.statusCode(), 200, "Login failed: " + r.asString());
        accessToken = r.path("accessToken");
        refreshToken = r.path("refreshToken");
        assertNotNull(refreshToken, "refreshToken missing in " + r.asString());
    }

    @When("I refresh my session")
    public void iRefreshMySession() {
        ctx.lastResponse(ctx.auth().refresh(refreshToken));
    }

    @When("I refresh my session with the token {string}")
    public void iRefreshMySessionWithTheToken(String token) {
        ctx.lastResponse(ctx.auth().refresh(token));
    }

    @When("I refresh my session without a token")
    public void iRefreshMySessionWithoutAToken() {
        ctx.lastResponse(ctx.auth().refresh(null));
    }

    @When("I request my profile with the refreshed access token")
    public void iRequestMyProfileWithTheRefreshedAccessToken() {
        String refreshed = ctx.lastResponse().path("accessToken");
        assertNotNull(refreshed, "accessToken missing in " + ctx.lastResponse().asString());
        ctx.lastResponse(ctx.auth().me(refreshed));
    }

    @When("I request my profile with the access token {string}")
    public void iRequestMyProfileWithTheAccessToken(String token) {
        ctx.lastResponse(ctx.auth().me(token));
    }

    @When("I log in with only the username {string}")
    public void iLogInWithOnlyTheUsername(String username) {
        ctx.lastResponse(ctx.auth().loginWith(Map.of("username", username)));
    }

    @When("I create a cart for user {int} with no products")
    public void iCreateACartForUserWithNoProducts(int userId) {
        ctx.lastResponse(ctx.carts().addRaw(Map.of("userId", userId, "products", List.of())));
    }

    @When("I create a cart with {int} of product {int} but no user")
    public void iCreateACartButNoUser(int quantity, int productId) {
        ctx.lastResponse(ctx.carts().addRaw(Map.of("products", List.of(Map.of("id", productId, "quantity", quantity)))));
    }

    @When("I create a cart for user {int} with {int} of product {int}")
    public void iCreateACartForUserWith(int userId, int quantity, int productId) {
        ctx.lastResponse(ctx.carts().addRaw(
                Map.of("userId", userId, "products", List.of(Map.of("id", productId, "quantity", quantity)))));
    }

    @When("I search products for {string} taking {int} after skipping {int} with only the fields {string}")
    public void iSearchProductsPaged(String query, int limit, int skip, String fields) {
        ctx.lastResponse(ctx.products().searchPaged(query, limit, skip, fields));
    }

    @Then("the refreshed access token differs from the one I logged in with")
    public void theRefreshedAccessTokenDiffers() {
        String refreshed = ctx.lastResponse().path("accessToken");
        assertNotNull(refreshed, "accessToken missing in " + ctx.lastResponse().asString());
        assertEquals(refreshed.split("\\.").length, 3, "accessToken is not a JWT: " + refreshed);
        assertNotEquals(refreshed, accessToken, "The refresh returned the same access token");
    }

    @Then("every listed product has exactly the fields:")
    public void everyListedProductHasExactlyTheFields(List<String> fields) {
        List<Map<String, Object>> products = ctx.lastResponse().path("products");
        Set<String> expected = new TreeSet<>(fields);
        for (Map<String, Object> product : products) {
            assertEquals(new TreeSet<>(product.keySet()), expected, "Fields of " + product);
        }
    }
}
