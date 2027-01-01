package com.ebsolutions.applications.whoami.operations;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;

/** Checks the pages springdoc serves for Swagger UI. */
@RequiredArgsConstructor
public class ApiDocumentationSteps {

  private final HttpSteps http;

  @Then("the response is the Swagger UI page")
  public void theResponseIsTheSwaggerUiPage() {
    http.response()
        .expectHeader()
        .contentTypeCompatibleWith(MediaType.TEXT_HTML)
        .expectBody(String.class)
        .value(page -> assertThat(page).contains("Swagger UI"));
  }
}
