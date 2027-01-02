package com.ebsolutions.applications.whoami.appuser.application.port.in;

import com.ebsolutions.applications.whoami.appuser.domain.EmailAddressTakenException;
import com.ebsolutions.applications.whoami.appuser.domain.InvalidAppUserException;

public interface CreateAppUserUseCase {

  /**
   * Creates an app user with a new id.
   *
   * @throws InvalidAppUserException if the details break an app user rule
   * @throws EmailAddressTakenException if another app user has the email address
   */
  AppUserView create(CreateAppUserCommand command);
}
