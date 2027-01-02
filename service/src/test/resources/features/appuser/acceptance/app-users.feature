Feature: App users
  People are registered as app users and can be looked up again by the id they were given.
  Scenarios tagged @e2e also run over HTTP against the full application and Postgres.

  Background:
    Given the time is "2027-01-01T10:00:00Z"

  Rule: A new app user is given an id and the time they were created

    @e2e
    Scenario: Creating an app user
      When a client creates an app user with:
        | emailAddress | johnny.appleseed@example.com |
        | firstName    | Johnny                       |
        | lastName     | Appleseed                    |
      Then the app user is created with a new id and:
        | emailAddress | johnny.appleseed@example.com |
        | firstName    | Johnny                       |
        | lastName     | Appleseed                    |
        | createdAt    | 2027-01-01T10:00:00Z         |
        | updatedAt    | 2027-01-01T10:00:00Z         |

  Rule: An email address is kept in lowercase

    Scenario: Capital letters in an email address are lowercased
      When a client creates an app user with:
        | emailAddress | Johnny.Appleseed@Example.COM |
        | firstName    | Johnny                       |
        | lastName     | Appleseed                    |
      Then the app user is created with a new id and:
        | emailAddress | johnny.appleseed@example.com |

  Rule: Each email address belongs to only one app user, whatever its letter case

    @e2e
    Scenario: A second app user with the same email address is rejected
      Given an app user was created with the email address "johnny@example.com"
      When a client creates an app user with the email address "JOHNNY@example.com"
      Then the app user is rejected because the email address is taken

  Rule: An app user can be looked up by the id they were given

    @e2e
    Scenario: Looking up an app user
      Given an app user was created with the email address "johnny@example.com"
      When a client looks up that app user
      Then the app user is found with:
        | emailAddress | johnny@example.com   |
        | firstName    | Johnny               |
        | lastName     | Appleseed            |
        | createdAt    | 2027-01-01T10:00:00Z |
        | updatedAt    | 2027-01-01T10:00:00Z |

    @e2e
    Scenario: Looking up an id no app user has
      When a client looks up the app user "0195f8a0-0000-7000-8000-000000000099"
      Then no app user is found

  Rule: An app user's details must follow the app user rules

    Scenario: A first name longer than 45 characters is rejected
      When a client creates an app user with a first name of 46 characters
      Then the app user is rejected as invalid
