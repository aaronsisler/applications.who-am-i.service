package com.ebsolutions.applications.whoami.clock;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * A clock scenarios can set ("Given the time is ..."), so timestamps are exact (ADR 0010). It lives
 * as long as its Spring context, across scenarios, so {@link ClockSteps} resets it before each.
 */
public class TestClock extends Clock {

  /** The time every scenario starts at, unless it sets another. */
  public static final Instant START = Instant.parse("2027-01-01T00:00:00Z");

  private volatile Instant now = START;

  public void setTo(Instant instant) {
    now = instant;
  }

  public void reset() {
    now = START;
  }

  @Override
  public ZoneId getZone() {
    return ZoneOffset.UTC;
  }

  @Override
  public Clock withZone(ZoneId zone) {
    return Clock.fixed(now, zone);
  }

  @Override
  public Instant instant() {
    return now;
  }
}
