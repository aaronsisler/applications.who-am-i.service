## Prerequisites

|      Tool       |                                    Version                                     |                  Install                   |
|-----------------|--------------------------------------------------------------------------------|--------------------------------------------|
| JDK             | Amazon Corretto 25 ([ADR 0020](./docs/adr/0020-amazon-corretto-as-the-jdk.md)) | `sdk install java 25.0.5-amzn` (SDKMAN)    |
| Maven           | As required by the Maven Enforcer rule in the parent `pom.xml`                 | `sdk install maven`                        |
| Podman          | Any recent version, with Docker compatibility enabled (see below)              | See the Podman docs for your OS            |
| psql (optional) | Any recent version                                                             | `brew install libpq` (macOS)               |
| DBeaver (opt.)  | Any recent version                                                             | [dbeaver.io](https://dbeaver.io/download/) |

There is no Maven Wrapper. The build checks the Maven and Java versions with the Maven Enforcer
plugin and fails early with a clear message if either is too old. Use the current Corretto 25
patch release; `sdk list java | grep amzn` shows the available versions.

### Podman and Testcontainers

Tests and `TestApplication` start Postgres with Testcontainers, which looks for Docker's standard
socket. On macOS, let Podman answer there, once per machine:

```shell
sudo "$(brew --prefix)/opt/podman/bin/podman-mac-helper" install
podman machine stop
podman machine set --rootful
podman machine start
```

`ls -l /var/run/docker.sock` should then point to Podman's socket. No `DOCKER_HOST` variable is
needed, so this works from the terminal and from IntelliJ alike.

## Running locally

There are two ways to run the application, depending on whether you want to keep the data.

|                   |          Disposable database           |          Persistent database           |
|-------------------|----------------------------------------|----------------------------------------|
| Entry point       | `TestApplication` (test sources)       | `Application` with the `local` profile |
| Postgres          | Started by Testcontainers, random port | `compose.local.yaml`, `localhost:5432` |
| Data after a stop | Gone                                   | Kept in a Podman volume                |
| Database tools    | Not practical (port changes every run) | Yes, see below                         |

### Disposable database

Run `TestApplication` from IntelliJ (the green arrow on `main`), or:

```shell
mvn --projects service spring-boot:test-run
```

### Persistent database

The `local` profile expects Postgres 18 on `localhost:5432`, defined in `compose.local.yaml`.
The credentials there match `application-local.yaml`. Flyway creates the `auth` schema and runs
the migrations when the application starts.

|                                  Command                                  |                      What it does                       |
|---------------------------------------------------------------------------|---------------------------------------------------------|
| `podman compose --file compose.local.yaml up --detach`                    | Starts Postgres in the background                       |
| `mvn --projects service spring-boot:run -Dspring-boot.run.profiles=local` | Runs the application with the `local` profile           |
| `podman compose --file compose.local.yaml down`                           | Stops Postgres and keeps its data                       |
| `podman compose --file compose.local.yaml down --volumes`                 | Stops Postgres and deletes its data, for a fresh schema |

### Connecting to the database (DBeaver, psql)

Connection details live in two places, the standard Postgres split:

|            File            |                 Holds                  |           Where           |
|----------------------------|----------------------------------------|---------------------------|
| `database/pg_service.conf` | Host, port, database and user per name | This repo, shared         |
| `~/.pgpass`                | Passwords                              | Your home folder, private |

Never put passwords in `pg_service.conf`; deployed credentials live in Vault.

1. **Link the service file, once per machine** (from the repo root):

   ```shell
   ln -s "$(pwd)/database/pg_service.conf" ~/.pg_service.conf
   ```

   Use the symlink rather than the `PGSERVICEFILE` variable: DBeaver started from the Dock or
   Finder does not see variables set in your shell profile. If you already have a
   `~/.pg_service.conf`, copy the sections from this repo's file into it instead.

2. **Add the password to `~/.pgpass`, once per machine.** The format is
   `host:port:database:user:password`; the local password is in `compose.local.yaml`:

   ```text
   localhost:5432:auth:auth_app_user:CHANGE_ME
   ```

   Then restrict the file, or Postgres clients ignore it:

   ```shell
   chmod 600 ~/.pgpass
   ```
3. **Add the connection to DBeaver, once per machine:**

   ```shell
   database/dbeaver-create-connection.sh
   ```

   The script reads the service from `pg_service.conf` and creates a saved DBeaver connection
   that takes its password from `~/.pgpass`. Pass a service name to add another one
   (`database/dbeaver-create-connection.sh who-am-i--test`), or `--list` to see them all. Running
   it twice for the same service adds a duplicate.

4. **In psql:** `psql service=who-am-i--local`.

The name after `service=` is the section header in `pg_service.conf`. Names follow
`<service>--<flavor>`: the part after `--` says which environment it connects to, such as
`who-am-i--local` or `who-am-i--test`. To add another one, add a new section in that form, add
its password to your `~/.pgpass`, and run the script with its name.

## Tests

Every test is a Cucumber scenario ([ADR 0004](./docs/adr/0004-cucumber-for-all-tests.md)). Each
suite is a `@Suite` class next to its step definitions, selecting its feature folder and its
Spring context with annotations.

|   Command    |                             What it runs                             |
|--------------|----------------------------------------------------------------------|
| `mvn test`   | Suites ending in `Test`: fast, no containers                         |
| `mvn verify` | Also suites ending in `IT`, which start the application and Postgres |

## Code formatting

Formatting is automatic: you should never have to fix indentation or import order by hand.
The **build is the source of truth**. Every Maven build runs `spotless:check` in the `validate`
phase, so unformatted code fails within seconds, before anything compiles, locally and in the
pipeline alike. The IDE settings below just make sure your files are already correct when you
save them.

### Where each file type gets its formatting

|             File type             |         Formatted by         |           Rules come from            | Checked by the build |
|-----------------------------------|------------------------------|--------------------------------------|----------------------|
| Java (`.java`)                    | Spotless: google-java-format | `pom.xml` (pinned formatter version) | Yes                  |
| `pom.xml`                         | Spotless: sortPom            | `pom.xml`                            | Yes                  |
| Cucumber features (`.feature`)    | Spotless: Gherkin formatter  | `pom.xml`                            | Yes                  |
| Markdown (`.md`)                  | Spotless: flexmark           | `pom.xml`                            | Yes                  |
| YAML (`.yaml`, OpenAPI contracts) | IntelliJ formatter           | `.editorconfig`                      | Whitespace only      |
| Properties (`.properties`)        | Editor whitespace settings   | `.editorconfig`                      | Whitespace only      |
| SQL migrations (`db/migration`)   | **Nothing, ever**            | n/a                                  | No                   |

**Never reformat SQL migrations.** Flyway stores a checksum of every migration it has run.
Changing an applied migration, even just its whitespace, makes the application refuse to start
against any database where it already ran. Schema changes always go in a **new** migration.

### IDE setup (IntelliJ)

The project declares **Spotless Applier** as a required plugin; accept IntelliJ's prompt to
install it. It runs the same Spotless configuration as the build, so there is no formatter
version to keep in sync on your machine.

Then, under **Settings → Tools → Actions on Save**:

|      Option      |                                   Setting                                    |
|------------------|------------------------------------------------------------------------------|
| Run spotless     | **On** for file types **Java**, **Cucumber Scenario**, **XML**, **Markdown** |
| Reformat code    | **On** for file type **YAML** only                                           |
| Optimize imports | **Off** (Spotless orders and removes imports)                                |
| Rearrange code   | **Off**                                                                      |
| Run code cleanup | **Off**                                                                      |

Under **Settings → Editor → General → On Save**: remove trailing spaces on all lines, and
ensure every saved file ends with a line break. `.editorconfig` overrides these per file type
where needed.

After a save, Spotless takes a moment while Maven runs; the file then reloads formatted.

If saving fails with "No plugin found for prefix 'spotless'", check the project tree: test
sources must show as `[who-am-i-service]`, not `[who-am-i-service.test]`. IntelliJ splits a
module when main and test code compile with different settings, and Spotless Applier then runs
Maven in the wrong folder. Keep the compiler configuration the same for both, then reload the
Maven projects.

### Commands

|       Command        |                                      What it does                                      |
|----------------------|----------------------------------------------------------------------------------------|
| `mvn spotless:apply` | Formats everything Spotless covers. Run this when the build reports unformatted files. |
| `mvn spotless:check` | Checks formatting without changing anything; this is what the pipeline runs.           |

If the build fails on formatting, run `mvn spotless:apply`, review the diff, and commit again.

## Versioning and releases

We use [GitHub Flow](https://docs.github.com/en/get-started/using-github/github-flow): branch
from `main`, open a pull request, and merge when the checks pass. **Every merge to `main` is a
release** ([ADR 0016](./docs/adr/0016-versioning-and-releases.md)). The release workflow works
out the next version, builds and tests it, tags the commit `vX.Y.Z`, publishes a GitHub Release,
and deploys.

### How the version is chosen

The workflow takes the latest `v*` tag and bumps it based on the PR title:

| PR title contains | Bump  |    Example    |
|-------------------|-------|---------------|
| nothing (default) | Patch | 0.5.0 → 0.5.1 |
| `#minor`          | Minor | 0.5.1 → 0.6.0 |
| `#major`          | Major | 0.6.0 → 1.0.0 |

While we're below 1.0, breaking API changes are a **minor** bump, as
[Semantic Versioning](https://semver.org/spec/v2.0.0.html#spec-item-4) allows for 0.x versions.
Use `#major` only when we deliberately declare 1.0 or later make a breaking change after it.

### What this means for you

- **Never edit the version in the pom.** The version is `${revision}`, set by the pipeline with
  `-Drevision=…` and written into the published pom by the flatten plugin. Local builds use the
  default `revision` from the parent pom.
- **Write the PR title as a release note.** It becomes the entry in the GitHub Release, e.g.
  "Add acceptance tests for App User creation #minor". Explain the why in the PR description,
  which the release links to.
- **Merge with "Squash and merge".** The squash commit's message is the PR title, which is where
  the workflow looks for `#minor` and `#major`. Rebase merging is turned off because it would
  lose the PR title.
- **Release notes live in
  [GitHub Releases](https://github.com/aaronsisler/applications.who-am-i.service/releases)**,
  not in `CHANGELOG.md`, which is kept only for history before v0.5.0.

## Architecture decisions

Significant decisions are recorded as ADRs in [`docs/adr`](./docs/adr). If a PR makes a decision
that someone would later ask "why did we do it this way?" about, add the next numbered ADR and a
line in the ADR index in the same PR.
