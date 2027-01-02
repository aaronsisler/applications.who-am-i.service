package com.ebsolutions.applications.whoami.appuser.application.port.out;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.domain.AppUser;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddressTakenException;
import java.time.Instant;
import java.util.Optional;

/**
 * Where app users are kept. Every implementation, real or fake, must pass the storage contract in
 * features/appuser/storage (ADR 0003).
 */
public interface AppUserStore {

  /**
   * Inserts the app user, or updates it if its id is already stored. {@code now} becomes {@code
   * updatedAt}, and also {@code createdAt} when the app user is new.
   *
   * @throws EmailAddressTakenException if another app user has the email address
   */
  AppUserView save(AppUser user, Instant now);

  Optional<AppUserView> findById(AppUserId id);
}
