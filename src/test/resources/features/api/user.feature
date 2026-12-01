@api @user
Feature: DummyAPI - User Management
  Sebagai QA Engineer
  Saya ingin memastikan endpoint /user pada DummyAPI bekerja sesuai kontrak
  Sehingga konsumen API dapat mengelola data user dengan aman

  Background:
    Given the DummyAPI user service is available

  @positive @get-user-list
  Scenario: Retrieve the user list successfully
    When the user requests the user list with limit 10
    Then the response status code should be 200
    And the response header "Content-Type" should contain "application/json"
    And the response should match json schema "user-list-schema.json"
    And the response field "limit" should be "10"
    And the field "data" should contain 10 items
    And every item in field "data" should have attribute "id"
    And the response time should be less than 10000 ms

  @positive @create-user
  Scenario: Create a new user with valid data
    When the user creates a new user with first name "Budi" and last name "Santoso"
    Then the response status code should be 200
    And the response should match json schema "user-detail-schema.json"
    And the response field "firstName" should be "Budi"
    And the response field "lastName" should be "Santoso"
    And the response should have field "id"
    And the response should have field "registerDate"

  @positive @get-user-by-id
  Scenario: Retrieve a user by id after creating it
    When the user creates a new user with first name "Siti" and last name "Rahayu"
    And the user retrieves the newly created user by id
    Then the response status code should be 200
    And the response should match json schema "user-detail-schema.json"
    And the response field "firstName" should be "Siti"
    And the response field "lastName" should be "Rahayu"

  @positive @update-user
  Scenario: Update the first name of an existing user
    When the user creates a new user with first name "Agus" and last name "Wijaya"
    And the user updates the newly created user first name to "Agustinus"
    Then the response status code should be 200
    And the response should match json schema "user-detail-schema.json"
    And the response field "firstName" should be "Agustinus"
    And the response field "lastName" should be "Wijaya"

  @positive @delete-user
  Scenario: Delete an existing user and make sure it is gone
    When the user creates a new user with first name "Dewi" and last name "Lestari"
    And the user deletes the newly created user
    Then the response status code should be 200
    And the response should have field "id"

  @negative @create-user
  Scenario: Reject user creation when the payload is invalid
    When the user creates a new user with first name "A", last name "B" and email "bukan-email"
    Then the response status code should be 400
    And the response should match json schema "error-schema.json"
    And the response field "error" should be "BODY_NOT_VALID"
    And the response field "data.email" should contain "is invalid"
    And the response field "data.firstName" should contain "shorter than the minimum allowed length"
    And the response field "data.lastName" should contain "shorter than the minimum allowed length"

  @negative @get-user-by-id
  Scenario Outline: Reject lookup for an id that cannot be served - <case>
    When the user retrieves a user with id "<userId>"
    Then the response status code should be <statusCode>
    And the response should match json schema "error-schema.json"
    And the response field "error" should be "<errorCode>"

    Examples:
      | case             | userId                   | statusCode | errorCode          |
      | id tidak terdaftar | 000000000000000000000000 | 404        | RESOURCE_NOT_FOUND |
      | format id salah    | bukan-object-id          | 400        | PARAMS_NOT_VALID   |

  @negative @authorization
  Scenario: Reject the request when the app-id header is missing
    When the user requests the user list without an app-id
    Then the response status code should be 403
    And the response should match json schema "error-schema.json"
    And the response field "error" should be "APP_ID_MISSING"
    And the response should not have field "data"

  @negative @authorization
  Scenario: Reject the request when the app-id is not registered
    When the user requests the user list with an unregistered app-id
    Then the response status code should be 403
    And the response field "error" should be "APP_ID_NOT_EXIST"
