package com.ebsolutions.applications.whoami.appuser.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.application.port.out.AppUserStore;
import com.ebsolutions.applications.whoami.appuser.domain.AppUser;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddress;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddressTakenException;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;

/**
 * The storage contract (ADR 0003): talks only to the {@link AppUserStore} port, so it runs against
 * whichever store the suite's context has, the in-memory fake or the JDBC adapter on Postgres.
 */
@RequiredArgsConstructor
public class AppUserStoreSteps {

  private final AppUserStore store;
  private @Nullable EmailAddressTakenException rejection;

  @Given("the app user {string} was saved at {string} with:")
  @When("the app user {string} is saved at {string} with:")
  public void theAppUserIsSavedAtWith(String id, String at, Map<String, String> details) {
    AppUser user =
        new AppUser(
            new AppUserId(UUID.fromString(id)),
            new EmailAddress(details.get("emailAddress")),
            details.get("firstName"),
            details.get("lastName"));
    try {
      store.save(user, Instant.parse(at));
    } catch (EmailAddressTakenException e) {
      rejection = e;
    }
  }

  @Then("finding the app user {string} gives:")
  public void findingTheAppUserGives(String id, Map<String, String> expected) {
    Optional<AppUserView> user = find(id);
    assertThat(user).isPresent();
    AppUserDetails.assertMatches(user.get(), expected);
  }

  @Then("finding the app user {string} gives nothing")
  public void findingTheAppUserGivesNothing(String id) {
    assertThat(find(id)).isEmpty();
  }

  @Then("saving is rejected because the email address is taken")
  public void savingIsRejectedBecauseTheEmailAddressIsTaken() {
    assertThat(rejection).isNotNull();
  }

  private Optional<AppUserView> find(String id) {
    return store.findById(new AppUserId(UUID.fromString(id)));
  }
}
