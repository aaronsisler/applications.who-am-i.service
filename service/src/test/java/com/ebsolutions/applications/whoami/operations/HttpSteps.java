package com.ebsolutions.applications.whoami.operations;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/**
 * Sends requests to the running application over real HTTP and keeps the last response for the
 * steps that check it. The client uses the JDK HttpClient, which does not follow redirects, so
 * scenarios can assert on them. Cucumber creates this class per scenario, so nothing needs
 * resetting.
 */
@RequiredArgsConstructor
public class HttpSteps {

  private final RestTestClient client;
  private @Nullable ResponseSpec response;

  @When("a client requests {string}")
  public void aClientRequests(String path) {
    response = client.get().uri(path).exchange();
  }

  @Then("the response status is {int}")
  public void theResponseStatusIs(int status) {
    response().expectStatus().isEqualTo(status);
  }

  @Then("the client is redirected to {string}")
  public void theClientIsRedirectedTo(String path) {
    response().expectStatus().is3xxRedirection().expectHeader().location(path);
  }

  ResponseSpec response() {
    if (response == null) {
      throw new IllegalStateException("No request has been sent in this scenario");
    }
    return response;
  }
}
