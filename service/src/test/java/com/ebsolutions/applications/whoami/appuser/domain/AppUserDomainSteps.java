package com.ebsolutions.applications.whoami.appuser.domain;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.jspecify.annotations.Nullable;

/** Creates domain objects directly and keeps what happened for the Then steps. */
public class AppUserDomainSteps {

  private static final String DOMAIN = "@example.com";

  private @Nullable EmailAddress emailAddress;
  private @Nullable InvalidAppUserException rejection;

  @When("the email address {string} is given")
  public void theEmailAddressIsGiven(String value) {
    attempt(() -> emailAddress = new EmailAddress(value));
  }

  @When("an email address of {int} characters is given")
  public void anEmailAddressOfCharactersIsGiven(int length) {
    theEmailAddressIsGiven("a".repeat(length - DOMAIN.length()) + DOMAIN);
  }

  @When("an app user is given a {word} name of {int} characters")
  public void anAppUserIsGivenANameOfCharacters(String which, int length) {
    String name = "a".repeat(length);
    attempt(
        () ->
            new AppUser(
                AppUserId.newId(),
                new EmailAddress("johnny.appleseed@example.com"),
                which.equals("first") ? name : "Johnny",
                which.equals("last") ? name : "Appleseed"));
  }

  @Then("it is kept as {string}")
  public void itIsKeptAs(String expected) {
    assertThat(rejection).isNull();
    assertThat(emailAddress).isNotNull();
    assertThat(emailAddress.value()).isEqualTo(expected);
  }

  @Then("it is accepted")
  public void itIsAccepted() {
    assertThat(rejection).isNull();
  }

  @Then("it is rejected because {string}")
  public void itIsRejectedBecause(String rule) {
    assertThat(rejection).isNotNull();
    assertThat(rejection.getMessage()).isEqualTo(rule);
  }

  private void attempt(Runnable creation) {
    try {
      creation.run();
    } catch (InvalidAppUserException e) {
      rejection = e;
    }
  }
}
