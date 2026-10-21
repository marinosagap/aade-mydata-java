# Phase 4 — StAX XML Codec and XSD Validation: Design Spec

**Date:** 2026-10-19
**Status:** Approved 2026-10-19
**Scope:** XML serialization, deserialization and XSD validation for the model layer. No HTTP, no client, no builders.

---

## 1. Summary

Phase 4 adds a hand-written StAX codec that converts the immutable record model to
and from AADE myDATA v2.0.2 XML. It serializes all eight validatable root documents,
reads them back into records, and exposes opt-in XSD validation using bundled
schemas.

The codec is reflective: a record component's declaration order is the XML element
order and its name is the XML element name. No model annotations and no runtime
dependencies are added.

---

## 2. Goals

- Serialize and deserialize all eight validatable root documents.
- Preserve exact element names, order, namespaces, enum wire codes and value formats.
- Validate documents against the vendored AADE v2.0.2 XSDs at runtime on request.
- Fail deserialization loudly on unknown enum codes, with the element path.
- Skip unknown elements so current models can read documents containing deferred
  AADE fields.
- Keep the library zero-runtime-dependency.
- Test generated XML against the real schemas and against golden files.

## 3. Non-goals (deferred)

- HTTP transport, configuration and authentication (Phase 5).
- Endpoint methods, result types and exception mapping (Phase 6).
- Builders and release work (Phase 7).
- DGM and statement models (Phase 3B).
- Pretty-printed output.
- Unknown-element retention or raw-XML fallback.
- Automatic validation on every read or write.
- Schema-version negotiation or older schema versions.
- `CancelledInvoicesDoc` as a standalone root; AADE cancellation is a query-parameter
  endpoint and no v2.0.2 root schema exists.

---

## 4. Constraints

| Constraint | Value |
|---|---|
| Java | 25 (LTS) |
| Runtime dependencies | none (JDK only) |
| Test dependency | JUnit Jupiter 6.1.3 |
| XML API | `javax.xml.stream`; `javax.xml.validation` for schema checks |
| Schema version | AADE myDATA v2.0.2 |
| Encoding | UTF-8 |
| Package root | `io.github.marinosagap.aade.mydata` |
| Codec package | `io.github.marinosagap.aade.mydata.xml` |
| Money | `BigDecimal`, written with `toPlainString()` |
| Date / time | `LocalDate`, `LocalTime`, `LocalDateTime` |

---

## 5. Supported root documents

| Java root | XML element | Namespace | Schema |
|---|---|---|---|
| `InvoicesDoc` | `InvoicesDoc` | `http://www.aade.gr/myDATA/invoice/v1.0` | `InvoicesDoc-v2.0.2.xsd` |
| `PaymentMethodsDoc` | `PaymentMethodsDoc` | `https://www.aade.gr/myDATA/paymentMethod/v1.0` | `paymentMethods-v2.0.2.xsd` |
| `RequestedDoc` | `RequestedDoc` | `http://www.aade.gr/myDATA/invoice/v1.0` | `requestedInvoicesDoc-v2.0.2.xsd` |
| `RequestedVatInfo` | `RequestedVatInfo` | `http://www.aade.gr/myDATA/invoice/v1.0` | `RequestVatInfoResponse-v2.0.2.xsd` |
| `RequestedE3Info` | `RequestedE3Info` | `http://www.aade.gr/myDATA/invoice/v1.0` | `RequestE3InfoResponse-v2.0.2.xsd` |
| `ResponseDoc` | `ResponseDoc` | *(none)* | `response-v2.0.2.xsd` |
| `IncomeClassificationsDoc` | `IncomeClassificationsDoc` | `https://www.aade.gr/myDATA/incomeClassificaton/v1.0` | `incomeClassification-v2.0.2.xsd` |
| `ExpensesClassificationsDoc` | `ExpensesClassificationsDoc` | `https://www.aade.gr/myDATA/expensesClassificaton/v1.0` | `expensesClassification-v2.0.2.xsd` |

`CancelledInvoicesDoc` remains a nested wrapper inside `RequestedDoc`. Passing it to
a root serializer or requesting it as a root deserialization type is an
`IllegalArgumentException`.

