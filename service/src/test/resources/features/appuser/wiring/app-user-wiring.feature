@wiring
Feature: App users reach the database
  In the running application, creating an app user writes a row to the app_user table.
  These scenarios read the table itself, because reading back through the application would
  also pass if it were using an in-memory store by mistake.

  Scenario: A created app user is written to the app_user table
    Given the time is "2027-01-01T10:00:00Z"
    When the application creates an app user with the email address "Johnny@Example.com"
    Then the app_user table has one row with:
      | email_address | johnny@example.com   |
      | first_name    | Johnny               |
      | last_name     | Appleseed            |
      | created_at    | 2027-01-01T10:00:00Z |
      | updated_at    | 2027-01-01T10:00:00Z |

  Scenario: A rejected app user leaves the table unchanged
    Given the application has created an app user with the email address "johnny@example.com"
    When the application creates an app user with the email address "JOHNNY@example.com"
    Then it is rejected because the email address is taken
    And the app_user table has 1 row
