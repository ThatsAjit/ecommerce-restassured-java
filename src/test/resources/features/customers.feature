@customers
Feature: Customer directory
  The customer directory is read through /users: paged listing, single customer, name search, attribute filter and the simulated add.

  Scenario: Listing customers pages through the directory
    When I list 2 customers skipping 5
    Then the response status is 200
    And the customer list has 2 entries
    And the customer list starts at customer id 6
    And the customer list reports a total of at least 200

  Scenario: A customer can be fetched by id
    When I fetch customer 1
    Then the response status is 200
    And the response matches the schema "user.json"
    And the response contains the fields:
      | id           | 1       |
      | firstName    | Emily   |
      | lastName     | Johnson |
      | username     | emilys  |
      | address.city | Phoenix |

  Scenario: Searching customers by name returns only matches
    When I search customers for "Emily"
    Then the response status is 200
    And every listed customer's name contains "Emily"

  Scenario: Customers can be filtered on a nested attribute
    When I filter customers where "hair.color" is "Brown"
    Then the response status is 200
    And every listed customer has "hair.color" equal to "Brown"

  Scenario: Adding a customer returns a new id and echoes the details
    When I add a customer with:
      | firstName | Test    |
      | lastName  | Shopper |
      | age       | 30      |
    Then the response status is 201
    And the response contains a customer id greater than 208
    And the response contains the fields:
      | firstName | Test    |
      | lastName  | Shopper |
      | age       | 30      |

  Scenario: Fetching an unknown customer returns 404 with a message
    When I fetch customer 0
    Then the response status is 404
    And the response contains the fields:
      | message | User with id '0' not found |
