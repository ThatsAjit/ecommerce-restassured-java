@sessions
Feature: Sessions and refused requests
  A session can be renewed with its refresh token, and the shop says why when it refuses a login,
  a token or a cart, and answers with an empty page when nothing matches.

  Scenario: Refreshing a session returns a new pair of tokens
    Given I have logged in as the demo user and kept both tokens
    When I refresh my session
    Then the response status is 200
    And the response contains an access token and a refresh token

  Scenario: The refreshed access token opens the profile
    Given I have logged in as the demo user and kept both tokens
    When I refresh my session
    And I request my profile with the refreshed access token
    Then the response status is 200
    And the profile belongs to the demo user

  Scenario: A made-up refresh token is forbidden
    When I refresh my session with the token "not-a-token"
    Then the response status is 403
    And the response contains the fields:
      | message | Invalid refresh token |

  Scenario: Refreshing without a token is unauthorised
    When I refresh my session without a token
    Then the response status is 401
    And the response contains the fields:
      | message | Refresh token required |

  Scenario: A made-up access token does not open the profile
    When I request my profile with the access token "not-a-token"
    Then the response status is 401
    And the response contains the fields:
      | message | Invalid/Expired Token! |

  Scenario: Logging in without a password is a bad request
    When I log in with only the username "emilys"
    Then the response status is 400
    And the response contains the fields:
      | message | Username and password required |

  Scenario: A cart without products is refused
    When I create a cart for user 1 with no products
    Then the response status is 400
    And the response contains the fields:
      | message | products can not be empty |

  Scenario: A cart without a user is refused
    When I create a cart with 1 of product 1 but no user
    Then the response status is 400
    And the response contains the fields:
      | message | User id is required |

  Scenario: A cart for an unknown user is not found
    When I create a cart for user 9999 with 1 of product 1
    Then the response status is 404
    And the response contains the fields:
      | message | User with id '9999' not found |

  Scenario: Paging past the last product returns an empty page with the real total
    When I list 5 products skipping 500
    Then the response status is 200
    And the product list has 0 items
    And the product list reports a total greater than 0

  Scenario: A search with no match returns an empty list and a total of zero
    When I search products for "zzzznotathing"
    Then the response status is 200
    And the product list has 0 items
    And the response contains the fields:
      | total | 0 |

  Scenario: A search can be paged and trimmed to the fields a client needs
    When I search products for "phone" taking 2 after skipping 1 with only the fields "title,price"
    Then the response status is 200
    And the product list has 2 items
    And the response contains the fields:
      | skip  | 1 |
      | limit | 2 |
    And every listed product has exactly the fields:
      | id    |
      | title |
      | price |
