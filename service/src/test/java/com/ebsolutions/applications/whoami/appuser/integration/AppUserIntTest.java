package com.ebsolutions.applications.whoami.appuser.integration;

import static io.cucumber.junit.platform.engine.Constants.FILTER_TAGS_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import com.ebsolutions.applications.whoami.SpringBootTestWithPersistence;
import io.cucumber.spring.CucumberContextConfiguration;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * The app-user module in the full application on Postgres (ADR 0003, 0004): the storage contract
 * against the JDBC adapter, the wiring scenarios, and the @e2e acceptance scenarios over HTTP.
 * Shares its Spring context and database with every other suite on
 * {@code @SpringBootTestWithPersistence}.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages({
  "features.appuser.acceptance",
  "features.appuser.storage",
  "features.appuser.wiring"
})
@ConfigurationParameter(
    key = GLUE_PROPERTY_NAME,
    value =
        "com.ebsolutions.applications.whoami.appuser.integration,"
            + "com.ebsolutions.applications.whoami.appuser.steps,"
            + "com.ebsolutions.applications.whoami.clock")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "@e2e or @storage or @wiring")
@CucumberContextConfiguration
@SpringBootTestWithPersistence
public class AppUserIntTest {}
