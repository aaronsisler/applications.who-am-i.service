package com.ebsolutions.applications.whoami.appuser.steps;

import static com.ebsolutions.applications.whoami.appuser.steps.AppUserOutcome.Rejection.EMAIL_ADDRESS_TAKEN;
import static com.ebsolutions.applications.whoami.appuser.steps.AppUserOutcome.Rejection.INVALID;
import static com.ebsolutions.applications.whoami.appuser.steps.AppUserOutcome.Rejection.NOT_FOUND;

import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserCommand;
import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.in.GetAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserNotFoundException;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddressTakenException;
import com.ebsolutions.applications.whoami.appuser.domain.InvalidAppUserException;
import java.util.UUID;

/** Calls the use cases directly: fast, and no HTTP in the way. */
record CoreAppUserDriver(CreateAppUserUseCase createAppUser, GetAppUserUseCase getAppUser)
    implements AppUserDriver {

  @Override
  public AppUserOutcome create(String emailAddress, String firstName, String lastName) {
    try {
      return AppUserOutcome.succeeded(
          createAppUser.create(new CreateAppUserCommand(emailAddress, firstName, lastName)));
    } catch (EmailAddressTakenException e) {
      return AppUserOutcome.rejected(EMAIL_ADDRESS_TAKEN);
    } catch (InvalidAppUserException e) {
      return AppUserOutcome.rejected(INVALID);
    }
  }

  @Override
  public AppUserOutcome lookUp(UUID id) {
    try {
      return AppUserOutcome.succeeded(getAppUser.get(new AppUserId(id)));
    } catch (AppUserNotFoundException e) {
      return AppUserOutcome.rejected(NOT_FOUND);
    }
  }
}
