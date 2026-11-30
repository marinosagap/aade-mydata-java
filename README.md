# aade-mydata-java

[![Javadoc](https://javadoc.io/badge2/io.github.marinosagap.aade.mydata/aade-mydata-java/javadoc.svg)](https://javadoc.io/doc/io.github.marinosagap.aade.mydata/aade-mydata-java)

A lightweight, zero-bloat, framework-agnostic Java client for the Greek
[AADE myDATA](https://www.aade.gr/mydata) REST API.

No Spring. No Lombok. No heavyweight HTTP clients. Just the JDK standard library.

> **Status: early development.** The model layer, the XML codec, the low-level
> HTTP client, typed ERP endpoint methods and builders for every submission
> record are implemented. See [Roadmap](#roadmap).
>
> **Version:** `0.2.0` — first public release.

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
| Java        | 17+ (tested on 17, 21 and 25) |
| Maven       | 3.9+ (to build from source)   |

## Installation

Maven:

```xml
<dependency>
  <groupId>io.github.marinosagap.aade.mydata</groupId>
  <artifactId>aade-mydata-java</artifactId>
  <version>0.2.0</version>
</dependency>
```

Gradle:

```kotlin
implementation("io.github.marinosagap.aade.mydata:aade-mydata-java:0.2.0")
```

On the module path, also require the two JDK modules the library uses. The jar
is an automatic module, so it cannot pull them in for you:

```java
requires io.github.marinosagap.aade.mydata;
requires java.net.http;
requires java.xml;
```

API reference:
[javadoc.io](https://javadoc.io/doc/io.github.marinosagap.aade.mydata/aade-mydata-java).

## Building

```bash
mvn clean verify
```

Build with the release profile to run GPG signing (needed for publishing):

```bash
mvn clean verify -Prelease
```

> Make sure `JAVA_HOME` points at a JDK 17 or newer. The build enforces this
> and will fail fast otherwise. The artifact is compiled with `--release 17`,
> so it runs on any JDK from 17 up regardless of which JDK built it.

## Quickstart

Every submission record has a builder. Build the invoice from the leaves up:

```java
Address issuerAddress = Address.builder()
        .street("Ermou").number("10").postalCode("10563").city("Athens")
        .build();
Issuer issuer = Issuer.builder()
        .vatNumber("123456789").country(CountryCode.GR).branch(0)
        .name("Seller SA").address(issuerAddress).build();
Counterpart counterpart = Counterpart.builder()
        .vatNumber("987654321").country(CountryCode.GR).branch(0)
        .name("Customer SA").address(issuerAddress).build();

InvoiceHeader header = InvoiceHeader.builder()
        .series("A").aa("1").issueDate(LocalDate.of(2026, 10, 22))
        .invoiceType(InvoiceType.SALE_INVOICE)
        .build();
InvoiceDetails line = InvoiceDetails.builder()
        .lineNumber(1).itemDescr("Software service")
        .quantity(BigDecimal.ONE).netValue(new BigDecimal("100.00"))
        .vatCategory(VatCategory.STANDARD_24).vatAmount(new BigDecimal("24.00"))
        .build();
InvoiceSummary summary = InvoiceSummary.builder()
        .totalNetValue(new BigDecimal("100.00"))
        .totalVatAmount(new BigDecimal("24.00"))
        .totalWithheldAmount(BigDecimal.ZERO)
        .totalFeesAmount(BigDecimal.ZERO)
        .totalStampDutyAmount(BigDecimal.ZERO)
        .totalOtherTaxesAmount(BigDecimal.ZERO)
        .totalDeductionsAmount(BigDecimal.ZERO)
        .totalGrossValue(new BigDecimal("124.00"))
        .build();

InvoicesDoc document = InvoicesDoc.builder()
        .addInvoice(AadeBookInvoice.builder()
                .issuer(issuer)
                .counterpart(counterpart)
                .invoiceHeader(header)
                .addInvoiceDetail(line)
                .invoiceSummary(summary)
                .build())
        .build();

MydataXml.validate(document);

MydataConfig config = MydataConfig.builder()
        .environment(MydataEnvironment.TEST)
        .credentials("aade-user-id", "subscription-key")
        .build();

try (MydataClient client = MydataClient.create(config)) {
    MydataResult<ResponseDoc> result = client.sendInvoices(document);
    // Inspect result as shown under HTTP.
}
```

The same builder pattern covers the other submission roots. Builders are mutable
and reusable, and `build()` returns an immutable record:

```java
IncomeClassification row = IncomeClassification.builder()
        .classificationType(IncomeClassificationType.E3_561_001)
        .classificationCategory(IncomeClassificationCategory.CATEGORY_1_1)
        .amount(new BigDecimal("100.00"))
        .build();
InvoiceIncomeClassificationDetail detail =
        InvoiceIncomeClassificationDetail.builder()
                .lineNumber(1)
                .addIncomeClassificationDetailData(row)
                .build();
IncomeClassificationsDoc incomeDoc = IncomeClassificationsDoc.builder()
        .addIncomeInvoiceClassification(InvoiceIncomeClassification.builder()
                .invoiceMark(4000000000001L)
                .addInvoicesIncomeClassificationDetail(detail)
                .build())
        .build();

ExpenseClassification expense = ExpenseClassification.builder()
        .classificationType(ExpenseClassificationType.E3_101)
        .classificationCategory(ExpenseClassificationCategory.CATEGORY_2_1)
        .amount(new BigDecimal("50.00"))
        .vatAmount(new BigDecimal("12.00"))
        .vatCategory(VatCategory.STANDARD_24)
        .build();
ExpensesClassificationsDoc expenseDoc = ExpensesClassificationsDoc.builder()
        .addExpensesInvoiceClassification(InvoiceExpensesClassification.builder()
                .invoiceMark(4000000000001L)
                .addInvoicesExpensesClassificationDetail(
                        InvoiceExpensesClassificationDetail.builder()
                                .lineNumber(1)
                                .addExpensesClassificationDetailData(expense)
                                .build())
                .build())
        .build();

PaymentMethodsDoc paymentDoc = PaymentMethodsDoc.builder()
        .addPaymentMethod(InvoicePaymentMethod.builder()
                .invoiceMark(4000000000001L)
                .addPaymentMethodDetail(PaymentMethodDetail.builder()
                        .type(PaymentMethodType.CASH)
                        .amount(new BigDecimal("124.00"))
                        .build())
                .build())
        .build();
```

Builders only assemble the record. They do not enforce AADE business rules or
schema-required fields; call `MydataXml.validate` when you need the XSD check.
Lists that are never set stay `null`; `addX(...)` rejects `null` elements, and
the whole-list setter rejects `null` and copies its input.

## Dependencies

| Dependency | Scope | Purpose |
|------------|-------|---------|
| `org.junit.jupiter:junit-jupiter` | test | Unit testing |

There are no runtime dependencies. XML (de)serialization is implemented with
the JDK's StAX API (`javax.xml.stream`), and HTTP uses `java.net.http`.

## XML

`MydataXml` converts the model records of all nine supported root documents to
and from XML. Writing and reading do not validate; validation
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

`fromBytes` is strict about the root namespace and is the right choice for a
document you are about to submit. Use `fromResponse` for a live AADE response:
it also removes a WCF/SOAP wrapper and matches the response root by local name.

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

`MydataClient` provides typed ERP endpoint methods. Each method serializes a
model, sends it through the authenticated transport and returns a
`MydataResult`.

```java
MydataConfig config = MydataConfig.builder()
        .environment(MydataEnvironment.TEST)
        .credentials("aade-user-id", "subscription-key")
        .build();

try (MydataClient client = MydataClient.create(config)) {
    InvoicesDoc document = ...;
    MydataResult<ResponseDoc> result = client.sendInvoices(document);

    if (result instanceof MydataResult.Success<ResponseDoc> success) {
        for (AadeResponse response : success.value().response()) {
            // inspect statusCode and errors
        }
    } else if (result instanceof MydataResult.Failure<ResponseDoc> failure) {
        MydataFailure cause = failure.failure();
        // MydataHttpFailure, MydataApiFailure or MydataProtocolFailure
    }
}
```

Submission methods are `sendInvoices`, `sendIncomeClassification`,
`sendExpensesClassification`, `sendPaymentsMethod` and `cancelInvoice`. The
classification methods have a `postPerInvoice` overload; `cancelInvoice` takes
a mark and an optional entity VAT number. Query methods are `requestDocs`,
`requestTransmittedDocs`, `requestVatInfo`, `requestE3Info`, `requestMyIncome`
and `requestMyExpenses`:

```java
RequestDocsCriteria docsCriteria = RequestDocsCriteria.builder()
        .mark(0)
        .dateFrom(LocalDate.of(2026, 10, 1))
        .dateTo(LocalDate.of(2026, 10, 2))
        .build();
MydataResult<RequestedDoc> received = client.requestDocs(docsCriteria);

PeriodInfoCriteria periodCriteria = PeriodInfoCriteria.builder()
        .dateFrom(LocalDate.of(2026, 10, 1))
        .dateTo(LocalDate.of(2026, 10, 2))
        .groupedPerDay(false)
        .build();
MydataResult<RequestedVatInfo> vat = client.requestVatInfo(periodCriteria);

BookInfoCriteria bookCriteria = BookInfoCriteria.builder()
        .dateFrom(LocalDate.of(2026, 10, 1))
        .dateTo(LocalDate.of(2026, 10, 31))
        .build();
MydataResult<RequestedBookInfo> income = client.requestMyIncome(bookCriteria);
MydataResult<RequestedBookInfo> expenses = client.requestMyExpenses(bookCriteria);
```

- **A 2xx `ResponseDoc` from a submission method is always `Success`.** This
  includes a document whose individual items contain validation errors. AADE
  business errors normally arrive as HTTP 200 with per-item `statusCode` and
  `errors`; inspect each `AadeResponse` instead of treating the call as failed.
- **Query methods expect a requested-document type.** A 2xx `ResponseDoc` with
  errors is `MydataApiFailure`; one without errors is
  `MydataProtocolFailure`. The result never silently accepts the wrong body.
- **Failures are typed.** A non-2xx AADE `ResponseDoc` becomes
  `MydataApiFailure`; another non-2xx response becomes `MydataHttpFailure`; a
  malformed successful body, or a query response that parses to an error-free
  `ResponseDoc` instead of the expected requested-document type, becomes
  `MydataProtocolFailure`. Every failure keeps the original `MydataResponse`.
- **Transport and serialization failures still throw.** Connection, timeout and
  interruption errors and XML serialization errors are not hidden in a result.
- **Authentication** is added by the client; never put the subscription key in
  `withHeader`.
- **Every HTTP status is returned by `send`.** 3xx, 401, 429 and 5xx do not
  throw from the low-level method.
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
- [x] **Phase 6** - Endpoint methods, sealed result types, exception mapping
- [x] **Phase 7** - Builders / ergonomics, documentation, first release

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
