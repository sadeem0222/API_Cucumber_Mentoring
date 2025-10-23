@CRUD
Feature: Add Contact Feature

  Scenario: Add Contact
    Given prepare the payload named "contact"
    When send the post request to add contact
    Then status code should be 201
    And response body should contain corresponding fields