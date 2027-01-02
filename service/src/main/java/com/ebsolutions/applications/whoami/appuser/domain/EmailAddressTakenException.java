package com.ebsolutions.applications.whoami.appuser.domain;

/** Another app user already has this email address. */
public class EmailAddressTakenException extends RuntimeException {

  public EmailAddressTakenException() {
    super("another app user already has this email address");
  }
}
