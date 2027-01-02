# Database

How this service creates and changes its database objects, written for someone who knows SQL
Server. Each step can be tried by hand in [`sandbox/`](./sandbox) before it goes into a migration.

## What lives where

```
service/src/main/resources/db/
├─ migration/               Versioned migrations (V1__, V2__ …): tables, constraints, indexes.
│                           Run once each, in order; never edited after they have run anywhere.
└─ functions/<module>/      Repeatable migrations (R__ …): functions. Run again whenever they change.

database/
├─ pg_service.conf          Connection details for psql and DBeaver (see CONTRIBUTING.md)
├─ README.md                This walkthrough
└─ sandbox/                 SQL you run by hand to experiment. Flyway never sees it.
```

Flyway runs both folders when the application starts (`spring.flyway.locations` in
`application.yaml`), and every `mvn verify` runs them against an empty Postgres, so a file that
doesn't work fails the build.

## Connecting

Instead of SSMS, use DBeaver or `psql`. With the local database running
(`podman compose --file compose.local.yaml up --detach`):

```shell
psql service=who-am-i--local          # needs psql: brew install libpq
podman exec -it who-am-i-postgres psql -U auth_app_user -d auth   # no local psql needed
```

Inside psql, lines starting with a backslash are psql's own commands: `\dt auth.*` lists tables
(like `sys.tables`), `\d auth.app_user` describes one (like `sp_help`), `\df auth.*` lists
functions, and `\sf auth.app_user_find_by_id` prints a function's source (like `sp_helptext`).
`\q` quits. [`sandbox/01-look-around.sql`](./sandbox/01-look-around.sql) runs them all.

## How an object gets created

1. **Write the SQL in a file.** A table goes in `db/migration/V<next>__<what>.sql`; a function in
   `db/functions/<module>/R__<name>.sql`.
2. **Flyway runs it on startup.** It runs versioned files it hasn't seen, in version order, then
   any repeatable file that is new or has changed.
3. **Flyway records it** in `auth.flyway_schema_history`, with a checksum of the file:

   ```
    installed_rank | version |         description          |  type  |  checksum   | success
   ----------------+---------+------------------------------+--------+-------------+---------
                 0 |         | << Flyway Schema Creation >> | SCHEMA |             | t
                 1 | 1       | create app user              | SQL    |   580657725 | t
                 2 |         | app user find by id          | SQL    | -1439093438 | t
   ```

   A versioned file has a version; a repeatable one doesn't. If a versioned file changes after it
   ran, its checksum no longer matches and Flyway refuses to start. To change a table, add a new
   versioned file (`V2__…`). A repeatable file is meant to change: a new checksum makes Flyway run
   it again.

4. **Inspect it** with psql or DBeaver.

5. **The tests prove it.** The storage contract (`features/appuser/storage`) calls every function
   through `JdbcAppUserStore`, against a fresh Postgres on every `mvn verify`.

## SQL Server to Postgres

|                          SQL Server                          |                                                                  Postgres                                                                   |
|--------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| `CREATE OR ALTER PROCEDURE` returning a result set           | `CREATE OR REPLACE FUNCTION … RETURNS TABLE (…)`. A Postgres `PROCEDURE` can't return rows; it is for work without results, run with `CALL` |
| `EXEC dbo.AppUserFindById @Id = '…'`                         | `SELECT * FROM app_user_find_by_id('…')`, or by name: `app_user_find_by_id(p_id => '…')`. A function is called inside a query               |
| `@Id` parameters                                             | Named parameters; this repo prefixes them `p_` so they can't clash with column names                                                        |
| `AS BEGIN … END`, batches separated by `GO`                  | `AS $$ … $$`: the body is a dollar-quoted string. No `GO`                                                                                   |
| `dbo`, the default schema                                    | `search_path` decides where unqualified names are looked up. Flyway and the application both set it to `auth`                               |
| Shared plan cache: compiled once, reused by every connection | No shared cache. Plans are cached per connection. A `STABLE` SQL function is usually inlined into the calling query instead                 |
| `ALTER` replaces a procedure, whatever its parameters        | `CREATE OR REPLACE` only if parameters and return type stay the same. Different parameters create an overload; see `03`                     |
| `sp_help`, `sp_helptext`                                     | `\d`, `\sf`                                                                                                                                 |
| `MS_Description` extended property                           | `COMMENT ON FUNCTION … IS '…'`, shown by `\df+`                                                                                             |
| `uniqueidentifier`                                           | `uuid`                                                                                                                                      |
| `datetimeoffset`                                             | `timestamptz`, which stores the instant in UTC and does **not** keep the offset it was given                                                |
| `nvarchar(n)`                                                | `varchar(n)` or `text`; strings are UTF-8, with no `N'…'` prefix                                                                            |
| `MERGE`, or `IF EXISTS … UPDATE ELSE INSERT`                 | `INSERT … ON CONFLICT (…) DO UPDATE`                                                                                                        |
| `OUTPUT inserted.*`                                          | `RETURNING …`                                                                                                                               |
| Identifiers match case-insensitively                         | Unquoted names are folded to lowercase, hence `snake_case` everywhere                                                                       |

