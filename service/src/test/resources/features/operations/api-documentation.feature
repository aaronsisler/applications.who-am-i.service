Feature: API documentation
  Developers browse the API in Swagger UI. The short address /swagger
  leads them there.

  Scenario: The short address leads to Swagger UI
    When a client requests "/swagger"
    Then the client is redirected to "/swagger-ui/index.html"

  Scenario: Swagger UI is available
    When a client requests "/swagger-ui/index.html"
    Then the response status is 200
    And the response is the Swagger UI page
