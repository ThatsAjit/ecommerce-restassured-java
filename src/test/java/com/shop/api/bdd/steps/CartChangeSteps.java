package com.shop.api.bdd.steps;

import com.shop.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Cart paging, merge, replace and delete; product field selection, rating sort and reviews. */
public class CartChangeSteps {

    private final ScenarioContext ctx;
    private List<Integer> productsBefore = List.of();

    public CartChangeSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I list {int} carts skipping {int}")
    public void iListCartsSkipping(int limit, int skip) {
        ctx.lastResponse(ctx.carts().list(limit, skip));
    }

    @When("I add {int} of product {int} to cart {int} keeping its products")
    public void iAddOfProductToCartKeepingItsProducts(int quantity, int productId, int cartId) {
        Response before = ctx.carts().get(cartId);
        assertEquals(before.statusCode(), 200, "Could not read cart " + cartId + ": " + before.asString());
        productsBefore = before.path("products.id");
        ctx.lastResponse(ctx.carts().update(cartId, true, List.of(Map.of("id", productId, "quantity", quantity))));
    }

    @When("I replace the products of cart {int} with {int} of product {int}")
    public void iReplaceTheProductsOfCartWithOfProduct(int cartId, int quantity, int productId) {
        ctx.lastResponse(ctx.carts().update(cartId, false, List.of(Map.of("id", productId, "quantity", quantity))));
    }

    @When("I delete cart {int}")
    public void iDeleteCart(int id) {
        ctx.lastResponse(ctx.carts().delete(id));
    }

    @When("I fetch product {int} with only the fields {string}")
    public void iFetchProductWithOnlyTheFields(int id, String fields) {
        ctx.lastResponse(ctx.products().getSelected(id, fields));
    }

    @Then("the cart list has the ids:")
    public void theCartListHasTheIds(List<Integer> ids) {
        assertEquals(ctx.lastResponse().path("carts.id"), ids, "Cart ids");
    }

    @Then("the cart still holds every product it had and gained one line")
    public void theCartStillHoldsEveryProductItHadAndGainedOneLine() {
        Response r = ctx.lastResponse();
        List<Integer> after = r.path("products.id");
        assertTrue(after.containsAll(productsBefore), "Products before " + productsBefore + ", after " + after);
        assertEquals(after.size(), productsBefore.size() + 1, "Product lines after merging");
        assertEquals((int) r.path("totalProducts"), after.size(), "totalProducts");
    }

    @Then("the cart holds product {int} with quantity {int}")
    public void theCartHoldsProductWithQuantity(int productId, int quantity) {
        Integer actual = ctx.lastResponse().path("products.find { it.id == " + productId + " }.quantity");
        assertEquals(actual, Integer.valueOf(quantity), "Quantity of product " + productId);
    }

    @Then("the response has exactly the fields:")
    public void theResponseHasExactlyTheFields(List<String> fields) {
        Map<String, Object> body = ctx.lastResponse().jsonPath().getMap("$");
        assertEquals(new TreeSet<>(body.keySet()), new TreeSet<>(fields), "Fields of " + body);
    }

    @Then("the listed ratings are in descending order")
    public void theListedRatingsAreInDescendingOrder() {
        List<Float> ratings = ctx.lastResponse().jsonPath().getList("products.rating", Float.class);
        assertTrue(ratings.size() > 1, "Ratings " + ratings);
        for (int i = 1; i < ratings.size(); i++) {
            assertTrue(ratings.get(i) <= ratings.get(i - 1), "Ratings out of order: " + ratings);
        }
    }

    @Then("every review rates the product from {int} to {int} and names the reviewer")
    public void everyReviewRatesTheProductFromToAndNamesTheReviewer(int low, int high) {
        List<Map<String, Object>> reviews = ctx.lastResponse().path("reviews");
        assertTrue(!reviews.isEmpty(), "No reviews");
        Set<String> problems = new TreeSet<>();
        for (Map<String, Object> review : reviews) {
            int rating = ((Number) review.get("rating")).intValue();
            if (rating < low || rating > high) {
                problems.add("rating " + rating);
            }
            if (String.valueOf(review.get("reviewerName")).isBlank()) {
                problems.add("blank reviewer name");
            }
            if (!String.valueOf(review.get("reviewerEmail")).contains("@")) {
                problems.add("bad email " + review.get("reviewerEmail"));
            }
        }
        assertTrue(problems.isEmpty(), "Review problems: " + problems);
    }
}