---

## 6. Public API

Package: `io.github.marinosagap.aade.mydata.xml`

```java
public final class MydataXml {
    public static String toXml(Object document);
    public static byte[] toBytes(Object document);
    public static void write(Object document, OutputStream out);

    public static <T> T fromXml(Class<T> type, String xml);
    public static <T> T fromBytes(Class<T> type, byte[] xml);
    public static <T> T read(Class<T> type, InputStream in);

    public static void validate(Class<?> documentType, byte[] xml);
    public static void validate(Class<?> documentType, InputStream xml);
    public static void validate(Object document);
    public static byte[] toValidatedBytes(Object document);
}
```

Rules:

- `toXml` / `toBytes` infer the document type from the object's runtime class.
- `write` writes UTF-8, flushes the XML writer, and does **not** close the stream.
- `fromXml` / `fromBytes` / `read` require the target root class and verify the root
  element and namespace.
- `validate(Object)` serializes first, then validates against that root's schema.
- `toValidatedBytes` serializes, validates, and returns the UTF-8 bytes.
- Null arguments throw `NullPointerException`; unsupported root types throw
  `IllegalArgumentException`.
- The facade is thread-safe. Each call creates its own writer, reader or validator;
  schema and reflection caches are immutable after publication.
- Output is compact; there is no indentation option in Phase 4.

### 6.1 Exceptions

```text
MydataXmlException extends RuntimeException
├── XmlSerializationException
├── XmlDeserializationException
└── XmlValidationException
```

- Serialization failures wrap reflection or StAX failures with the document class
  and component path.
- Deserialization failures include the element path, target Java type and raw
  value or enum code.
- Validation failures wrap `SAXParseException` and expose line and column in the
  message and cause.
- Exceptions are runtime exceptions; callers may let them propagate or catch the
  typed subtype.

---

## 7. Serialization rules

### 7.1 Record walking

- Components are read with `Class.getRecordComponents()` and written in declaration
  order. That order is already the XSD order.
- Component name is the element name, including unconventional names such as
  `TaricNo`, `VATNumber`, `V_Class_Value` and `VatUnclassified381`.
- `null` component values are omitted entirely.
- An empty list emits no elements.
- An empty `String` emits an empty element.
- Nested records emit one wrapper element followed by their components.

### 7.2 Value formats

| Java type | XML text |
|---|---|
| `String` | value unchanged; StAX escapes XML metacharacters |
| `BigDecimal` | `toPlainString()` (never scientific notation; scale preserved) |
| `Integer`, `Long` | decimal `toString()` |
| `Boolean` | `true` / `false` |
| `LocalDate` | `yyyy-MM-dd` |
| `LocalTime` | `DateTimeFormatter.ISO_LOCAL_TIME`, always with seconds |
| `LocalDateTime` | `DateTimeFormatter.ISO_LOCAL_DATE_TIME`, always with seconds |
| enum | `code()` value, numeric or string depending on the enum |
| `List<T>` | one element per item, named after the component, in list order |

Fractional seconds are retained when present.

### 7.3 Namespaces

Each model record has a **content namespace**: the namespace of the schema type that
declares its components.

| Record family | Content namespace |
|---|---|
| Core invoice, cancellation and request records | invoice |
| `InvoicePaymentMethod` | payment |
| Income-classification records and `IncomeClassificationsDoc` | income |
| Expense-classification records and `ExpensesClassificationsDoc` | expense |
| `PaymentMethodDetail` | invoice |
| Response records and `ResponseDoc` | none |

Writing rules:

- The root namespace is written as the default namespace.
- A component wrapper element inherits the parent record's content namespace.
- The nested record's body is written in that record's content namespace.
- When a body namespace differs from the root default, its elements use a declared
  prefix: `icls`, `ecls`, `pm` or `inv`.
- Prefixes are declared on the root only when that document can use them.
- `InvoicesDoc` declares `icls` and `ecls`.
- `PaymentMethodsDoc` declares `inv`.
- `RequestedDoc` declares `icls`, `ecls` and `pm`.
- `ResponseDoc` declares no namespace and no prefix.
- No `xsi:schemaLocation` is emitted.

