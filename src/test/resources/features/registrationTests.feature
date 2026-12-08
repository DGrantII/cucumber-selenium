@UserRequirements
Feature: User Registration
  Background:
    Given The navigates to the registration page

  # Usernames must be unique
  @UID1
  Scenario Outline: Validate username uniqueness
    When A user registers with credentials: "<username>", "<password>"
    Then Username validation should be: "<result>"
    Examples:
    | username | password | result |
    | username01 | Password01 | valid |
    | Batman     | Password02 | invalid |
    | Superman   | Password22 | invalid |

  # Username length
  @UID2
  Scenario Outline: Validate username length
    When A user registers with credentials: "<username>", "<password>"
    Then Username validation should be: "<result>"
    Examples:
    | username | password | result |
    | Ab3_- | Password03  | valid |
    | Ab3_-0000000000000000000000000 | Password04 | valid |
    | Ab3_ | Password05 | invalid |
    | Ab3_-000000000000000000000000000 | Password06 | invalid |

  # Password length
  @UID3
  Scenario Outline: Validate password length
    When A user registers with credentials: "<username>", "<password>"
    Then Password validation should be: "<result>"
    Examples:
    | username | password | result |
    | User1    | Pass0 | valid |
    | User2    | Password-_00000000000000000000 | valid |
    | User3    | Pas0 | invalid |
    | User4    | Password00000000000000000000000 | invalid |

  # UID4 - Username must start with a letter
  @UID4
  Scenario Outline: Validate username starts with a letter
    When A user registers with credentials: "<username>", "<password>"
    Then Username validation should be: "<result>"
    Examples:
    | username | password | result |
    | _InvalidUsername | Password07 | invalid |
    | 1InvalidUsername | Password08 | invalid |

  # UID5 - Password must start with a letter
  @UID5
  Scenario Outline: Validate password starts with a letter
    When A user registers with credentials: "<username>", "<password>"
    Then Password validation should be: "<result>"
    Examples:
    | username | password | result |
    | User5    | _password | invalid |
    | User6    | 1password | invalid |

  # UID6 - Username supports uppercase, lowercase, numeric, dashes, and underscores
  @UID6
  Scenario Outline: Validate invalid username characters
    When A user registers with credentials: "<username>", "<password>"
    Then Username validation should be: "invalid"
    Examples:
    | username | password |
    | Username% | Password09 |
    | User Name | Password10 |

  # UID7 - Password must contain lowercase, uppercase, and numeric characters
  @UID7 @UID8
  Scenario Outline: Validate password requirements
    When A user registers with credentials: "<username>", "<password>"
    Then Password validation should be: "<result>"
    Examples:
    | username | password | result |
    | User7    | Password-_0% | invalid |
    | User8    | Password | invalid |
    | User9    | PASSW0RD | invalid |
    | User10   | passw0rd | invalid |
    | User11   | Pass Word100 | invalid |