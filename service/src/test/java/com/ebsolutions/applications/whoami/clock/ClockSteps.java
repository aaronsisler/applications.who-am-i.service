package com.ebsolutions.applications.whoami.clock;

import io.cucumber.java.Before;
import io.cucumber.java.en.Given;
import java.time.Instant;
import lombok.RequiredArgsConstructor;

/** Shared by every suite that lists this package in its glue. */
@RequiredArgsConstructor
public class ClockSteps {

  private final TestClock clock;

  @Before
  public void resetClock() {
    clock.reset();
  }

  @Given("the time is {string}")
  public void theTimeIs(String instant) {
    clock.setTo(Instant.parse(instant));
  }
}
