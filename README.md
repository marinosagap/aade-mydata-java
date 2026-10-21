# aade-mydata-java

A lightweight, zero-bloat, framework-agnostic Java client for the Greek
[AADE myDATA](https://www.aade.gr/mydata) REST API.

No Spring. No Lombok. No heavyweight HTTP clients. Just the JDK standard library.

> **Status: early development.** The model layer, the XML codec and the
> low-level HTTP client are implemented; endpoint methods are not. See
> [Roadmap](#roadmap).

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
the JDK's StAX API (`javax.xml.stream`), and HTTP uses `java.net.http`.

## XML

`MydataXml` converts the model records of all eight validatable AADE v2.0.2
root documents to and from XML. Writing and reading do not validate; validation
is a separate, opt-in call that uses the schemas bundled in the jar, so it works
offline.

```java
InvoicesDoc document = ...;

byte[] xml = MydataXml.toBytes(document);
MydataXml.validate(document);

InvoicesDoc parsed = MydataXml.fromBytes(InvoicesDoc.class, xml);
```

`toXml`, `toBytes` and `write` serialize; `fromXml`, `fromBytes` and `read`
deserialize; `validate` and `toValidatedBytes` check a document against the
bundled schema of its root.

- **Validation is opt-in.** `toBytes`/`toXml` and `fromXml`/`fromBytes` do not
  validate. Call `validate` or `toValidatedBytes` when you need a schema check.
- **Unknown elements are skipped; unknown enum codes fail.** Deserialization
  skips an element that the model does not know, together with its subtree, so
  a document that carries fields a newer AADE release added can still be read.
  An unknown enum code is rejected with the element path, the enum type and the
  raw code.
- **The facade is thread-safe and never closes your streams.** Each call uses
  its own writer, reader or validator, and the shared caches are immutable or
  thread-safe. The streams passed to `write`, `read` and `validate` stay open;
  the caller owns them.
- **Bundled v2.0.2 schemas.** Validation compiles the bundled AADE v2.0.2
  schemas once per root and reuses them. It resolves schemas only from resources
  in the jar, so a document cannot trigger a local-file or network read. The
  reader rejects any `DOCTYPE` declaration, and both the reader and the
  validator block external DTD and external entity access. Validation can still
  accept an internal DTD subset, within the JDK's secure-processing limits.

Output is compact UTF-8 with an XML declaration; there is no indentation
option. `CancelledInvoicesDoc` is a nested type inside `RequestedDoc`, not a
root, so it cannot be serialized or read on its own.

## HTTP

Phase 5 provides the low-level ERP-channel client. Endpoint methods arrive in
Phase 6.

```java
MydataConfig config = MydataConfig.builder()
        .environment(MydataEnvironment.TEST)
        .credentials("aade-user-id", "subscription-key")
        .build();

try (MydataClient client = MydataClient.create(config)) {
    InvoicesDoc document = ...;
    byte[] xml = MydataXml.toBytes(document);
    MydataResponse response = client.send(
            MydataRequest.post("SendInvoices", xml));

    if (!response.isSuccessful()) {
        // Phase 6 maps the status and response body to a typed error.
    }
}
```

- **Authentication** is added by the client; never put the subscription key in
  `withHeader`.
- **Every HTTP status is returned.** 3xx, 401, 429 and 5xx do not throw.
- **Redirects are not followed** by the default client.
- **No automatic retries.** `SendInvoices` is not idempotent.
- **Lifecycle.** `MydataClient` is thread-safe and `close()` is idempotent.
  An injected `HttpClient` is never closed by the library.
- **Multiple tenants.** Create one client per credential/base-URI pair; there is
  no global state.

## Roadmap

- [x] **Phase 1** - Project skeleton, `pom.xml`, build/publishing setup
- [x] **Phase 2** - Core invoice models (invoices, parties, VAT, payment methods)
- [x] **Phase 3** - ERP-core model completeness (classifications, payments, cancellations, requested documents, responses)
- [ ] **Phase 3B** - DGM (digital goods movement) and statement models
- [x] **Phase 4** - StAX serialization / deserialization and XSD validation
- [x] **Phase 5** - HTTP transport, configuration, authentication, base client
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
