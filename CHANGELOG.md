# Changelog

> **Release notes are published as
> [GitHub Releases](https://github.com/aaronsisler/applications.who-am-i.service/releases).**
> Every merge to `main` is released automatically, and its release notes are generated from the
> pull request title. See [Versioning and releases](./CONTRIBUTING.md#versioning-and-releases).
>
> This file only describes the baseline that later releases build on.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this
project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0]

The base application: it starts, connects to Postgres, and reports on itself. It has no business
features yet.

The same baseline was first released as `v0.0.1`, because its pull request title had no `#major`;
`v1.0.0` declares it as the first stable version.

### Added

- `GET /actuator/health` reports whether the application is up.
- `GET /actuator/info` identifies the running build: artifact, version and build time.
- Every other Actuator endpoint stays unexposed and answers 404.

