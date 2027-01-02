Feature: The app-user HTTP API
  Clients create and retrieve app users over HTTP. These scenarios check only how HTTP requests
  become use case calls and how their results become responses; the use cases are stand-ins here,
  and the rules themselves are checked in features/appuser/acceptance.

  Rule: Creating an app user answers 201 and says where to find it

    Scenario: A valid request is passed to the use case and its result returned
      Given creating an app user succeeds with the id "0195f8a0-0000-7000-8000-000000000001"
      When a client creates an app user with:
        | emailAddress | Johnny.Appleseed@Example.com |
        | firstName    | Johnny                       |
        | lastName     | Appleseed                    |
      Then the response status is 201
      And the Location header points to "/app-users/0195f8a0-0000-7000-8000-000000000001"
      And the use case was asked to create:
        | emailAddress | Johnny.Appleseed@Example.com |
        | firstName    | Johnny                       |
        | lastName     | Appleseed                    |
      And the response body has:
        | id           | 0195f8a0-0000-7000-8000-000000000001 |
        | emailAddress | johnny.appleseed@example.com         |
        | firstName    | Johnny                               |
        | lastName     | Appleseed                            |
        | createdAt    | 2027-01-01T10:00:00Z                 |
        | updatedAt    | 2027-01-01T10:00:00Z                 |

  Rule: A request that breaks the contract is rejected before it reaches the use case

    Scenario Outline: <field> set to <value> is rejected as <code>
      When a client creates an app user with "<field>" set to "<value>"
      Then the response is a problem with status 400
      And the only violation is "<field>" with the code "<code>"
      And no app user was created

      Examples:
        | field        | value            | code           |
        | emailAddress | [missing]        | REQUIRED       |
        | emailAddress | [empty]          | TOO_SHORT      |
        | emailAddress | johnny.example   | INVALID_FORMAT |
        | emailAddress | [101 characters] | TOO_LONG       |
        | firstName    | [missing]        | REQUIRED       |
        | firstName    | [empty]          | TOO_SHORT      |
        | firstName    | [46 characters]  | TOO_LONG       |
        | lastName     | [missing]        | REQUIRED       |
        | lastName     | [empty]          | TOO_SHORT      |
        | lastName     | [46 characters]  | TOO_LONG       |

  Rule: Business errors become problem details

    Scenario: An email address another app user has answers 409 with a code
      Given creating an app user fails because the email address is taken
      When a client creates a valid app user
      Then the response is a problem with status 409
      And the problem has the code "EMAIL_ADDRESS_TAKEN"

    Scenario: A detail the domain rejects answers 400
      Given creating an app user fails because "an email address needs one @ with text on both sides"
      When a client creates a valid app user
      Then the response is a problem with status 400
      And the problem has no code

  Rule: Retrieving an app user by its id

    Scenario: An existing app user is returned
      Given the app user "0195f8a0-0000-7000-8000-000000000001" exists with the email address "johnny@example.com"
      When a client retrieves the app user "0195f8a0-0000-7000-8000-000000000001"
      Then the response status is 200
      And the response body has:
        | id           | 0195f8a0-0000-7000-8000-000000000001 |
        | emailAddress | johnny@example.com                   |

    Scenario: An id no app user has answers 404
      Given no app user has the id "0195f8a0-0000-7000-8000-000000000099"
      When a client retrieves the app user "0195f8a0-0000-7000-8000-000000000099"
      Then the response is a problem with status 404
      And the problem has no code

    Scenario: An id that isn't a UUID is rejected before it reaches the use case
      When a client retrieves the app user "not-a-uuid"
      Then the response is a problem with status 400
      And the only violation is "id" with the code "INVALID_FORMAT"
      And no app user was looked up
