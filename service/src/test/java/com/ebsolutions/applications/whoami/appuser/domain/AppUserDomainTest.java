package com.ebsolutions.applications.whoami.appuser.domain;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import io.cucumber.spring.CucumberContextConfiguration;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ContextConfiguration;

/**
 * The app user rules, with no Spring and no fakes (ADR 0003). The empty context only exists because
 * cucumber-spring requires one (ADR 0004).
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features.appuser.domain")
@ConfigurationParameter(
    key = GLUE_PROPERTY_NAME,
    value = "com.ebsolutions.applications.whoami.appuser.domain")
@CucumberContextConfiguration
@ContextConfiguration(classes = AppUserDomainTest.Empty.class)
public class AppUserDomainTest {

  @Configuration(proxyBeanMethods = false)
  static class Empty {}
}
