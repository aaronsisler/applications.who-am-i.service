package com.ebsolutions.applications.whoami.appuser.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.in.GetAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.steps.AppUserOutcome.Rejection;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Acceptance steps for features/appuser/acceptance. The suite's Spring context decides how they
 * reach the application: over HTTP when it has a RestTestClient (the full application), otherwise
 * through the use cases.
 */
public class AppUserSteps {

  private final AppUserDriver driver;
  private @Nullable AppUserOutcome outcome;
  private @Nullable UUID createdId;

  public AppUserSteps(
      ObjectProvider<RestTestClient> http,
      CreateAppUserUseCase createAppUser,
      GetAppUserUseCase getAppUser) {
    RestTestClient client = http.getIfAvailable();
    this.driver =
        client != null
            ? new HttpAppUserDriver(client)
            : new CoreAppUserDriver(createAppUser, getAppUser);
  }

  @Given("an app user was created with the email address {string}")
  public void anAppUserWasCreatedWithTheEmailAddress(String emailAddress) {
    AppUserView user = driver.create(emailAddress, "Johnny", "Appleseed").user();
    assertThat(user).as("the app user was created").isNotNull();
    createdId = user.id();
  }

  @When("a client creates an app user with:")
  public void aClientCreatesAnAppUserWith(Map<String, String> details) {
    outcome =
        driver.create(
            details.get("emailAddress"), details.get("firstName"), details.get("lastName"));
  }

  @When("a client creates an app user with the email address {string}")
  public void aClientCreatesAnAppUserWithTheEmailAddress(String emailAddress) {
    outcome = driver.create(emailAddress, "Johnny", "Appleseed");
  }

  @When("a client creates an app user with a first name of {int} characters")
  public void aClientCreatesAnAppUserWithAFirstNameOfCharacters(int length) {
    outcome = driver.create("johnny@example.com", "a".repeat(length), "Appleseed");
  }

  @When("a client looks up that app user")
  public void aClientLooksUpThatAppUser() {
    outcome = driver.lookUp(Objects.requireNonNull(createdId, "no app user was created"));
  }

  @When("a client looks up the app user {string}")
  public void aClientLooksUpTheAppUser(String id) {
    outcome = driver.lookUp(UUID.fromString(id));
  }

  @Then("the app user is created with a new id and:")
  public void theAppUserIsCreatedWithANewIdAnd(Map<String, String> expected) {
    AppUserView user = user();
    assertThat(user.id().version()).as("a time-ordered UUIDv7 (ADR 0014)").isEqualTo(7);
    AppUserDetails.assertMatches(user, expected);
  }

  @Then("the app user is found with:")
  public void theAppUserIsFoundWith(Map<String, String> expected) {
    AppUserView user = user();
    assertThat(user.id()).isEqualTo(createdId);
    AppUserDetails.assertMatches(user, expected);
  }

  @Then("the app user is rejected because the email address is taken")
  public void theAppUserIsRejectedBecauseTheEmailAddressIsTaken() {
    assertThat(outcome().rejection()).isEqualTo(Rejection.EMAIL_ADDRESS_TAKEN);
  }

  @Then("the app user is rejected as invalid")
  public void theAppUserIsRejectedAsInvalid() {
    assertThat(outcome().rejection()).isEqualTo(Rejection.INVALID);
  }

  @Then("no app user is found")
  public void noAppUserIsFound() {
    assertThat(outcome().rejection()).isEqualTo(Rejection.NOT_FOUND);
  }

  private AppUserView user() {
    AppUserOutcome outcome = outcome();
    assertThat(outcome.rejection()).as("rejection").isNull();
    return Objects.requireNonNull(outcome.user());
  }

  private AppUserOutcome outcome() {
    return Objects.requireNonNull(outcome, "no request was sent in this scenario");
  }
}
