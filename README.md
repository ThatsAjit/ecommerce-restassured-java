# E-commerce API Automation (REST Assured + Java, Cucumber BDD)

REST Assured / Cucumber-JVM / TestNG framework (Java 17, Maven) for the public
[DummyJSON](https://dummyjson.com/docs) shop API. Covers the product catalogue (paging, single
product, search, categories), the simulated product administration (add, update, delete), shopping
carts (totals, discounts, per-user carts) and JWT authentication (login, profile, rejected calls).

The login (emilys / emilyspass) is DummyJSON's published demo user and lives in
`src/test/resources/config.properties` (`demo.username`, `demo.password`, overridable by
`-Ddemo.username=` or the env vars `DEMO_USERNAME` / `DEMO_PASSWORD`). It is not a secret.

Scenarios are written in Gherkin under `src/test/resources/features`. Step definitions call service
classes (one per API resource, the API equivalent of page objects) and share a per-scenario
`ScenarioContext` through PicoContainer. Every scenario's HTTP transcript is attached to the
Cucumber report.

Matching UI frameworks for the e-commerce domain: `ecommerce-selenium-java` and `ecommerce-playwright-dotnet`.

Notes:

- DummyJSON validates and echoes writes (add, update, delete, cart creation) but never persists them, so scenarios assert the echoed result and nothing needs cleaning up.
- Cart arithmetic (line total = price x quantity, cart total = sum of lines, discounted total below total) is checked with a one-cent tolerance because the API rounds.

## Features and scenarios (43)

| Feature (tag) | Scenario |
|---|---|
| products (`@products`) | Listing products pages through the catalogue |
| products | A product can be fetched by id |
| products | Fetching an unknown product returns 404 with a message |
| products | Search returns only matching products |
| products | The category list includes the main shop categories |
| products | Products of a category all carry that category |
| products | Products can be sorted by price ascending |
| customers (`@customers`) | Listing customers pages through the directory |
| customers | A customer can be fetched by id |
| customers | Searching customers by name returns only matches |
| customers | Customers can be filtered on a nested attribute |
| customers | Adding a customer returns a new id and echoes the details |
| customers | Fetching an unknown customer returns 404 with a message |
| product-admin (`@admin`) | Adding a product returns a new id and echoes the product |
| product-admin | Updating a product changes the given fields and keeps the rest |
| product-admin | Deleting a product marks it as deleted |
| carts (`@carts`) | Creating a cart computes quantities and totals |
| carts | An existing cart can be fetched by id |
| carts | A user's carts all belong to that user |
| auth (`@auth`) | Logging in with the demo credentials returns tokens and the user |
| auth | Logging in with a wrong password is rejected |
| auth | The profile endpoint returns the logged-in user |
| auth | The profile endpoint rejects anonymous calls |
| cart-changes (`@cartchanges`) | Listing carts pages through them |
| cart-changes | Merging products into a cart keeps what was already there |
| cart-changes | Replacing a cart's products leaves only the new ones |
| cart-changes | Deleting a cart marks it as deleted |
| cart-changes | Fetching an unknown cart returns 404 with a message |
| cart-changes | Selecting fields returns only those fields and the id |
| cart-changes | Products sorted by rating come highest first |
| cart-changes | A product carries its reviews and shipping terms |
| sessions (`@sessions`) | Refreshing a session returns a new pair of tokens |
| sessions | The refreshed access token opens the profile |
| sessions | A made-up refresh token is forbidden |
| sessions | Refreshing without a token is unauthorised |
| sessions | A made-up access token does not open the profile |
| sessions | Logging in without a password is a bad request |
| sessions | A cart without products is refused |
| sessions | A cart without a user is refused |
| sessions | A cart for an unknown user is not found |
| sessions | Paging past the last product returns an empty page with the real total |
| sessions | A search with no match returns an empty list and a total of zero |
| sessions | A search can be paged and trimmed to the fields a client needs |

Responses are also validated against JSON schemas in `src/test/resources/schemas`.

## Running

Requirements: JDK 17 or newer and Maven 3.9.

```powershell
mvn test
```

Run one feature by tag:

```powershell
mvn test "-Dcucumber.filter.tags=@carts"
```

| Setting | Property / env var | Default |
|---|---|---|
| Base URL | `-Dbase.url` / `BASE_URL` | `https://dummyjson.com` |
| Demo account | `-Ddemo.username`, `-Ddemo.password` / `DEMO_USERNAME`, `DEMO_PASSWORD` | the published demo user |
| Timeout | `-Dtimeout.seconds` / `TIMEOUT_SECONDS` | `30` |

Reports: `target/cucumber-reports/cucumber.html` (with the HTTP transcript per scenario) and
`cucumber.json`; TestNG output under `target/surefire-reports`.

## Continuous integration

`.github/workflows/api-tests.yml` runs the suite on every push and pull request to `main` and uploads the reports.

## Layout

```
pom.xml
src/main/java/com/shop/api/
  config/ConfigReader.java        config.properties + system property / env overrides
  client/ApiClient.java           base request specification (base URL, JSON, timeouts, log filter)
  client/TrafficLogFilter.java    records requests and responses for the report
  services/AuthService.java       /auth/login, /auth/me
  services/ProductService.java    /products (list, get, search, categories, add, update, delete)
  services/CartService.java       /carts (add, get, per user)
src/test/java/com/shop/api/bdd/
  hooks/Hooks.java                transcript attachment
  steps/                          CommonSteps, AuthSteps, ProductSteps, CartSteps
  support/ScenarioContext.java    per-scenario state (services, last response, token)
  runners/TestRunner.java         Cucumber + TestNG runner
src/test/resources/
  features/                       products, product-admin, carts, auth, customers
  schemas/                        product, product-list, cart, login
  config.properties
```
