# aade-mydata-java

A lightweight, zero-bloat, framework-agnostic Java client for the Greek
[AADE myDATA](https://www.aade.gr/mydata) REST API.

No Spring. No Lombok. No heavyweight HTTP clients. Just the JDK standard library
and Jackson XML.

> **Status: early development.** The build and project skeleton exist; the client
> API is not implemented yet. See [Roadmap](#roadmap).

---

## Why

Existing clients are either tightly coupled to a framework or carry more
dependencies than the problem needs. This library aims to be the opposite:

- **Zero framework lock-in** — usable from plain Java, Spring, Quarkus, Micronaut, CLI, anything.
- **Two dependencies** — the JDK and `jackson-dataformat-xml`. That's it.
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
| `com.fasterxml.jackson.dataformat:jackson-dataformat-xml` | compile | XML (de)serialization of myDATA payloads |
| `org.junit.jupiter:junit-jupiter` | test | Unit testing |

Nothing else is pulled in transitively beyond Jackson's own core modules and
Woodstox (Jackson's StAX backend).

## Roadmap

- [x] **Phase 1** — Project skeleton, `pom.xml`, build/publishing setup
- [ ] **Phase 2** — HTTP transport layer, configuration, authentication (AADE user/API key headers), base client
- [ ] **Phase 3** — Domain models (invoices, participants, classifications, payment methods)
- [ ] **Phase 4** — XML serialization / deserialization and validation
- [ ] **Phase 5** — Endpoint methods, sealed result types, exception mapping
- [ ] **Phase 6** — Test suite, documentation, first release

## Contributing

Contributions are welcome. Please open an issue to discuss substantial changes
before submitting a pull request, and keep the zero-bloat constraint in mind:
new runtime dependencies need a strong justification.

## License

Licensed under the [Apache License, Version 2.0](LICENSE).

## Disclaimer

This is an independent, community project. It is not affiliated with, endorsed
by, or supported by the Independent Authority for Public Revenue (AADE) of Greece.
