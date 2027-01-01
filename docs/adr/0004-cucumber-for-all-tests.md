# 0004. Cucumber for all tests

- **Status:** Accepted
- **Date:** 2026-11-03
- **Amended:** 2026-11-21 (how suites and their Spring contexts are organized)
- **Amended:** 2026-11-29 (integration suites end in `IntTest` instead of `IT`; `@SpringBootTestWithPersistence`)
- **Amended:** 2026-11-30 (the suite class is also the Spring context; which state needs resetting)

## Context

Business rules hidden in JUnit methods are invisible to non-developers, and test styles drift when
some tests are Gherkin and others are not.

## Decision

Every test is a Cucumber scenario, including domain rules and architecture rules. Domain features
are written for non-technical readers, using `Rule:` to group scenarios under plain-language rules.

### Suites

- Cucumber runs through the JUnit Platform Suite engine, because Maven Surefire cannot discover
  feature files by itself.
- Each suite is a `@Suite` class whose annotations select its feature package (`@SelectPackages`,
  for example `features.architecture`) and its glue package (`GLUE_PROPERTY_NAME`), and optionally
  filter by tag. Suites do not switch behavior with Spring profiles.
- A suite lives in its own test package, together with its step definitions. The suite class is
  also the Spring context the steps run in: it carries `@CucumberContextConfiguration` and the
  context annotations, because cucumber-spring requires exactly one such class on the glue path and
  the suite class is already there:

  |        Class        |                        Role                        |
  |---------------------|----------------------------------------------------|
  | `ArchitectureTest`  | The suite, and the Spring context the steps run in |
  | `ArchitectureSteps` | Step definitions                                   |

- Suites without Docker end in `Test` and run in Surefire (`mvn test`). Suites that need the full
  application and Postgres end in `IntTest` and run in Failsafe (`mvn verify`). `IntTest` says what
  the suite is where Failsafe's default `IT` is easy to misread; Surefire excludes `*IntTest`, which
  its own `*Test` pattern would otherwise match.

- Settings shared by every suite (report naming, output) live in
  `src/test/resources/junit-platform.properties`.

### Spring contexts

- Steps with no Spring needs (domain, architecture) use an empty context, because cucumber-spring
  requires one.
- Suites that need the full application put `@SpringBootTestWithPersistence` on their suite
  class. It is the only place that full-application context is
  defined, so Spring builds and caches it once for every suite. Its name says what the suites rely
  on, not which database `TestcontainersConfiguration` provides.

## Consequences

- Product owners and testers can read and review the rules directly.
- Domain error messages become part of the specification ("rejected because ..."), so changing a
  message means changing a feature file.
- Cucumber creates step classes anew for every scenario, but Spring contexts, their beans (fakes,
  the `TestClock`) and static fields live across scenarios. Steps that change such state reset it
  in a `@Before` hook.
- Purely technical checks (architecture, wiring) are slightly more verbose in Gherkin than in JUnit;
  we accept that for consistency.
- Adding a suite means adding a package with a suite class, its step classes and a feature folder;
  no shared configuration has to change.
- The suite class has two jobs: choosing the features and defining the Spring context. In return,
  the class that carries `@SpringBootTest` is the one Failsafe runs, so IntelliJ's test class naming
  inspection accepts it without a suppression.

## Alternatives considered

- **Gherkin only for business-facing behaviour, JUnit for the rest:** less indirection for
  technical tests, but two styles and no readable record of the domain rules.
- **A separate `*CucumberConfiguration` class per suite for the Spring context:** keeps the suite
  class to one job, but IntelliJ treats any class carrying `@SpringBootTest` as a JUnit test class
  and flags its name, which no name avoids without also matching Surefire's or Failsafe's patterns.
- **One suite with Spring profiles selecting the context:** fewer classes, but which context a
  scenario gets depends on how it is run, and different contexts cannot run in the same build.

