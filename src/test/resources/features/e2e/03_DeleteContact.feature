@e2e
Feature: Delete Contact Feature

  Background: Sign In
    Given user goes to url "https://thinking-tester-contact-list.herokuapp.com/"
    When user signs in

  Scenario: Delete Contact via API
    Given user gets the token
    When user deletes the created contact via API
    Then verify the contact deleted successfully
