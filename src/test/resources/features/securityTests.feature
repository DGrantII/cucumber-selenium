@SecurityRequirements
Feature: Security Tests
  This feature covers the three security benchmarks in the SRS

  Background:
    Given The user is on the login page

  @SID1
  Scenario Outline: Passwords should never be visible in plain text
    When The user logs in with credentials: "<username>", "<password>"
    Then The password should not be visible in the DOM: "<password>"
    Examples:
    | username | password |
    | Batman | Iamthenight1939 |

  @SID2
  Scenario Outline: Users should not see another user's resources
    When The user logs in with credentials: "<username>", "<password>"
    Then Other user resources should not be visible: "<notMyPlanet>"
    Examples:
    | username | password | notMyPlanet |
    | Batman   | Iamthenight1939 | Mars |
    | Superman | Iamop1938       | Earth  |

  @SID2
  Scenario: Users should not be able to delete another user's resources
    When The user logs in with credentials: "Batman", "Iamthenight1939"
    When User deletes planet "Mars"
    Then Deletion of "Mars" should be "invalid"

  @SID3
  Scenario: Accessing Planetarium home page without logging in
    When The user attempts to access planetarium without logging in
    Then Login page should be displayed

  @SID3
  Scenario: Refreshing while still logged in
    When The user logs in with credentials: "Batman", "Iamthenight1939"
    When User refreshes page
    Then Homepage and content should be displayed with username: "Batman"

  Scenario: Opening new tab while still logged in
    When The user logs in with credentials: "Batman", "Iamthenight1939"
    When User opens new tab
    Then Homepage and content should be displayed with username: "Batman"


  # Testing invalid logins, so could technically be part of SID3
  @SID3
  Scenario Outline: Attempting to login with incorrect credentials
    When The user logs in with credentials: "<username>", "<password>"
    Then The user should still be on the login page
    Examples:
    | username | password |
    | Matban | Iamthenight1939 |
    | Batman | Iamthekite1939 |