@CRUD
Feature: Negative Assert

  Scenario: Get Contact
    When send the get request to get contact
    Then status code should be 404
    And response body should be empty