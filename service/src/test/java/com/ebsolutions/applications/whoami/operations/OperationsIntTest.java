package com.ebsolutions.applications.whoami.operations;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import com.ebsolutions.applications.whoami.SpringBootTestWithPersistence;
import io.cucumber.spring.CucumberContextConfiguration;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * What operators and developers reach on the running application: health, build information and API
 * documentation. Runs in Failsafe, against the full application and its database (ADR 0004).
 *
 * <p>Also the suite's Spring context: cucumber-spring reads it from this class because it is in the
 * glue package and carries {@code @CucumberContextConfiguration}.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features.operations")
@ConfigurationParameter(
    key = GLUE_PROPERTY_NAME,
    value = "com.ebsolutions.applications.whoami.operations")
@CucumberContextConfiguration
@SpringBootTestWithPersistence
public class OperationsIntTest {}
