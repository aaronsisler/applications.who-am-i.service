package com.ebsolutions.applications.whoami.appuser.domain;

import java.util.Locale;

/**
 * An app user's email address, always in lowercase, so addresses that differ only in letter case
 * are the same address.
 */
public record EmailAddress(String value) {

  public static final int MAX_LENGTH = 100;

  public EmailAddress {
    if (value == null || value.isEmpty()) {
      throw new InvalidAppUserException("an email address is required");
    }
    value = value.toLowerCase(Locale.ROOT);
    if (value.length() > MAX_LENGTH) {
      throw new InvalidAppUserException(
          "an email address can be at most " + MAX_LENGTH + " characters");
    }
    int at = value.indexOf('@');
    if (at <= 0 || at != value.lastIndexOf('@') || at == value.length() - 1) {
      throw new InvalidAppUserException("an email address needs one @ with text on both sides");
    }
  }
}
