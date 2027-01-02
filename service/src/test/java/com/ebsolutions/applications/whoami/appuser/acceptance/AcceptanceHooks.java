package com.ebsolutions.applications.whoami.appuser.acceptance;

import io.cucumber.java.Before;
import lombok.RequiredArgsConstructor;

/** The fake store is a bean of the suite's context and outlives each scenario (ADR 0004). */
@RequiredArgsConstructor
public class AcceptanceHooks {

  private final FakeAppUserStore store;

  @Before
  public void emptyTheStore() {
    store.clear();
  }
}