`RequestedDoc` contains three inline wrapper lists whose immediate child elements
are in the invoice namespace even though their record bodies are not:

| Wrapper | Immediate child | Body namespace after the child |
|---|---|---|
| `incomeClassificationsDoc` | `incomeInvoiceClassification` | income |
| `expensesClassificationsDoc` | `expensesInvoiceClassification` | expense |
| `paymentMethodsDoc` | `paymentMethods` | payment |

These three edges use an explicit namespace override. Without it, XSD validation
would reject the embedded documents.

Example shape:

```xml
<InvoicesDoc xmlns="http://www.aade.gr/myDATA/invoice/v1.0"
             xmlns:icls="https://www.aade.gr/myDATA/incomeClassificaton/v1.0">
  <invoice>
    ...
    <invoiceDetails>
      ...
      <incomeClassification>
        <icls:classificationType>E3_561_001</icls:classificationType>
        <icls:classificationCategory>category1</icls:classificationCategory>
        <icls:amount>100.00</icls:amount>
      </incomeClassification>
    </invoiceDetails>
  </invoice>
</InvoicesDoc>
```

---

## 8. Deserialization rules

- The reader is namespace-aware but matches nested elements by local name. The root
  element name and root namespace must match the requested document type.
- Components are matched by name. Values are converted to the component's declared
  type using `RecordComponent.getGenericType()` for lists.
- Missing elements leave the component `null`.
- An absent list component is `null`. An empty list cannot be represented on the
  wire and therefore does not round-trip distinctly from `null`.
- Repeated elements populate a list in document order.
- A duplicate element for a non-list component is a deserialization error.
- Unknown elements are skipped together with their complete subtree.
- Unknown enum codes throw `XmlDeserializationException` with the element path, enum
  type and raw code. No `null` fallback and no `UNKNOWN` constants.
- Empty text is `""` for `String` and `null` for every other scalar type.
- Non-string scalar text is trimmed before parsing. `String` text is preserved as
  written.
- StAX is configured with DTD support and external entities disabled.

`Party` is a sealed interface with two permitted records. When a component's declared
type is `Party`, the component name selects the implementation: `issuer` →
`Issuer`, `counterpart` → `Counterpart`, `entityData` → `Issuer`. The XSD uses the
same `PartyType` for all three and carries no discriminator, so a `Counterpart`
placed in `CorrelatedEntity.entityData` cannot round-trip as a `Counterpart`; it
reads back as an `Issuer`.

---

## 9. XSD validation

- The v2.0.2 XSDs move from test resources to
  `src/main/resources/io/github/marinosagap/aade/mydata/xsd/v2.0.2/`.
- `SOURCE.md` moves with them and states that they are now a runtime artifact.
- The runtime jar contains the ten XSD files: the eight root schemas plus the
  shared `SimpleTypes-v2.0.2.xsd` and `TransportTypes-v2.0.2.xsd`. `InvoicesDoc`
  includes `TransportTypes`, so schema compilation needs it even though its Java
  types are deferred to Phase 3B.
- One `Schema` is cached per root. `Schema` is thread-safe; `Validator` is not, so
  every validation creates a new validator.
- `SchemaFactory` uses `FEATURE_SECURE_PROCESSING`.
- A custom `LSResourceResolver` serves only the bundled schema file names. It does
  not read the filesystem or network.
- DTD and external-entity access are disabled for both parsing and validation.
- `XmlValidationException` includes the schema file, line and column when available.
- Validation is opt-in. `fromXml` and `toXml` do not validate automatically, so
  responses containing future AADE elements remain readable.

---

## 10. Testing

### 10.1 Golden documents

One checked-in golden XML file per root under
`src/test/resources/xml/golden/`. For each root:

1. Build a fully populated record graph.
2. Serialize it and compare byte-for-byte with the golden file.
3. Validate the serialized document against its XSD.
4. Deserialize it and assert record equality.

