package com.ebsolutions.applications.whoami.operations;

import static org.assertj.core.api.Assertions.assertThat;

import com.ebsolutions.applications.whoami.actuator.model.Health;
import com.ebsolutions.applications.whoami.actuator.model.Info;
import io.cucumber.java.en.Then;

/** Reads actuator responses into the models generated from contracts/inbound/actuator.yaml. */
public class MonitoringSteps {

  private final HttpSteps http;

  public MonitoringSteps(HttpSteps http) {
    this.http = http;
  }

  @Then("the application reports its health as {string}")
  public void theApplicationReportsItsHealthAs(String status) {
    Health health = http.response().expectBody(Health.class).returnResult().getResponseBody();
    assertThat(health).isNotNull();
    assertThat(health.getStatus()).isEqualTo(status);
  }

  @Then("the build information names the artifact {string}")
  public void theBuildInformationNamesTheArtifact(String artifact) {
    Info info = http.response().expectBody(Info.class).returnResult().getResponseBody();
    assertThat(info).isNotNull();
    assertThat(info.getBuild()).isNotNull();
    assertThat(info.getBuild().getArtifact()).isEqualTo(artifact);
    assertThat(info.getBuild().getVersion()).isNotBlank();
  }
}
