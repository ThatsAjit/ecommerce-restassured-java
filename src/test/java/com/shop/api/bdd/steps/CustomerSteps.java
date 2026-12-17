package com.shop.api.bdd.steps;

import com.shop.api.bdd.support.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class CustomerSteps {
    private final ScenarioContext ctx;

    public CustomerSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I list {int} customers skipping {int}")
    public void iListCustomersSkipping(int limit, int skip) {
        ctx.lastResponse(ctx.users().list(limit, skip));
    }

    @When("I fetch customer {int}")
    public void iFetchCustomer(int id) {
        ctx.lastResponse(ctx.users().get(id));
    }

    @When("I search customers for {string}")
    public void iSearchCustomersFor(String query) {
        ctx.lastResponse(ctx.users().search(query));
    }

    @When("I filter customers where {string} is {string}")
    public void iFilterCustomersWhereIs(String key, String value) {
        ctx.lastResponse(ctx.users().filter(key, value));
    }

    @When("I add a customer with:")
    public void iAddACustomerWith(Map<String, String> fields) {
        Map<String, Object> body = new LinkedHashMap<>();
        fields.forEach((k, v) -> body.put(k, v.matches("-?\\d+") ? Integer.parseInt(v) : v));
        ctx.lastResponse(ctx.users().add(body));
    }

    @Then("the customer list has {int} entries")
    public void theCustomerListHasEntries(int count) {
        List<Object> users = ctx.lastResponse().path("users");
        assertEquals(users.size(), count, "users.size");
    }

    @Then("the customer list starts at customer id {int}")
    public void theCustomerListStartsAtCustomerId(int id) {
        int first = ctx.lastResponse().path("users[0].id");
        assertEquals(first, id, "first customer id");
    }

    @Then("the customer list reports a total of at least {int}")
    public void theCustomerListReportsATotalOfAtLeast(int min) {
        int total = ctx.lastResponse().path("total");
        assertTrue(total >= min, "total was " + total);
    }

    @Then("every listed customer's name contains {string}")
    public void everyListedCustomersNameContains(String text) {
        List<String> first = ctx.lastResponse().path("users.firstName");
        List<String> last = ctx.lastResponse().path("users.lastName");
        assertFalse(first.isEmpty(), "No customers returned");
        for (int i = 0; i < first.size(); i++) {
            String name = first.get(i) + " " + last.get(i);
            assertTrue(name.toLowerCase().contains(text.toLowerCase()), "Name without '" + text + "': " + name);
        }
    }

    @Then("every listed customer has {string} equal to {string}")
    public void everyListedCustomerHasEqualTo(String path, String value) {
        List<String> values = ctx.lastResponse().path("users." + path);
        assertFalse(values.isEmpty(), "No customers returned");
        assertTrue(values.stream().allMatch(value::equals), path + " values: " + values);
    }

    @Then("the response contains a customer id greater than {int}")
    public void theResponseContainsACustomerIdGreaterThan(int min) {
        int id = ctx.lastResponse().path("id");
        assertTrue(id > min, "id was " + id);
    }
}
