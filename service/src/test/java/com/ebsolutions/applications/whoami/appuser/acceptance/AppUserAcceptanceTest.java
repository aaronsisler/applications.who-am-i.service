package com.ebsolutions.applications.whoami.appuser.acceptance;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.in.GetAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.service.CreateAppUserService;
import com.ebsolutions.applications.whoami.appuser.application.service.GetAppUserService;
import com.ebsolutions.applications.whoami.clock.TestClock;
import io.cucumber.spring.CucumberContextConfiguration;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;

/**
 * The app-user use cases against the in-memory store, asserting on state (ADR 0003), plus the
 * storage contract run against that same fake. No web server, no database: milliseconds.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages({"features.appuser.acceptance", "features.appuser.storage"})
@ConfigurationParameter(
    key = GLUE_PROPERTY_NAME,
    value =
        "com.ebsolutions.applications.whoami.appuser.acceptance,"
            + "com.ebsolutions.applications.whoami.appuser.steps,"
            + "com.ebsolutions.applications.whoami.clock")
@CucumberContextConfiguration
@ContextConfiguration(classes = AppUserAcceptanceTest.Core.class)
public class AppUserAcceptanceTest {

  /** The use cases as plain objects, on the fake store and a clock the scenarios control. */
  @TestConfiguration(proxyBeanMethods = false)
  static class Core {

    @Bean
    FakeAppUserStore appUserStore() {
      return new FakeAppUserStore();
    }

    @Bean
    TestClock testClock() {
      return new TestClock();
    }

    @Bean
    CreateAppUserUseCase createAppUserUseCase(FakeAppUserStore store, TestClock clock) {
      return new CreateAppUserService(store, clock);
    }

    @Bean
    GetAppUserUseCase getAppUserUseCase(FakeAppUserStore store) {
      return new GetAppUserService(store);
    }
  }
}
