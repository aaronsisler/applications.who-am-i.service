package com.ebsolutions.applications.whoami.appuser.steps;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import java.time.Instant;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.EntityExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Sends real HTTP requests to the running application and reads the JSON it returns. */
record HttpAppUserDriver(RestTestClient client) implements AppUserDriver {

  private static final ParameterizedTypeReference<Map<String, Object>> JSON =
      new ParameterizedTypeReference<>() {};

  @Override
  public AppUserOutcome create(String emailAddress, String firstName, String lastName) {
    return outcome(
        client
            .post()
            .uri("/app-users")
            .contentType(MediaType.APPLICATION_JSON)
            .body(
                Map.of("emailAddress", emailAddress, "firstName", firstName, "lastName", lastName))
            .exchange()
            .returnResult(JSON),
        HttpStatus.CREATED);
  }

  @Override
  public AppUserOutcome lookUp(UUID id) {
    return outcome(
        client.get().uri("/app-users/{id}", id).exchange().returnResult(JSON), HttpStatus.OK);
  }

  private static AppUserOutcome outcome(
      EntityExchangeResult<Map<String, Object>> result, HttpStatus success) {
    Map<String, Object> body = Objects.requireNonNull(result.getResponseBody(), "response body");
    int status = result.getStatus().value();
    if (status == success.value()) {
      return AppUserOutcome.succeeded(
          new AppUserView(
              UUID.fromString((String) body.get("id")),
              (String) body.get("emailAddress"),
              (String) body.get("firstName"),
              (String) body.get("lastName"),
              Instant.parse((String) body.get("createdAt")),
              Instant.parse((String) body.get("updatedAt"))));
    }
    return switch (status) {
      case 400 -> AppUserOutcome.rejected(AppUserOutcome.Rejection.INVALID);
      case 404 -> AppUserOutcome.rejected(AppUserOutcome.Rejection.NOT_FOUND);
      case 409 ->
          AppUserOutcome.rejected(AppUserOutcome.Rejection.valueOf((String) body.get("code")));
      default -> throw new AssertionError("Unexpected response " + status + ": " + body);
    };
  }
}
