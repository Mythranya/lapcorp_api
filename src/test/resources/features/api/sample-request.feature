Feature: Labcorp API sample request validation

  @api
  Scenario: Validate GET sample request
    When I send a GET request to the echo endpoint
    Then the status code should be 200
    And the path field should be correct
    And the ip field should be present
    And the headers should be validated

  @api
  Scenario: Validate POST sample request
    Given I prepare the sample order payload
    When I send a POST request to the echo endpoint
    Then the status code should be 200
    And the customer details should be correct
    And the address details should be correct
    And the item details should be correct
    And the payment details should be correct
    And the shipping details should be correct
    And the order metadata should be correct
