@e2e
Feature: Update Contact Feature

  Background: Sign In
    Given user goes to url "https://thinking-tester-contact-list.herokuapp.com/"
    When user signs in

  Scenario: Update Contact via API
    Given user gets the token
    When user updates the created contact via API
    Then verify the contact updated successfully
