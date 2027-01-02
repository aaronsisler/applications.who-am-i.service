package com.ebsolutions.applications.whoami.appuser.steps;

import static org.assertj.core.api.Assertions.assertThat;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import java.time.Instant;
import java.util.Map;

/** Compares an app user with a feature table; only the rows in the table are checked. */
final class AppUserDetails {

  private AppUserDetails() {}

  static void assertMatches(AppUserView user, Map<String, String> expected) {
    expected.forEach(
        (field, value) -> {
          switch (field) {
            case "emailAddress" -> assertThat(user.emailAddress()).isEqualTo(value);
            case "firstName" -> assertThat(user.firstName()).isEqualTo(value);
            case "lastName" -> assertThat(user.lastName()).isEqualTo(value);
            case "createdAt" -> assertThat(user.createdAt()).isEqualTo(Instant.parse(value));
            case "updatedAt" -> assertThat(user.updatedAt()).isEqualTo(Instant.parse(value));
            default -> throw new IllegalArgumentException("Unknown app user field: " + field);
          }
        });
  }
}
