Feature: How the code is organised
  The code is organised by business module, such as "app-user".
  Inside each feature the business rules sit at the centre, and all technical
  details (web, database, Spring) sit at the edges and depend inwards.
  These rules apply to every module automatically, including ones added later.
  How modules may depend on EACH OTHER is checked by Spring Modulith.

  Background:
    Given the production code of the application

  Scenario: Request validation stays with Spring MVC
    Then no web adapter class turns off Spring MVC's built-in validation
