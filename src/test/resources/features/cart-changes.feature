@cartchanges
Feature: Cart changes and product details
  Carts can be paged through, merged into, replaced and deleted; products can be fetched with
  only the fields a client needs, sorted by rating, and carry their reviews and shipping terms.

  Scenario: Listing carts pages through them
    When I list 3 carts skipping 5
    Then the response status is 200
    And the cart list has the ids:
      | 6 |
      | 7 |
      | 8 |
    And the response contains the fields:
      | skip  | 5 |
      | limit | 3 |

  Scenario: Merging products into a cart keeps what was already there
    When I add 2 of product 1 to cart 1 keeping its products
    Then the response status is 200
    And the cart still holds every product it had and gained one line
    And the cart holds product 1 with quantity 2

  Scenario: Replacing a cart's products leaves only the new ones
    When I replace the products of cart 1 with 2 of product 1
    Then the response status is 200
    And the cart has 1 product lines and 2 items in total
    And each cart line total equals price times quantity
    And the cart total equals the sum of the line totals

  Scenario: Deleting a cart marks it as deleted
    When I delete cart 1
    Then the response status is 200
    And the response contains the fields:
      | id        | 1    |
      | isDeleted | true |
    And the response has the fields:
      | deletedOn |

  Scenario: Fetching an unknown cart returns 404 with a message
    When I fetch cart 9999
    Then the response status is 404
    And the response contains the fields:
      | message | Cart with id '9999' not found |

  Scenario: Selecting fields returns only those fields and the id
    When I fetch product 1 with only the fields "title,price"
    Then the response status is 200
    And the response has exactly the fields:
      | id    |
      | title |
      | price |

  Scenario: Products sorted by rating come highest first
    When I list 10 products sorted by "rating" "desc"
    Then the response status is 200
    And the listed ratings are in descending order

  Scenario: A product carries its reviews and shipping terms
    When I fetch product 1
    Then the response status is 200
    And every review rates the product from 1 to 5 and names the reviewer
    And the response has the fields:
      | stock                |
      | availabilityStatus   |
      | minimumOrderQuantity |
      | returnPolicy         |
      | warrantyInformation  |
      | shippingInformation  |
