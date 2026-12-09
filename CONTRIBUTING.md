# Contributing

Thank you for helping to improve aade-mydata-java.

> **Never post secrets or real data.** Do not include AADE user ids,
> subscription keys, real VAT numbers, IBANs, MARKs or customer details in
> issues, pull requests, tests or logs. Use made-up values. If a key was
> exposed, replace it in your AADE account.

To report a security vulnerability, follow [SECURITY.md](SECURITY.md) instead of
opening an issue.

## Before you start

- **Bugs:** [open an issue](https://github.com/marinosagap/aade-mydata-java/issues)
  with the library version, the Java version, what you expected and what
  happened. A small code sample or anonymised XML helps a lot.
- **Larger changes:** open an issue to discuss them before writing code.

## Build and test

You need JDK 17 or newer, Maven 3.9 or newer and Git.

```bash
git clone https://github.com/marinosagap/aade-mydata-java.git
cd aade-mydata-java
mvn clean verify
```

`verify` compiles with `--release 17`, runs the tests and builds the sources and
Javadoc jars. Run it before opening a pull request. CI runs it on JDK 17, 21 and
25.

To run one test class:

```bash
mvn test "-Dtest=GoldenDocumentTest"
```

The tests need no AADE credentials and do not call AADE. Do not use the
`release` profile; it signs artifacts and is only for publishing.

## Design rules

- **No runtime dependencies.** Only the JDK standard library; JUnit is
  test-scoped. A new runtime dependency needs a strong justification.
- **Java 17 is the baseline.** Do not use newer APIs or language features, such
  as `List.getFirst()` or pattern matching for `switch`.
- **Immutable and explicit.** Records, fluent builders, sealed result types and
  typed exceptions.
- **Packages** live under `io.github.marinosagap.aade.mydata`, with models,
  XML handling and HTTP transport kept apart.
- **Keep AADE names.** Record components use the exact AADE/XSD name and follow
  the schema's order, because XML handling depends on both.
- **Document public API** with Javadoc.

## Tests and schemas

- Add or update tests for every change in behaviour.
- The files in `src/test/resources/xml/golden/` must match the XML writer's
  output byte for byte and pass schema validation. If you change serialization,
  update them deliberately and explain why.
- The schemas under `src/main/resources/.../xsd/` are copied from the AADE
  specification. Do not edit them to make a test pass; see
  [`SOURCE.md`](src/main/resources/io/github/marinosagap/aade/mydata/xsd/v2.0.2/SOURCE.md).
- If you add or change a model type, update [`docs/coverage.md`](docs/coverage.md).
- If AADE behaves differently from its documentation, describe what you saw and
  include an anonymised sample.

## Pull requests

1. Fork the repository and create a short-lived branch from `main`, named by
   intent, for example `feat/delivery-notes` or `fix/time-decoding`.
2. Keep each pull request to one change.
3. Write commit messages in
   [Conventional Commits](https://www.conventionalcommits.org/) style:
   `<type>(<scope>): <imperative summary>`, for example
   `fix(xml): decode times with a UTC designator`.
4. Add user-visible changes under `[Unreleased]` in
   [`CHANGELOG.md`](CHANGELOG.md).
5. Make sure `mvn clean verify` passes.

Pull requests are squash-merged once CI is green. Versions and releases are
handled by the maintainer.

## License

Contributions are accepted under the project's
[Apache License 2.0](LICENSE).
