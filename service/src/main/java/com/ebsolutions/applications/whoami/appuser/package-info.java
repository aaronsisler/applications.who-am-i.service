/**
 * App users: the people who use the application. Exposes nothing to other modules yet, and uses
 * only the conversions shared by web mappers (ADR 0002, 0015).
 */
@ApplicationModule(
    displayName = "App users",
    allowedDependencies = {"web :: mapping"})
@NullMarked
package com.ebsolutions.applications.whoami.appuser;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;
