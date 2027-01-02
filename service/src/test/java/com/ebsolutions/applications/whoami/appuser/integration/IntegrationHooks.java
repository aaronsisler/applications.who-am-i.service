package com.ebsolutions.applications.whoami.appuser.integration;

import io.cucumber.java.Before;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;

/** The database outlives each scenario, so every scenario starts with an empty table. */
@RequiredArgsConstructor
public class IntegrationHooks {

  private final JdbcClient jdbc;

  @Before
  public void emptyTheAppUserTable() {
    jdbc.sql("delete from app_user").update();
  }
}
