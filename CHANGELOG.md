# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Initial Maven project configuration (`pom.xml`).
  - Java 25 as the compiler target (`maven.compiler.release`).
  - JUnit Jupiter 6 (test scope); no runtime dependencies.
  - Maven Central publication setup: `maven-source-plugin`,
    `maven-javadoc-plugin`, `central-publishing-maven-plugin`, and a `release`
    profile with `maven-gpg-plugin` signing.
  - `maven-enforcer-plugin` rules requiring Java 25+ and Maven 3.9+.
  - Apache-2.0 license, developer and SCM metadata.
- Project scaffolding: `README.md`, `LICENSE`, `.gitignore`.
- Phase 2 domain model: immutable records and enums for invoices, parties, VAT,
  payments and the `InvoicesDoc` root. Component names and declaration order
  match the AADE XML schema v2.0.2.

[Unreleased]: https://github.com/marinosagap/aade-mydata-java/commits/main
