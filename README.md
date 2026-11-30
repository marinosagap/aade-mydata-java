# aade-mydata-java

**A lightweight Java client for the Greek [AADE myDATA](https://www.aade.gr/mydata) REST API.**

[![Maven Central](https://img.shields.io/maven-central/v/io.github.marinosagap.aade.mydata/aade-mydata-java)](https://central.sonatype.com/artifact/io.github.marinosagap.aade.mydata/aade-mydata-java)
[![Javadoc](https://javadoc.io/badge2/io.github.marinosagap.aade.mydata/aade-mydata-java/javadoc.svg)](https://javadoc.io/doc/io.github.marinosagap.aade.mydata/aade-mydata-java)
[![CI](https://github.com/marinosagap/aade-mydata-java/actions/workflows/ci.yml/badge.svg)](https://github.com/marinosagap/aade-mydata-java/actions/workflows/ci.yml)
![Java 17+](https://img.shields.io/badge/Java-17%2B-blue)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue)](LICENSE)

Build invoices with immutable records and fluent builders, send them to AADE, and
read the answers as typed Java objects. It uses the JDK standard library only,
so it works in plain Java, Spring, Quarkus, Micronaut or a command-line tool.

If you find this project useful, a ⭐ on GitHub helps other developers find it.

## Contents

- [Features](#features)
- [Documentation](#documentation)
- [Requirements](#requirements)
- [Installation](#installation)
- [Setup](#setup)
- [Send an invoice](#send-an-invoice)
- [Query documents](#query-documents)
- [Cancel an invoice](#cancel-an-invoice)
- [Classifications and payment methods](#classifications-and-payment-methods)
- [Available methods](#available-methods)
- [Error handling](#error-handling)
- [Client behaviour](#client-behaviour)
- [Working with XML](#working-with-xml)
- [Building from source](#building-from-source)
- [Roadmap](#roadmap)
- [Contributing](#contributing)
- [License](#license)

## Features

- **No runtime dependencies.** HTTP uses `java.net.http` and XML uses StAX.
- **Typed endpoint methods** for the myDATA ERP channel: submissions,
  cancellation, document queries and reports.
- **Immutable models.** Java records with a builder for every submission record.
- **Explicit results.** A sealed `MydataResult` with typed failures; transport
  problems are typed exceptions.
- **Offline XSD validation** with the AADE v2.0.2 schemas bundled in the jar.
- **No global state.** Use one client per company or credential set.

## Documentation

- [API reference (Javadoc)](https://javadoc.io/doc/io.github.marinosagap.aade.mydata/aade-mydata-java)
- [Schema coverage](docs/coverage.md): which AADE types have a Java type
- [Changelog](CHANGELOG.md)
- [AADE myDATA](https://www.aade.gr/mydata)
- [AADE ERP REST API documentation v2.0.2 (PDF)](https://www.aade.gr/sites/default/files/2026-09/myDATA%20API%20Documentation%20v2.0.2_official_erp_1.pdf)

AADE's documentation is the authority on business rules: which fields each
invoice type requires, allows or forbids.

## Requirements

| Library | Java | myDATA schema |
|---------|------|---------------|
| 0.2.x   | 17+ (tested on 17, 21 and 25) | v2.0.2 |

You also need an **AADE user id** and a **subscription key** for the myDATA REST
API:

- Test environment: [register for the development API](https://mydata-dev-register.azurewebsites.net/)
- Production: see [AADE myDATA](https://www.aade.gr/mydata)

The library is pre-1.0, so the API may still change between minor versions.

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

## Setup

Create a configuration with the environment and your credentials, then a client.
Read the credentials from your own secret store or environment variables; never
commit them.

```java
MydataConfig config = MydataConfig.builder()
        .environment(MydataEnvironment.TEST) // or MydataEnvironment.PRODUCTION
        .credentials(System.getenv("AADE_USER_ID"),
                System.getenv("AADE_SUBSCRIPTION_KEY"))
        .connectTimeout(Duration.ofSeconds(10))  // optional, default 10 s
        .requestTimeout(Duration.ofSeconds(60))  // optional, default 60 s
        .build();

try (MydataClient client = MydataClient.create(config)) {
    // call endpoint methods here
}
```

The client is thread-safe, so a long-running application can create it once and
close it on shutdown. To configure a proxy or TLS yourself, pass your own
`java.net.http.HttpClient` to `MydataClient.create(config, httpClient)`.

## Send an invoice

The examples use made-up VAT numbers and values. Replace them with your own, and
check AADE's rules for your invoice type.

### 1. Build the document

Build from the leaves up:

```java
Issuer issuer = Issuer.builder()
        .vatNumber("123456789")          // your VAT number
        .country(CountryCode.GR)
        .branch(0)
        .build();

Counterpart counterpart = Counterpart.builder()
        .vatNumber("987654321")
        .country(CountryCode.GR)
        .branch(0)
        .address(Address.builder()
                .street("Ermou").number("10")
                .postalCode("10563").city("Athens")
                .build())
        .build();

InvoiceHeader header = InvoiceHeader.builder()
        .series("A")
        .aa("1")
        .issueDate(LocalDate.of(2026, 11, 30))
        .invoiceType(InvoiceType.SALE_INVOICE)
        .currency(CurrencyCode.EUR)
        .build();

IncomeClassification classification = IncomeClassification.builder()
        .classificationType(IncomeClassificationType.E3_561_001)
        .classificationCategory(IncomeClassificationCategory.CATEGORY_1_1)
        .amount(new BigDecimal("100.00"))
        .build();

InvoiceDetails line = InvoiceDetails.builder()
        .lineNumber(1)
        .netValue(new BigDecimal("100.00"))
        .vatCategory(VatCategory.STANDARD_24)
        .vatAmount(new BigDecimal("24.00"))
        .addIncomeClassification(classification)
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
        .addIncomeClassification(classification)
        .build();

InvoicesDoc document = InvoicesDoc.builder()
        .addInvoice(AadeBookInvoice.builder()
                .issuer(issuer)
                .counterpart(counterpart)
                .invoiceHeader(header)
                .paymentMethods(PaymentMethods.builder()
                        .addPaymentMethodDetail(PaymentMethodDetail.builder()
                                .type(PaymentMethodType.CASH)
                                .amount(new BigDecimal("124.00"))
                                .build())
                        .build())
                .addInvoiceDetail(line)
                .invoiceSummary(summary)
                .build())
        .build();
```

Builders only assemble records. They do not check required fields or AADE
business rules.

### 2. Validate it (optional)

```java
MydataXml.validate(document); // throws XmlValidationException
```

This checks the XML schema offline. A document can pass the schema and still be
rejected by AADE's business rules.

### 3. Send it and read the answer

A `Success` means AADE answered, **not** that every invoice was accepted. Check
the status of each item:

```java
MydataResult<ResponseDoc> result = client.sendInvoices(document);

if (result instanceof MydataResult.Success<ResponseDoc> success) {
    for (AadeResponse item : success.value().response()) {
        if (item.statusCode() == ResponseStatusCode.SUCCESS) {
            // item.index() tells which submitted invoice this is, starting at 1
            System.out.println("MARK: " + item.invoiceMark());
            System.out.println("UID:  " + item.invoiceUid());
            System.out.println("QR:   " + item.qrUrl());
        } else if (item.errors() != null) {
            for (ResponseError error : item.errors().error()) {
                System.out.println(error.code() + ": " + error.message());
            }
        }
    }
} else if (result instanceof MydataResult.Failure<ResponseDoc> failure) {
    System.out.println(failure.failure().message());
}
```

`SendInvoices` is not idempotent and the library never retries it. After a
timeout, query your transmitted documents before sending the same invoice again.

## Query documents

`requestDocs` returns documents that others issued to you, and
`requestTransmittedDocs` returns the ones you transmitted. Both start after a
given MARK and page their results with a continuation token:

```java
ContinuationToken token = null;
do {
    RequestDocsCriteria criteria = RequestDocsCriteria.builder()
            .mark(0)
            .dateFrom(LocalDate.of(2026, 11, 1))
            .dateTo(LocalDate.of(2026, 11, 30))
            .continuationToken(token)
            .build();

    MydataResult<RequestedDoc> result = client.requestTransmittedDocs(criteria);
    if (result instanceof MydataResult.Failure<RequestedDoc> failure) {
        throw new IllegalStateException(failure.failure().message());
    }
    RequestedDoc page = ((MydataResult.Success<RequestedDoc>) result).value();

    if (page.invoicesDoc() != null && page.invoicesDoc().invoice() != null) {
        for (AadeBookInvoice invoice : page.invoicesDoc().invoice()) {
            System.out.println(invoice.mark() + " "
                    + invoice.invoiceHeader().issueDate());
        }
    }
    token = page.continuationToken();
} while (token != null);
```

Optional filters are `entityVatNumber`, `receiverVatNumber`, `invoiceType` and
`maxMark`. Parts of a response that AADE leaves out are `null`, so check before
reading them.

### Reports

```java
PeriodInfoCriteria period = PeriodInfoCriteria.builder()
        .dateFrom(LocalDate.of(2026, 11, 1))
        .dateTo(LocalDate.of(2026, 11, 30))
        .groupedPerDay(false)
        .build();
MydataResult<RequestedVatInfo> vat = client.requestVatInfo(period);
MydataResult<RequestedE3Info> e3 = client.requestE3Info(period);

BookInfoCriteria books = BookInfoCriteria.builder()
        .dateFrom(LocalDate.of(2026, 11, 1))
        .dateTo(LocalDate.of(2026, 11, 30))
        .build();
MydataResult<RequestedBookInfo> income = client.requestMyIncome(books);
MydataResult<RequestedBookInfo> expenses = client.requestMyExpenses(books);
```

## Cancel an invoice

```java
MydataResult<ResponseDoc> result = client.cancelInvoice(400000000000001L);
```

Use `cancelInvoice(mark, entityVatNumber)` to act for another entity. As with
sending, check each item's `statusCode`; a successful item carries a
`cancellationMark`.

## Classifications and payment methods

Classify an invoice that already has a MARK. Income:

```java
IncomeClassificationsDoc incomeDocument = IncomeClassificationsDoc.builder()
        .addIncomeInvoiceClassification(InvoiceIncomeClassification.builder()
                .invoiceMark(400000000000001L)
                .addInvoicesIncomeClassificationDetail(
                        InvoiceIncomeClassificationDetail.builder()
                                .lineNumber(1)
                                .addIncomeClassificationDetailData(classification)
                                .build())
                .build())
        .build();

client.sendIncomeClassification(incomeDocument);
```

Expenses:

```java
ExpenseClassification expense = ExpenseClassification.builder()
        .classificationType(ExpenseClassificationType.E3_101)
        .classificationCategory(ExpenseClassificationCategory.CATEGORY_2_1)
        .amount(new BigDecimal("50.00"))
        .vatAmount(new BigDecimal("12.00"))
        .vatCategory(VatCategory.STANDARD_24)
        .build();

ExpensesClassificationsDoc expenseDocument = ExpensesClassificationsDoc.builder()
        .addExpensesInvoiceClassification(InvoiceExpensesClassification.builder()
                .invoiceMark(400000000000001L)
                .addInvoicesExpensesClassificationDetail(
                        InvoiceExpensesClassificationDetail.builder()
                                .lineNumber(1)
                                .addExpensesClassificationDetailData(expense)
                                .build())
                .build())
        .build();

client.sendExpensesClassification(expenseDocument);
```

Both classification methods have an overload with a `postPerInvoice` flag.

Payment methods:

```java
PaymentMethodsDoc paymentDocument = PaymentMethodsDoc.builder()
        .addPaymentMethod(InvoicePaymentMethod.builder()
                .invoiceMark(400000000000001L)
                .addPaymentMethodDetail(PaymentMethodDetail.builder()
                        .type(PaymentMethodType.CASH)
                        .amount(new BigDecimal("124.00"))
                        .build())
                .build())
        .build();

client.sendPaymentsMethod(paymentDocument);
```

Each of these calls returns a `MydataResult<ResponseDoc>`, handled like the
result of `sendInvoices`.

## Available methods

| AADE endpoint | `MydataClient` method | Result value |
|---------------|-----------------------|--------------|
| `SendInvoices` | `sendInvoices` | `ResponseDoc` |
| `CancelInvoice` | `cancelInvoice` | `ResponseDoc` |
| `SendIncomeClassification` | `sendIncomeClassification` | `ResponseDoc` |
| `SendExpensesClassification` | `sendExpensesClassification` | `ResponseDoc` |
| `SendPaymentsMethod` | `sendPaymentsMethod` | `ResponseDoc` |
| `RequestDocs` | `requestDocs` | `RequestedDoc` |
| `RequestTransmittedDocs` | `requestTransmittedDocs` | `RequestedDoc` |
| `RequestVatInfo` | `requestVatInfo` | `RequestedVatInfo` |
| `RequestE3Info` | `requestE3Info` | `RequestedE3Info` |
| `RequestMyIncome` | `requestMyIncome` | `RequestedBookInfo` |
| `RequestMyExpenses` | `requestMyExpenses` | `RequestedBookInfo` |

**Not supported yet:** digital goods movement (delivery note lifecycle) methods
and models, and the e-invoicing provider channel.

For a request without a typed method, `client.send(MydataRequest)` sends it with
the same authentication and returns the raw `MydataResponse`.

## Error handling

AADE and HTTP errors come back as values. Problems that prevent an exchange are
thrown.

| What happened | How you see it |
|---------------|----------------|
| AADE rejected an invoice (usually HTTP 200) | `Success`, with a non-success `statusCode` and `errors` on that item |
| Non-2xx status with an AADE error document | `Failure` with `MydataApiFailure` |
| Other non-2xx status (for example 401 or 429) | `Failure` with `MydataHttpFailure` |
| Unreadable or unexpected 2xx body | `Failure` with `MydataProtocolFailure` |
| Query answered 2xx with an error document | `Failure` with `MydataApiFailure` |
| Connection failure | throws `MydataConnectionException` |
| Timeout | throws `MydataTimeoutException` |
| Thread interrupted | throws `MydataInterruptedException` |
| Document cannot be serialized | throws a `MydataXmlException` subtype |

`MydataFailure` is sealed. Every failure offers `message()` and keeps the
original response, available through `response()`. The three transport
exceptions extend `MydataTransportException`.

## Client behaviour

- **Authentication** headers are added by the client; never put the subscription
  key in `withHeader`. `MydataCredentials.toString()` hides the key.
- **No automatic retries.**
- **Redirects are not followed** by the default client.
- **`send` returns every HTTP status** normally, including 3xx, 401, 429 and 5xx.
- **Lifecycle.** `close()` is idempotent. An injected `HttpClient` is never
  closed by the library.
- **Multiple companies.** Create one client per credential and base URI pair.
- **Mock servers and gateways.** `baseUri(...)` on the configuration builder
  overrides the environment address.

## Working with XML

`MydataXml` converts the nine supported root documents to and from XML. It can be
used without the HTTP client.

```java
byte[] xml = MydataXml.toBytes(document);
InvoicesDoc parsed = MydataXml.fromBytes(InvoicesDoc.class, xml);
```

`toXml`, `toBytes` and `write` serialize; `fromXml`, `fromBytes` and `read`
deserialize; `validate` and `toValidatedBytes` check a document against the
bundled schema of its root.

`fromBytes` is strict about the root namespace and is the right choice for a
document you are about to submit. Use `fromResponse` for a live AADE response: it
also removes a WCF/SOAP wrapper and matches the response root by local name.

- **Validation is opt-in.** Serializing and deserializing do not validate.
- **Unknown elements are skipped; unknown enum codes fail.** A document with
  fields from a newer AADE release can still be read. An unknown enum code is
  rejected with the element path, the enum type and the raw code.
- **Thread-safe, and your streams stay open.** The caller owns the streams passed
  to `write`, `read` and `validate`.
- **Offline and hardened.** Schemas are resolved only from the jar. The reader
  rejects any `DOCTYPE`, and external DTD and entity access is blocked.
  Validation can still accept an internal DTD subset, within the JDK's
  secure-processing limits.

Output is compact UTF-8 with an XML declaration; there is no indentation option.
`CancelledInvoicesDoc` is nested inside `RequestedDoc` and cannot be serialized
or read on its own.

## Building from source

You need JDK 17 or newer and Maven 3.9 or newer.

```bash
git clone https://github.com/marinosagap/aade-mydata-java.git
cd aade-mydata-java
mvn clean verify
```

This compiles with `--release 17` and runs the tests. The only dependency,
JUnit, is test-scoped. The `release` profile additionally signs the artifacts
with GPG and is needed only for publishing.

## Roadmap

- [x] Core invoice models, classifications, payments and responses
- [x] XML serialization, deserialization and XSD validation
- [x] HTTP client, typed ERP endpoint methods and result types
- [x] Builders and first release on Maven Central
- [ ] Digital goods movement and statement models

Per-type progress is tracked in [`docs/coverage.md`](docs/coverage.md).

## Contributing

Contributions are welcome. Please
[open an issue](https://github.com/marinosagap/aade-mydata-java/issues) to
discuss substantial changes before submitting a pull request. New runtime
dependencies need a strong justification.

## License

Licensed under the [Apache License, Version 2.0](LICENSE).

## Disclaimer

This is an independent, community project. It is not affiliated with, endorsed
by, or supported by the Independent Authority for Public Revenue (AADE) of Greece.
