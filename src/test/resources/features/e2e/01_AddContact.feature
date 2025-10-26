@e2e
Feature: Add Contact Feature

  Background: Sign In
    Given user goes to url "https://thinking-tester-contact-list.herokuapp.com/"
    When user signs in

  Scenario: Add Contact
    When user fills the form
    Then asserts the added contact via API
    And close the browser


