package com.ebsolutions.applications.whoami.web.mapping;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.jspecify.annotations.Nullable;

/** Conversions every web mapper needs. Mappers extend this; it is not a mapper itself. */
public interface CommonWebMappings {

  default @Nullable OffsetDateTime toOffsetDateTime(@Nullable Instant instant) {
    return instant == null ? null : instant.atOffset(ZoneOffset.UTC);
  }

  default @Nullable Instant toInstant(@Nullable OffsetDateTime dateTime) {
    return dateTime == null ? null : dateTime.toInstant();
  }
}
