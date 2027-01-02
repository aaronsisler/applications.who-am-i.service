@storage
Feature: Storing app users
  The application keeps app users in a store. These scenarios run against the in-memory store
  that the fast scenarios use, and against Postgres, so both are known to behave the same.

  Scenario: A saved app user can be found by their id
    When the app user "0195f8a0-0000-7000-8000-000000000001" is saved at "2027-01-01T10:00:00.123456Z" with:
      | emailAddress | johnny@example.com |
      | firstName    | Johnny             |
      | lastName     | Appleseed          |
    Then finding the app user "0195f8a0-0000-7000-8000-000000000001" gives:
      | emailAddress | johnny@example.com          |
      | firstName    | Johnny                      |
      | lastName     | Appleseed                   |
      | createdAt    | 2027-01-01T10:00:00.123456Z |
      | updatedAt    | 2027-01-01T10:00:00.123456Z |

  Scenario: Saving an app user again updates them but keeps when they were created
    Given the app user "0195f8a0-0000-7000-8000-000000000001" was saved at "2027-01-01T10:00:00Z" with:
      | emailAddress | johnny@example.com |
      | firstName    | Johnny             |
      | lastName     | Appleseed          |
    When the app user "0195f8a0-0000-7000-8000-000000000001" is saved at "2027-01-02T08:30:00Z" with:
      | emailAddress | john@example.com |
      | firstName    | John             |
      | lastName     | Appleseed        |
    Then finding the app user "0195f8a0-0000-7000-8000-000000000001" gives:
      | emailAddress | john@example.com     |
      | firstName    | John                 |
      | lastName     | Appleseed            |
      | createdAt    | 2027-01-01T10:00:00Z |
      | updatedAt    | 2027-01-02T08:30:00Z |

  Scenario: Finding an id that was never saved gives nothing
    Then finding the app user "0195f8a0-0000-7000-8000-000000000099" gives nothing

  Scenario: Another app user with the same email address is rejected
    Given the app user "0195f8a0-0000-7000-8000-000000000001" was saved at "2027-01-01T10:00:00Z" with:
      | emailAddress | johnny@example.com |
      | firstName    | Johnny             |
      | lastName     | Appleseed          |
    When the app user "0195f8a0-0000-7000-8000-000000000002" is saved at "2027-01-01T11:00:00Z" with:
      | emailAddress | johnny@example.com |
      | firstName    | Jonathan           |
      | lastName     | Appleseed          |
    Then saving is rejected because the email address is taken
    And finding the app user "0195f8a0-0000-7000-8000-000000000002" gives nothing
