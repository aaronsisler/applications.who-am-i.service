package com.ebsolutions.applications.whoami.appuser.domain;

import com.fasterxml.uuid.Generators;
import com.fasterxml.uuid.impl.TimeBasedEpochGenerator;
import java.util.Objects;
import java.util.UUID;

/** The only identifier of an app user: a UUIDv7, also its primary key and its id in the API. */
public record AppUserId(UUID value) {

  private static final TimeBasedEpochGenerator GENERATOR = Generators.timeBasedEpochGenerator();

  public AppUserId {
    Objects.requireNonNull(value, "value");
  }

  public static AppUserId newId() {
    return new AppUserId(GENERATOR.generate());
  }
}
