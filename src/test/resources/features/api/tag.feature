@api @tag
Feature: DummyAPI - Tag List
  Sebagai QA Engineer
  Saya ingin memastikan endpoint /tag mengembalikan daftar tag yang valid
  Sehingga fitur pencarian berbasis tag dapat diandalkan

  @positive @get-tag-list
  Scenario: Retrieve the list of tags successfully
    When the user requests the tag list
    Then the response status code should be 200
    And the response header "Content-Type" should contain "application/json"
    And the response should match json schema "tag-list-schema.json"
    And the response should have field "data"
    And the field "data" should contain at least 10 items
    And the response time should be less than 10000 ms

  @negative @authorization
  Scenario: Reject the tag request when the app-id header is missing
    When the user requests the tag list without an app-id
    Then the response status code should be 403
    And the response should match json schema "error-schema.json"
    And the response field "error" should be "APP_ID_MISSING"
