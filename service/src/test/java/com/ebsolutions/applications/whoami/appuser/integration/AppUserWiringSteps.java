package com.ebsolutions.applications.whoami.appuser.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserCommand;
import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddressTakenException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Calls the use case bean the application wired, then reads the app_user table directly (ADR 0003).
 */
@RequiredArgsConstructor
public class AppUserWiringSteps {

  private final CreateAppUserUseCase createAppUserUseCase;
  private final JdbcClient jdbc;
  private @Nullable EmailAddressTakenException rejection;

  @Given("the application has created an app user with the email address {string}")
  public void theApplicationHasCreatedAnAppUserWithTheEmailAddress(String emailAddress) {
    createAppUserUseCase.create(new CreateAppUserCommand(emailAddress, "Johnny", "Appleseed"));
  }

  @When("the application creates an app user with the email address {string}")
  public void theApplicationCreatesAnAppUserWithTheEmailAddress(String emailAddress) {
    try {
      theApplicationHasCreatedAnAppUserWithTheEmailAddress(emailAddress);
    } catch (EmailAddressTakenException e) {
      rejection = e;
    }
  }

  @Then("it is rejected because the email address is taken")
  public void itIsRejectedBecauseTheEmailAddressIsTaken() {
    assertThat(rejection).isNotNull();
  }

  @Then("the app_user table has {int} row(s)")
  public void theAppUserTableHasRows(int count) {
    assertThat(jdbc.sql("select count(*) from app_user").query(Integer.class).single())
        .isEqualTo(count);
  }

  @Then("the app_user table has one row with:")
  public void theAppUserTableHasOneRowWith(Map<String, String> expected) {
    List<Map<String, Object>> rows = jdbc.sql("select * from app_user").query().listOfRows();
    assertThat(rows).hasSize(1);
    Map<String, Object> row = rows.getFirst();
    expected.forEach(
        (column, value) -> {
          // The Postgres driver returns timestamptz columns as Timestamp from a plain getObject
          switch (row.get(column)) {
            case null -> throw new AssertionError(column + " is null");
            case Timestamp time ->
                assertThat(time.toInstant()).as(column).isEqualTo(Instant.parse(value));
            case OffsetDateTime time ->
                assertThat(time.toInstant()).as(column).isEqualTo(Instant.parse(value));
            case Object other -> assertThat(other).as(column).isEqualTo(value);
          }
        });
  }
}
