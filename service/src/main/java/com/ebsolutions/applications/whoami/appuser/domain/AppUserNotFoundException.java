package com.ebsolutions.applications.whoami.appuser.domain;

/** No app user has the requested id. */
public class AppUserNotFoundException extends RuntimeException {

  public AppUserNotFoundException() {
    super("no app user has this id");
  }
}
