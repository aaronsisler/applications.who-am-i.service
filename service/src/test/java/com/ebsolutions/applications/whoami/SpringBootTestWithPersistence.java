package com.ebsolutions.applications.whoami;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import com.ebsolutions.applications.whoami.clock.TestClockConfiguration;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * The whole application on a random port, backed by the database from {@link
 * TestcontainersConfiguration}, with a RestTestClient bean bound to that port and a {@link
 * com.ebsolutions.applications.whoami.clock.TestClock} in place of the system clock.
 *
 * <p>Every suite that needs the full application uses this one annotation, so Spring builds the
 * context and starts the database container once for all of them (ADR 0004).
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@SpringBootTest(webEnvironment = RANDOM_PORT)
@AutoConfigureRestTestClient
@Import({TestcontainersConfiguration.class, TestClockConfiguration.class})
public @interface SpringBootTestWithPersistence {}
