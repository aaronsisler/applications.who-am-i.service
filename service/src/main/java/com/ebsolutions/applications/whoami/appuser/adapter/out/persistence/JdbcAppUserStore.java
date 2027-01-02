package com.ebsolutions.applications.whoami.appuser.adapter.out.persistence;

import com.ebsolutions.applications.whoami.appuser.application.port.in.AppUserView;
import com.ebsolutions.applications.whoami.appuser.application.port.out.AppUserStore;
import com.ebsolutions.applications.whoami.appuser.domain.AppUser;
import com.ebsolutions.applications.whoami.appuser.domain.AppUserId;
import com.ebsolutions.applications.whoami.appuser.domain.EmailAddressTakenException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class JdbcAppUserStore implements AppUserStore {

  private static final String COLUMNS =
      "id, email_address, first_name, last_name, created_at, updated_at";

  private final JdbcClient jdbc;

  /** One upsert: a conflict on the id updates the row, and created_at never changes (ADR 0005). */
  @Override
  public AppUserView save(AppUser user, Instant now) {
    try {
      return jdbc.sql(
              """
              insert into app_user (%s)
              values (:id, :emailAddress, :firstName, :lastName, :now, :now)
              on conflict (id) do update set
                email_address = excluded.email_address,
                first_name = excluded.first_name,
                last_name = excluded.last_name,
                updated_at = excluded.updated_at
              returning %s
              """
                  .formatted(COLUMNS, COLUMNS))
          .param("id", user.id().value())
          .param("emailAddress", user.emailAddress().value())
          .param("firstName", user.firstName())
          .param("lastName", user.lastName())
          .param("now", now.atOffset(ZoneOffset.UTC))
          .query(JdbcAppUserStore::toView)
          .single();
    } catch (DuplicateKeyException e) {
      // The id conflict is handled by the upsert, so this is the unique email address
      throw new EmailAddressTakenException();
    }
  }

  /** Through the database function in db/functions/appuser/R__app_user_find_by_id.sql. */
  @Override
  public Optional<AppUserView> findById(AppUserId id) {
    return jdbc.sql("select * from app_user_find_by_id(:id)")
        .param("id", id.value())
        .query(JdbcAppUserStore::toView)
        .optional();
  }

  private static AppUserView toView(ResultSet row, int rowNumber) throws SQLException {
    return new AppUserView(
        row.getObject("id", UUID.class),
        row.getString("email_address"),
        row.getString("first_name"),
        row.getString("last_name"),
        row.getObject("created_at", OffsetDateTime.class).toInstant(),
        row.getObject("updated_at", OffsetDateTime.class).toInstant());
  }
}
