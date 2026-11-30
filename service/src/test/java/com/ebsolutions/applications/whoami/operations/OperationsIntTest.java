package com.ebsolutions.applications.whoami.operations;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * What operators and developers reach on the running application: health, build information and API
 * documentation. Starts the full application against Postgres, so it runs in Failsafe (ADR 0004).
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features.operations")
@ConfigurationParameter(
    key = GLUE_PROPERTY_NAME,
    value = "com.ebsolutions.applications.whoami.operations")
public class OperationsIntTest {}
