@products
Feature: Product catalogue
  The catalogue is read through /products: paged listing, single product, search, categories.

  Scenario: Listing products pages through the catalogue
    When I list 5 products skipping 10
    Then the response status is 200
    And the response matches the schema "product-list.json"
    And the product list has 5 items
    And the product list starts at product id 11
    And the product list reports a total greater than 100

  Scenario: A product can be fetched by id
    When I fetch product 1
    Then the response status is 200
    And the response content type is JSON
    And the response matches the schema "product.json"
    And the response contains the fields:
      | id       | 1      |
      | category | beauty |
    And the product price is positive and the rating is between 0 and 5

  Scenario: Fetching an unknown product returns 404 with a message
    When I fetch product 99999
    Then the response status is 404
    And the response contains the fields:
      | message | Product with id '99999' not found |

  Scenario: Search returns only matching products
    When I search products for "samsung"
    Then the response status is 200
    And every listed product title contains "samsung"

  Scenario: The category list includes the main shop categories
    When I request the category list
    Then the response status is 200
    And the category list contains:
      | smartphones |
      | laptops     |
      | fragrances  |
      | groceries   |

  Scenario: Products of a category all carry that category
    When I list products in the "smartphones" category
    Then the response status is 200
    And every listed product has category "smartphones"

  Scenario: Products can be sorted by price ascending
    When I list 10 products sorted by "price" "asc"
    Then the response status is 200
    And the product list has 10 items
    And the listed prices are in ascending order
