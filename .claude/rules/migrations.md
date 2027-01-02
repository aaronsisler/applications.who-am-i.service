---
paths:
  - "**/db/migration/*.sql"
  - "**/db/functions/**/*.sql"
  - "database/**"
---

# Database objects

- Tables, constraints and indexes are versioned migrations in `db/migration` (`V<n>__…`).
- Never modify a versioned migration that may have run anywhere; add a new one instead.
- Never reformat existing migrations, not even whitespace: Flyway checksums them.
- Timestamp columns are `timestamptz NOT NULL` without defaults (ADR 0010).
- Functions are repeatable migrations in `db/functions/<module>/R__<name>.sql`: `CREATE OR
  REPLACE FUNCTION` plus `COMMENT ON FUNCTION`, safe to run repeatedly. A changed signature needs
  `DROP FUNCTION IF EXISTS <name>(<old types>)` first.
- Read-only functions are `LANGUAGE sql STABLE`, so the planner can inline them.
- Leave table names unqualified (found through `search_path`); prefix parameters with `p_`.
- `database/sandbox` is hand-run scratch SQL in a `sandbox` schema; Flyway never runs it.
- Explain new Postgres concepts in `database/README.md` by comparison with SQL Server.

