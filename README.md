# aade-mydata-java

A lightweight, zero-bloat, framework-agnostic Java client for the Greek
[AADE myDATA](https://www.aade.gr/mydata) REST API.

No Spring. No Lombok. No heavyweight HTTP clients. Just the JDK standard library.

> **Status: early development.** The build and project skeleton exist; the client
> API is not implemented yet. See [Roadmap](#roadmap).

---

## Why

Existing clients are either tightly coupled to a framework or carry more
dependencies than the problem needs. This library aims to be the opposite:

- **Zero framework lock-in** — usable from plain Java, Spring, Quarkus, Micronaut, CLI, anything.
- **Zero runtime dependencies** — the JDK standard library only. JUnit is test-scoped.
- **Modern Java** — Records, sealed interfaces, pattern matching, `java.net.http.HttpClient`.
- **Explicit by design** — immutable models, fluent builders, sealed result types,
  and typed exceptions instead of arbitrary runtime failures.

## Requirements

| Requirement | Version |
|-------------|---------|
| Java        | 25 (LTS) |
| Maven       | 3.9+     |

## Building

```bash
mvn clean verify
```

Build with the release profile to run GPG signing (needed for publishing):

```bash
mvn clean verify -Prelease
```

> Make sure `JAVA_HOME` points at a JDK 25 installation. The build enforces
> this and will fail fast otherwise.

## Dependencies

| Dependency | Scope | Purpose |
|------------|-------|---------|
| `org.junit.jupiter:junit-jupiter` | test | Unit testing |

There are no runtime dependencies. XML (de)serialization is implemented with
the JDK's StAX API (`javax.xml.stream`).

## Roadmap

- [x] **Phase 1** - Project skeleton, `pom.xml`, build/publishing setup
- [x] **Phase 2** - Core invoice models (invoices, parties, VAT, payment methods)
- [x] **Phase 3** - ERP-core model completeness (classifications, payments, cancellations, requested documents, responses)
- [ ] **Phase 3B** - DGM (digital goods movement) and statement models
- [ ] **Phase 4** - StAX serialization / deserialization and XSD validation
- [ ] **Phase 5** - HTTP transport, configuration, authentication, base client
- [ ] **Phase 6** - Endpoint methods, sealed result types, exception mapping
- [ ] **Phase 7** - Builders / ergonomics, documentation, first release

Per-type coverage against the AADE schema is tracked in
[`docs/coverage.md`](docs/coverage.md).

## Contributing

Contributions are welcome. Please open an issue to discuss substantial changes
before submitting a pull request, and keep the zero-bloat constraint in mind:
new runtime dependencies need a strong justification.

## License

Licensed under the [Apache License, Version 2.0](LICENSE).

## Disclaimer

This is an independent, community project. It is not affiliated with, endorsed
by, or supported by the Independent Authority for Public Revenue (AADE) of Greece.
