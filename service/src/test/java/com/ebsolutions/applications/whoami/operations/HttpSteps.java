package com.ebsolutions.applications.whoami.operations;

import io.cucumber.java.Before;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.http.HttpClient;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

/**
 * Sends requests to the running application over real HTTP and keeps the last response for the
 * steps that check it. Redirects are not followed, so scenarios can assert on them.
 */
public class HttpSteps {

  @LocalServerPort private int port;

  private @Nullable RestTestClient client;
  private @Nullable ResponseSpec response;

  @Before
  public void reset() {
    client =
        RestTestClient.bindToServer(new JdkClientHttpRequestFactory(HttpClient.newHttpClient()))
            .baseUrl("http://localhost:" + port)
            .build();
    response = null;
  }

  @When("a client requests {string}")
  public void aClientRequests(String path) {
    response = client().get().uri(path).exchange();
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

  private RestTestClient client() {
    if (client == null) {
      throw new IllegalStateException("The HTTP client is set up before each scenario");
    }
    return client;
  }
}
