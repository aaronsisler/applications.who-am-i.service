package com.ebsolutions.applications.whoami.appuser.adapter.in.web;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;

import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.in.GetAppUserUseCase;
import io.cucumber.spring.CucumberContextConfiguration;
import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/**
 * The web adapter in a web slice, with both use cases mocked: for an inbound adapter, the call it
 * makes is the behaviour (ADR 0003). The slice also loads every controller advice, so the module's
 * problem handler and the global one are both in play.
 *
 * <p>In the controller's package because the controller and its mapper are package-private.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features.appuser.web")
@ConfigurationParameter(
    key = GLUE_PROPERTY_NAME,
    value = "com.ebsolutions.applications.whoami.appuser.adapter.in.web")
@CucumberContextConfiguration
@WebMvcTest(AppUserController.class)
@Import(AppUserWebMapperImpl.class)
public class AppUserWebTest {

  @MockitoBean CreateAppUserUseCase createAppUserUseCase;
  @MockitoBean GetAppUserUseCase getAppUserUseCase;
}
