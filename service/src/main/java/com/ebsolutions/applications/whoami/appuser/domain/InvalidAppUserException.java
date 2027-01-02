package com.ebsolutions.applications.whoami.appuser.domain;

/**
 * An app user's details break one of its rules. The message names the rule and never contains the
 * rejected value, so it is safe to log.
 */
public class InvalidAppUserException extends RuntimeException {

  public InvalidAppUserException(String rule) {
    super(rule);
  }
}
