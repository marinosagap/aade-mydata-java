# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Fixed

- Large responses (for example `RequestDocs` over a long period) no longer
  fail with `JAXP00010003: The length of entity "[xml]" ... exceeds the
  "100,000" limit` on JDK 24 and later. The document inside the WCF
  `<string>` wrapper is escaped text, and the JDK counts each `&lt;`/`&gt;`
  against `jdk.xml.maxGeneralEntitySizeLimit`; the reader now raises that
  limit and `jdk.xml.totalEntitySizeLimit` to 64 MiB. DTDs stay disabled, so
  no entity can expand.

## [0.2.0] - 2026-11-30

First release published to Maven Central.

### Added

- `Automatic-Module-Name: io.github.marinosagap.aade.mydata` in the jar
  manifest, so modular applications get a stable module name.
- Tolerant decoding for live AADE responses: bounded WCF/SOAP envelope
  unwrapping and local-name root matching, exposed as `MydataXml.fromResponse`.
- `RequestMyIncome` and `RequestMyExpenses` support through
  `requestMyIncome`/`requestMyExpenses`, the `BookInfo` and
  `RequestedBookInfo` models, `BookInfoCriteria`, and a derived
  `requestedBookInfo-v1.0.xsd` for offline validation.

### Documentation

- Javadoc now has a landing page (`overview.html`) and a description for every
  package, including `xml`, `model.request`, `model.response` and
  `model.enums`. `Party` accessors document their return values.

### Changed

- Lowered the baseline from Java 25 to Java 17. The library is compiled with
  `--release 17` and runs on any JDK from 17 up. The build now requires JDK 17+
  instead of 25+.

### Fixed

- `xs:time` values carrying a UTC designator, such as
  `06:50:00.0000000Z`, now decode as `LocalTime` instead of failing. The
  offset is discarded and the wall-clock digits AADE wrote are kept.
- `transactionMode` code `0` now decodes as `TransactionMode.ACCEPTANCE`.
  AADE emits it in the expenses classifications of real book responses even
  though the schema allows only 1–2; it remains invalid for submission.

## 0.1.0 - 2026-10-22

Internal milestone; never published.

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
- Phase 3 ERP-core model completeness:
  - Complete `InvoiceHeader` (31/31), `InvoiceDetails` (33/33),
    `InvoiceSummary` (10/10) and `PaymentMethodDetail` (8/8) fields.
  - Classification, payment-method, cancellation, requested-document and
    response models.
  - 21 new enums (classification types and categories, tax and fuel tables,
    movement/line types, entity and transmission types, response status).
  - `docs/coverage.md` mapping every in-scope XSD type to its Java type.
- Phase 4 StAX XML codec and XSD validation:
  - Serialization and deserialization for all eight validatable v2.0.2 root
    documents.
  - Reflective record mapping; component order and names follow the XSD.
  - Cross-namespace support for income/expense classifications and payment
    methods.
  - Bundled AADE v2.0.2 schemas, including `TransportTypes`, with offline
    validation and secure parsing.
  - Strict unknown-enum failures and forward-compatible unknown-element skipping.
  - Golden-document, round-trip, namespace, security and validation tests.
- Phase 5 HTTP transport and base client:
  - Immutable ERP-channel configuration with test/production environments,
    credentials, base-URI override and connect/request timeouts.
  - `MydataClient` with authenticated `java.net.http.HttpClient` transport,
    explicit client ownership, thread safety and idempotent close.
  - Immutable `MydataRequest`/`MydataResponse` values with defensive copies,
    query encoding and case-insensitive headers.
  - Typed connection, timeout and interruption exceptions; every HTTP status is
    returned without retrying or following redirects.
  - Loopback transport tests; no live AADE calls.
- Phase 6 typed ERP endpoints and sealed results:
  - `MydataClient` methods for invoices, income/expense classifications,
    payments, cancellation, requested documents, VAT information and E3
    information.
  - Immutable `RequestDocsCriteria` and `PeriodInfoCriteria` with `LocalDate`
    formatting and continuation-token support.
  - Sealed `MydataResult<T>` with `Success`/`Failure` and sealed
    `MydataFailure` with HTTP, AADE API and protocol variants.
  - Business `ResponseDoc` errors from submission endpoints preserved as
    success values on 2xx; query endpoints map an unexpected `ResponseDoc` with
    errors to `MydataApiFailure`, and one without errors to
    `MydataProtocolFailure`.
  - Loopback endpoint tests; no live AADE calls.
- Phase 7 builders, documentation and release preparation:
  - Nested builders and `builder()` factories for all 27 records reachable from
    `InvoicesDoc`, `IncomeClassificationsDoc`, `ExpensesClassificationsDoc`
    and `PaymentMethodsDoc`.
  - Lower-camel builder methods, reusable builders, lazy list `addX(...)`
    methods, whole-list replacements and defensive copying.
  - Builder-only XSD validation and codec round-trip tests for all four
    submission roots, including a complete invoice with parties, movement,
    lines, taxes, classifications and payments.
  - Builder-based README quickstart and package documentation.
  - Release preparation for the first public release; publication is performed
    separately.

[Unreleased]: https://github.com/marinosagap/aade-mydata-java/compare/v0.2.0...HEAD
[0.2.0]: https://github.com/marinosagap/aade-mydata-java/releases/tag/v0.2.0
