package com.ebsolutions.applications.whoami.appuser.acceptance;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.application.port.out.AppUserStore;
import com.ebsolutions.applications.whoami.appuser.domain.AppUser;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddressTakenException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * An in-memory store that behaves like the JDBC adapter; the storage contract proves it. Never a
 * Spring component, so it can't be wired into the application (ADR 0003).
 */
public class FakeAppUserStore implements AppUserStore {

  private final Map<UUID, AppUserView> users = new HashMap<>();

  public synchronized void clear() {
    users.clear();
  }

  @Override
  public synchronized AppUserView save(AppUser user, Instant now) {
    UUID id = user.id().value();
    String emailAddress = user.emailAddress().value();
    boolean taken =
        users.values().stream()
            .anyMatch(other -> !other.id().equals(id) && other.emailAddress().equals(emailAddress));
    if (taken) {
      throw new EmailAddressTakenException();
    }
    AppUserView existing = users.get(id);
    AppUserView saved =
        new AppUserView(
            id,
            emailAddress,
            user.firstName(),
            user.lastName(),
            existing == null ? now : existing.createdAt(),
            now);
    users.put(id, saved);
    return saved;
  }

  @Override
  public synchronized Optional<AppUserView> findById(AppUserId id) {
    return Optional.ofNullable(users.get(id.value()));
  }
}
