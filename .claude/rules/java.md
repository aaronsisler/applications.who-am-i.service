---
paths:
  - "**/*.java"
---

# Java

- Domain and application layers: records, no Lombok, no Spring, no Jackson, no SQL (ADR 0001).
- Every package in `src/main` has a `package-info.java` with `@NullMarked`; mark exceptions
  `@Nullable`. Test packages don't need one.
- Adapters depend on ports, never on services (ADR 0001).
- Inject through `final` fields and Lombok's `@RequiredArgsConstructor`, not a hand-written
  constructor. This includes step classes. The domain and application layers use no Lombok, so
  they write the constructor by hand (ADR 0001).
- Never use `@Autowired`, on fields, setters or constructors. Spring recommends constructor
  injection: dependencies are visible in the constructor, fields can be `final`, and a class can be
  created with `new` in a test without Spring. A single constructor needs no `@Autowired`.
- Ids are UUIDv7 from `newId()` (ADR 0014); timestamps come from the injected `Clock` (ADR 0010).
- Web mapping uses MapStruct with plain `@Mapper`; shared conversions extend
  `CommonWebMappings` (ADR 0015).
- Controllers implement the generated `*Api` interface with only `@RestController`: don't repeat
  mapping or validation annotations, and never add `@Validated` (ADR 0021).
- Classes annotated with `@Configuration` or `@TestConfiguration` end in `Configuration`, as in
  Spring's own code; choose a name that doesn't clash with a Spring class (`WebCorsConfiguration`,
  not `CorsConfiguration`). `@ConfigurationProperties` classes end in `Properties`.
- Never use `@Value`. Settings live in `application.yaml` and bind to a `@ConfigurationProperties`
  record, enabled with `@EnableConfigurationProperties` on the `@Configuration` class that uses it
  and injected through the constructor (as `CorsProperties` and `WebCorsConfiguration` do). The
  binding is typed, validated at startup, and lists a module's settings in one place.
- Never edit generated code under `target/`.

