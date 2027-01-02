package com.ebsolutions.applications.whoami.appuser.domain;

import java.util.Objects;

/** A person who uses the application. Audit timestamps are not part of it (ADR 0010). */
public record AppUser(AppUserId id, EmailAddress emailAddress, String firstName, String lastName) {

  public static final int MAX_NAME_LENGTH = 45;

  public AppUser {
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(emailAddress, "emailAddress");
    requireName(firstName, "a first name");
    requireName(lastName, "a last name");
  }

  private static void requireName(String name, String what) {
    if (name == null || name.isEmpty()) {
      throw new InvalidAppUserException(what + " is required");
    }
    if (name.length() > MAX_NAME_LENGTH) {
      throw new InvalidAppUserException(
          what + " can be at most " + MAX_NAME_LENGTH + " characters");
    }
  }
}