The `ResponseDoc` golden uses the XSD success branch; the error branch is a
separate validation/round-trip test. A record graph that sets both branches is
schema-invalid and must fail validation.

Classification fixtures use one side of the XSD choice (`transactionMode` or the
detail list), never both.

The `InvoicesDoc` fixture must include:

- Issuer, counterpart and address.
- Multiple invoice lines and repeated scalar lists.
- Payment methods.
- Tax totals.
- Income and expense classifications inside lines and summary.
- Nullable fields omitted.
- Greek text.
- `BigDecimal` values with preserved scale.
- `LocalDate`, `LocalTime` and `LocalDateTime` values.

### 10.2 Behaviour tests

- Cross-namespace prefixes in `InvoicesDoc`, `PaymentMethodsDoc` and `RequestedDoc`.
- `RequestedDoc` embedded classification/payment wrappers validate.
- Unknown element subtree is skipped.
- Unknown enum code fails with path, type and code.
- Root name or root namespace mismatch fails.
- Duplicate scalar element fails.
- Unsupported `CancelledInvoicesDoc` root fails.
- Empty string versus absent element behaviour.
- UTF-8 round-trip for Greek text.
- DTD / external entity input is rejected.
- Invalid document fails `validate`, with line/column.
- `write` leaves the caller's stream open.
- All public API null/unsupported-type contracts.

### 10.3 Build acceptance

- `mvn clean verify` passes.
- `mvn javadoc:javadoc` exits 0.
- `mvn dependency:list -DincludeScope=runtime` reports no runtime dependencies.
- `jdeps` reports only JDK modules (`java.base`, `java.xml`).
- No `com.fasterxml`, Spring, Lombok or third-party XML imports in `src/main`.

---

## 11. Documentation

- README: usage examples for serialization, deserialization and validation; mark
  Phase 4 complete in the roadmap.
- CHANGELOG: add the Phase 4 entry under `[Unreleased]`.
- `docs/coverage.md`: add a root-document/schema table and note that these roots are
  serializable and validatable.
- Javadoc: every public codec and exception type, including thread-safety, stream
  ownership, validation cost and unknown-element policy.

---

## 12. Acceptance criteria

- [ ] Eight root documents serialize and deserialize.
- [ ] Component order, names and values match the XSD for every in-scope field.
- [ ] Mixed namespaces validate for `InvoicesDoc`, `PaymentMethodsDoc` and `RequestedDoc`.
- [ ] Unknown enum codes fail with a diagnostic path.
- [ ] Unknown elements are skipped without failing the read.
- [ ] Bundled XSD validation works offline and is opt-in.
- [ ] Golden tests validate against AADE v2.0.2.
- [ ] `mvn clean verify`, `mvn javadoc:javadoc` and the zero-dependency checks pass.
- [ ] README, CHANGELOG and coverage docs are updated.
- [ ] No commits or pushes are made by the agent.

---

## 13. Risks and mitigations

| Risk | Mitigation |
|---|---|
| Reflection drifts from the model | Golden XML plus round-trip equality; model parity tests already pin component names/order |
| Namespace edge is wrong for a nested type | XSD validation for every root, especially `RequestedDoc`; explicit override table |
| AADE rejects prefixed elements | XML namespaces are semantic; prefixes are standard XML; XSD validation proves structure |
| Unknown enum code blocks a response | Fail with exact path/type/code so the enum can be extended deliberately; no silent loss |
| Future AADE element breaks reading | Unknown subtrees are skipped; validation is opt-in |
| `BigDecimal` formatting changes value | `toPlainString` preserves numeric value and scale |
| Empty list versus null is lost | Documented limitation; records preserve null on read when the list is absent |
| `entityData` has no Party discriminator | Reads as `Issuer`; documented limitation for `Counterpart` in that slot |
| Duplicate elements in malformed input | Duplicate scalar detection fails fast |
| XXE or external schema fetch | DTD/external entities disabled; resolver serves only bundled schemas |
| Jar resource loading differs from tests | Resolver maps known names to classpath URLs; test schema loading through the same classpath path used by the jar |
| Schema cache grows or races | Fixed eight-entry cache built lazily with immutable `Schema` instances |
