Feature: App user rules
  An app user is a person who uses the application. Each app user has an email address,
  a first name and a last name, and these rules decide which details are accepted.

  Rule: An email address is kept in lowercase, so the same address can't belong to two app users

    Scenario: Capital letters in an email address are lowercased
      When the email address "Johnny.Appleseed@Example.COM" is given
      Then it is kept as "johnny.appleseed@example.com"

  Rule: An email address needs exactly one @, with text before and after it

    Scenario Outline: "<email address>" is rejected
      When the email address "<email address>" is given
      Then it is rejected because "an email address needs one @ with text on both sides"

      Examples:
        | email address       |
        | johnny.example.com  |
        | @example.com        |
        | johnny@             |
        | johnny@@example.com |

  Rule: An email address is required and has at most 100 characters

    Scenario: An empty email address is rejected
      When the email address "" is given
      Then it is rejected because "an email address is required"

    Scenario: An email address of 100 characters is accepted
      When an email address of 100 characters is given
      Then it is accepted

    Scenario: An email address of 101 characters is rejected
      When an email address of 101 characters is given
      Then it is rejected because "an email address can be at most 100 characters"

  Rule: First and last names are required and have at most 45 characters

    Scenario Outline: A <name> name of 45 characters is accepted
      When an app user is given a <name> name of 45 characters
      Then it is accepted

      Examples:
        | name  |
        | first |
        | last  |

    Scenario Outline: A <name> name of 46 characters is rejected
      When an app user is given a <name> name of 46 characters
      Then it is rejected because "a <name> name can be at most 45 characters"

      Examples:
        | name  |
        | first |
        | last  |

    Scenario Outline: An empty <name> name is rejected
      When an app user is given a <name> name of 0 characters
      Then it is rejected because "a <name> name is required"

      Examples:
        | name  |
        | first |
        | last  |
