package com.ebsolutions.applications.whoami.appuser.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserCommand;
import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.in.GetAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserNotFoundException;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddressTakenException;
import com.ebsolutions.applications.whoami.appuser.domain.InvalidAppUserException;
import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/**
 * Sends requests through MockMvc and checks both sides of the adapter: what the use case was asked,
 * and what the client got back.
 */
@RequiredArgsConstructor
public class AppUserWebSteps {

  private static final Instant STORED_AT = Instant.parse("2027-01-01T10:00:00Z");
  private static final Pattern CHARACTERS = Pattern.compile("\\[(\\d+) characters]");

  private final MockMvc mockMvc;
  private final CreateAppUserUseCase createAppUserUseCase;
  private final GetAppUserUseCase getAppUserUseCase;
  private @Nullable ResponseSpec response;

  /** The mocks are Spring beans and outlive a scenario. */
  @Before
  public void resetUseCases() {
    reset(createAppUserUseCase, getAppUserUseCase);
  }

  @Given("creating an app user succeeds with the id {string}")
  public void creatingAnAppUserSucceedsWithTheId(String id) {
    when(createAppUserUseCase.create(any()))
        .thenAnswer(
            call -> {
              CreateAppUserCommand command = call.getArgument(0);
              return view(
                  id,
                  command.emailAddress().toLowerCase(Locale.ROOT),
                  command.firstName(),
                  command.lastName());
            });
  }

  @Given("creating an app user fails because the email address is taken")
  public void creatingAnAppUserFailsBecauseTheEmailAddressIsTaken() {
    when(createAppUserUseCase.create(any())).thenThrow(new EmailAddressTakenException());
  }

  @Given("creating an app user fails because {string}")
  public void creatingAnAppUserFailsBecause(String rule) {
    when(createAppUserUseCase.create(any())).thenThrow(new InvalidAppUserException(rule));
  }

  @Given("the app user {string} exists with the email address {string}")
  public void theAppUserExistsWithTheEmailAddress(String id, String emailAddress) {
    when(getAppUserUseCase.get(new AppUserId(UUID.fromString(id))))
        .thenReturn(view(id, emailAddress, "Johnny", "Appleseed"));
  }

  @Given("no app user has the id {string}")
  public void noAppUserHasTheId(String id) {
    when(getAppUserUseCase.get(new AppUserId(UUID.fromString(id))))
        .thenThrow(new AppUserNotFoundException());
  }

  @When("a client creates an app user with:")
  public void aClientCreatesAnAppUserWith(Map<String, String> body) {
    post(body);
  }

  @When("a client creates a valid app user")
  public void aClientCreatesAValidAppUser() {
    post(validBody());
  }

  /** [missing] leaves the field out, [empty] sends "", [N characters] sends N characters. */
  @When("a client creates an app user with {string} set to {string}")
  public void aClientCreatesAnAppUserWithSetTo(String field, String value) {
    Map<String, String> body = validBody();
    Matcher characters = CHARACTERS.matcher(value);
    if (value.equals("[missing]")) {
      body.remove(field);
    } else if (value.equals("[empty]")) {
      body.put(field, "");
    } else if (characters.matches()) {
      int length = Integer.parseInt(characters.group(1));
      body.put(field, field.equals("emailAddress") ? emailAddressOf(length) : "a".repeat(length));
    } else {
      body.put(field, value);
    }
    post(body);
  }

  @When("a client retrieves the app user {string}")
  public void aClientRetrievesTheAppUser(String id) {
    response = client().get().uri("/app-users/{id}", id).exchange();
  }

  @Then("the response status is {int}")
  public void theResponseStatusIs(int status) {
    response().expectStatus().isEqualTo(status);
  }

  @Then("the response is a problem with status {int}")
  public void theResponseIsAProblemWithStatus(int status) {
    response()
        .expectStatus()
        .isEqualTo(status)
        .expectHeader()
        .contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
        .expectBody()
        .jsonPath("$.status")
        .isEqualTo(status);
  }

  @Then("the problem has the code {string}")
  public void theProblemHasTheCode(String code) {
    response().expectBody().jsonPath("$.code").isEqualTo(code);
  }

  @Then("the problem has no code")
  public void theProblemHasNoCode() {
    response().expectBody().jsonPath("$.code").doesNotExist();
  }

  @Then("the only violation is {string} with the code {string}")
  public void theOnlyViolationIsWithTheCode(String field, String code) {
    response()
        .expectBody()
        .jsonPath("$.violations.length()")
        .isEqualTo(1)
        .jsonPath("$.violations[0].field")
        .isEqualTo(field)
        .jsonPath("$.violations[0].code")
        .isEqualTo(code);
  }

  @Then("the Location header points to {string}")
  public void theLocationHeaderPointsTo(String path) {
    response().expectHeader().value("Location", location -> assertThat(location).endsWith(path));
  }

  @Then("the response body has:")
  public void theResponseBodyHas(Map<String, String> expected) {
    expected.forEach(
        (field, value) -> response().expectBody().jsonPath("$." + field).isEqualTo(value));
  }

  @Then("the use case was asked to create:")
  public void theUseCaseWasAskedToCreate(Map<String, String> expected) {
    ArgumentCaptor<CreateAppUserCommand> command =
        ArgumentCaptor.forClass(CreateAppUserCommand.class);
    verify(createAppUserUseCase).create(command.capture());
    assertThat(command.getValue())
        .isEqualTo(
            new CreateAppUserCommand(
                expected.get("emailAddress"), expected.get("firstName"), expected.get("lastName")));
  }

  @Then("no app user was created")
  public void noAppUserWasCreated() {
    verifyNoInteractions(createAppUserUseCase);
  }

  @Then("no app user was looked up")
  public void noAppUserWasLookedUp() {
    verifyNoInteractions(getAppUserUseCase);
  }

  private void post(Map<String, String> body) {
    response =
        client()
            .post()
            .uri("/app-users")
            .contentType(MediaType.APPLICATION_JSON)
            .body(body)
            .exchange();
  }

  private RestTestClient client() {
    return RestTestClient.bindTo(mockMvc).build();
  }

  private ResponseSpec response() {
    if (response == null) {
      throw new IllegalStateException("No request has been sent in this scenario");
    }
    return response;
  }

  /**
   * A well-formed address of the given length, so only its length can be wrong. The length goes
   * into the domain, in labels of 50 characters: @Email also rejects a local part over 64
   * characters, and domain labels over 63.
   */
  private static String emailAddressOf(int length) {
    String prefix = "johnny@";
    String suffix = ".com";
    StringBuilder domain = new StringBuilder();
    while (domain.length() < length - prefix.length() - suffix.length()) {
      domain.append(domain.length() % 51 == 50 ? '.' : 'a');
    }
    if (domain.charAt(domain.length() - 1) == '.') {
      domain.setCharAt(domain.length() - 1, 'a');
    }
    return prefix + domain + suffix;
  }

  private static Map<String, String> validBody() {
    return new HashMap<>(
        Map.of(
            "emailAddress", "johnny.appleseed@example.com",
            "firstName", "Johnny",
            "lastName", "Appleseed"));
  }

  private static AppUserView view(String id, String emailAddress, String first, String last) {
    return new AppUserView(UUID.fromString(id), emailAddress, first, last, STORED_AT, STORED_AT);
  }
}
