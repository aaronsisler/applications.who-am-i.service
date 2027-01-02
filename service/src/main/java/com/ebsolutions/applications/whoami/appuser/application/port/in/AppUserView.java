package com.ebsolutions.applications.whoami.appuser.application.port.in;

import java.time.Instant;
import java.util.UUID;

/** An app user as stored, with its audit timestamps (ADR 0010). */
public record AppUserView(
    UUID id,
    String emailAddress,
    String firstName,
    String lastName,
    Instant createdAt,
    Instant updatedAt) {}
