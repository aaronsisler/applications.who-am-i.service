package com.ebsolutions.applications.whoami.appuser.steps;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import org.jspecify.annotations.Nullable;

/** What a request to create or look up an app user ended in, however it was sent. */
record AppUserOutcome(@Nullable AppUserView user, @Nullable Rejection rejection) {

  enum Rejection {
    EMAIL_ADDRESS_TAKEN,
    INVALID,
    NOT_FOUND
  }

  static AppUserOutcome succeeded(AppUserView user) {
    return new AppUserOutcome(user, null);
  }

  static AppUserOutcome rejected(Rejection rejection) {
    return new AppUserOutcome(null, rejection);
  }
}
