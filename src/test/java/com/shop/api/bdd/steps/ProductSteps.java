package com.shop.api.bdd.steps;

import com.shop.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class ProductSteps {

    private final ScenarioContext ctx;

    public ProductSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I list {int} products skipping {int}")
    public void iListProductsSkipping(int limit, int skip) {
        ctx.lastResponse(ctx.products().list(limit, skip));
    }

    @When("I list {int} products sorted by {string} {string}")
    public void iListProductsSortedBy(int limit, String sortBy, String order) {
        ctx.lastResponse(ctx.products().listSorted(sortBy, order, limit));
    }

    @When("I fetch product {int}")
    public void iFetchProduct(int id) {
        ctx.lastResponse(ctx.products().get(id));
    }

    @When("I search products for {string}")
    public void iSearchProductsFor(String query) {
        ctx.lastResponse(ctx.products().search(query));
    }

    @When("I request the category list")
    public void iRequestTheCategoryList() {
        ctx.lastResponse(ctx.products().categoryList());
    }

    @When("I list products in the {string} category")
    public void iListProductsInTheCategory(String category) {
        ctx.lastResponse(ctx.products().byCategory(category));
    }

    @When("I add a product with:")
    public void iAddAProductWith(Map<String, String> fields) {
        ctx.lastResponse(ctx.products().add(typed(fields)));
    }

    @When("I update product {int} with:")
    public void iUpdateProductWith(int id, Map<String, String> fields) {
        ctx.lastResponse(ctx.products().update(id, typed(fields)));
    }

    @When("I delete product {int}")
    public void iDeleteProduct(int id) {
        ctx.lastResponse(ctx.products().delete(id));
    }

    /** Numbers in the table become JSON numbers; everything else stays a string. */
    private static Map<String, Object> typed(Map<String, String> fields) {
        Map<String, Object> body = new LinkedHashMap<>();
        fields.forEach((k, v) -> body.put(k, v.matches("-?\\d+(\\.\\d+)?") ? Double.parseDouble(v) : v));
        return body;
    }

    @Then("the product list has {int} items")
    public void theProductListHasItems(int count) {
        List<Object> products = ctx.lastResponse().path("products");
        assertEquals(products.size(), count, "products.size");
    }

    @Then("the listed prices are in ascending order")
    public void theListedPricesAreInAscendingOrder() {
        List<Float> prices = ctx.lastResponse().path("products.price");
        assertTrue(prices.size() > 1, "Need at least two products, got " + prices);
        for (int i = 1; i < prices.size(); i++) {
            assertTrue(prices.get(i) >= prices.get(i - 1), "Prices not ascending at index " + i + ": " + prices);
        }
    }

    @Then("the product list reports a total greater than {int}")
    public void theProductListReportsATotalGreaterThan(int min) {
        int total = ctx.lastResponse().path("total");
        assertTrue(total > min, "total was " + total);
    }

    @Then("the product list starts at product id {int}")
    public void theProductListStartsAtProductId(int id) {
        int first = ctx.lastResponse().path("products[0].id");
        assertEquals(first, id, "first product id");
    }

    @Then("every listed product title contains {string}")
    public void everyListedProductTitleContains(String text) {
        List<String> titles = ctx.lastResponse().path("products.title");
        assertFalse(titles.isEmpty(), "No products returned");
        List<String> misses = titles.stream().filter(t -> !t.toLowerCase().contains(text.toLowerCase())).toList();
        assertTrue(misses.isEmpty(), "Titles without '" + text + "': " + misses);
    }

    @Then("every listed product has category {string}")
    public void everyListedProductHasCategory(String category) {
        List<String> categories = ctx.lastResponse().path("products.category");
        assertFalse(categories.isEmpty(), "No products returned");
        assertTrue(categories.stream().allMatch(category::equals), "Categories: " + categories);
    }

    @Then("the category list contains:")
    public void theCategoryListContains(List<String> expected) {
        List<String> categories = ctx.lastResponse().path("$");
        for (String c : expected) {
            assertTrue(categories.contains(c), c + " not in " + categories);
        }
    }

    @Then("the product price is positive and the rating is between {int} and {int}")
    public void theProductPriceIsPositiveAndRatingBetween(int min, int max) {
        Response r = ctx.lastResponse();
        float price = r.path("price");
        float rating = r.path("rating");
        assertTrue(price > 0, "price " + price);
        assertTrue(rating >= min && rating <= max, "rating " + rating);
    }

    @Then("the response contains a product id greater than {int}")
    public void theResponseContainsAProductIdGreaterThan(int min) {
        int id = ctx.lastResponse().path("id");
        assertTrue(id > min, "id was " + id);
    }

    @Then("the product is marked as deleted")
    public void theProductIsMarkedAsDeleted() {
        Response r = ctx.lastResponse();
        assertEquals(r.path("isDeleted"), Boolean.TRUE, "isDeleted");
        assertTrue(r.path("deletedOn") != null, "deletedOn missing");
    }
}
