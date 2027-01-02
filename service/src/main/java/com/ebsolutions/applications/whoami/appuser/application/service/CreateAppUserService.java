package com.ebsolutions.applications.whoami.appuser.application.service;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserCommand;
import com.ebsolutions.applications.whoami.appuser.application.port.in.CreateAppUserUseCase;
import com.ebsolutions.applications.whoami.appuser.application.port.out.AppUserStore;
import com.ebsolutions.applications.whoami.appuser.domain.AppUser;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddress;
import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

public class CreateAppUserService implements CreateAppUserUseCase {

  private final AppUserStore store;
  private final Clock clock;

  public CreateAppUserService(AppUserStore store, Clock clock) {
    this.store = store;
    this.clock = clock;
  }

  @Override
  public AppUserView create(CreateAppUserCommand command) {
    AppUser user =
        new AppUser(
            AppUserId.newId(),
            new EmailAddress(command.emailAddress()),
            command.firstName(),
            command.lastName());
    // Microseconds: the precision Postgres stores, so a value read back equals the one written
    Instant now = clock.instant().truncatedTo(ChronoUnit.MICROS);
    return store.save(user, now);
  }
}
