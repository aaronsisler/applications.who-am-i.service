package com.ebsolutions.applications.whoami.appuser.steps;

import java.util.UUID;

/**
 * How acceptance steps reach the application: through the use cases, or over HTTP for @e2e
 * scenarios (ADR 0003). The same feature files run either way.
 */
interface AppUserDriver {

  AppUserOutcome create(String emailAddress, String firstName, String lastName);

  AppUserOutcome lookUp(UUID id);
}
