package com.ebsolutions.applications.whoami.operations;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import org.springframework.http.MediaType;

/** Checks the pages springdoc serves for Swagger UI. */
public class ApiDocumentationSteps {

  private final HttpSteps http;

  public ApiDocumentationSteps(HttpSteps http) {
    this.http = http;
  }

  @Then("the response is the Swagger UI page")
  public void theResponseIsTheSwaggerUiPage() {
    http.response()
        .expectHeader()
        .contentTypeCompatibleWith(MediaType.TEXT_HTML)
        .expectBody(String.class)
        .value(page -> assertThat(page).contains("Swagger UI"));
  }
}
