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

  Scenario: Modules only use what other modules expose
    Then every module keeps to the dependencies it declares

  Scenario: Business rules and use cases don't depend on frameworks
    Then no domain or application class depends on Spring, Lombok, MapStruct, Jackson or JDBC

  Scenario: Adapters reach the use cases only through ports
    Then no adapter class depends on a use case implementation

  Scenario: Inbound and outbound adapters don't know each other
    Then no inbound adapter depends on an outbound adapter, or the other way round

  Scenario: Code generated from the contracts stays in the web adapter
    Then only web adapter classes use code generated from the contracts
