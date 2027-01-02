Feature: Monitoring the running application
  Operators check that the service is up and which build is running; nothing else is exposed.

  Scenario: The health of the application can be checked
    When a client requests "/actuator/health"
    Then the response status is 200
    And the application reports its health as "UP"

  Scenario: The build of the application can be identified
    When a client requests "/actuator/info"
    Then the response status is 200
    And the build information names the artifact "who-am-i-service"

  Scenario: Other Actuator endpoints are not exposed
    When a client requests "/actuator/env"
    Then the response status is 404
