package com.ebsolutions.applications.whoami.architecture;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import io.cucumber.spring.CucumberContextConfiguration;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;

/**
 * Architecture rules: no application, no database (ADR 0004).
 *
 * <p>Also the suite's Spring context. The steps need no Spring, but cucumber-spring requires one
 * {@code @CucumberContextConfiguration} on the glue path, so this starts an empty context, which
 * takes milliseconds.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features.architecture")
@ConfigurationParameter(
    key = GLUE_PROPERTY_NAME,
    value = "com.ebsolutions.applications.whoami.architecture")
@CucumberContextConfiguration
@ContextConfiguration(classes = ArchitectureTest.Empty.class)
public class ArchitectureTest {

  @Configuration(proxyBeanMethods = false)
  static class Empty {}
}