## Walkthrough: `app_user_find_by_id`

[`R__app_user_find_by_id.sql`](../service/src/main/resources/db/functions/appuser/R__app_user_find_by_id.sql)
is commented line by line. The parts that differ most from T-SQL:

- **`RETURNS TABLE (…)`** is the contract: callers get exactly these columns and types. It is
  closest to an inline table-valued function.
- **`LANGUAGE sql`**: plain SQL, no procedural code. With the default setting
  `check_function_bodies`, Postgres checks the query against the tables when the function is
  created, so a misspelled column fails the migration. PL/pgSQL bodies (`LANGUAGE plpgsql`) are
  only fully checked when they first run.
- **`STABLE`** says the function doesn't write and gives the same answer within one statement.
  That lets the planner inline it, so `EXPLAIN` shows the real plan:

  ```
  EXPLAIN SELECT * FROM app_user_find_by_id('01a2d3c2-82a9-710e-b6a1-2dad7bd3b923');
   Index Scan using app_user_pkey on app_user u  (cost=0.14..8.16 rows=1 width=128)
     Index Cond: (id = '01a2d3c2-82a9-710e-b6a1-2dad7bd3b923'::uuid)
  ```

  Marked `VOLATILE`, the plan would show only `Function Scan on …`, hiding the query inside;
  [`sandbox/02-your-first-function.sql`](./sandbox/02-your-first-function.sql) shows both.

In Java, the adapter calls it like any query:
`jdbc.sql("select * from app_user_find_by_id(:id)")`, mapping the same columns as before.

## The sandbox

The scripts create everything in a `sandbox` schema and drop it at the end, so they leave the
application's objects alone. Run one with
`psql service=who-am-i--local -f database/sandbox/<file>`, or without psql:
`podman exec -i who-am-i-postgres psql -U auth_app_user -d auth < database/sandbox/<file>`.

|                                Script                                |                         What it shows                         |
|----------------------------------------------------------------------|---------------------------------------------------------------|
| [`01-look-around.sql`](./sandbox/01-look-around.sql)                 | Schemas, tables, functions and Flyway's history; read-only    |
| [`02-your-first-function.sql`](./sandbox/02-your-first-function.sql) | Creating and calling a function; `STABLE` vs `VOLATILE` plans |
| [`03-changing-a-function.sql`](./sandbox/03-changing-a-function.sql) | What `CREATE OR REPLACE` can change, overloads, and `DROP`    |

## Adding a function

1. Try it in a sandbox script first.
2. Put it in `db/functions/<module>/R__<name>.sql`, written as `CREATE OR REPLACE FUNCTION`, with
   a `COMMENT ON FUNCTION`.
3. Call it from the module's JDBC adapter.
4. Make sure the storage contract covers it, then run `mvn verify`.
5. Changing its parameters or return type later? Add `DROP FUNCTION IF EXISTS <name>(<old types>);`
   above the `CREATE` in the same file. Otherwise a new signature becomes an overload next to the
   old one, and `IF EXISTS` keeps the file safe to run again.

