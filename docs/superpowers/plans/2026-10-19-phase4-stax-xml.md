# Phase 4 — StAX XML Codec and XSD Validation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a pure-JDK StAX codec that serializes and deserializes the eight validatable myDATA root documents and validates them against the bundled AADE v2.0.2 XSDs.

**Architecture:** A reflective record walker. A record component's declaration order is the XML element order and its name is the element name. A root registry supplies the root element, namespace, schema file and prefix declarations. A separate content-namespace table handles the cross-schema edges (`icls`, `ecls`, `pm`, `inv`). Public entry points live in the static `MydataXml` facade; engines, registry and caches are package-private.

**Tech Stack:** Java 25, Maven, JUnit Jupiter 6.1.3 (test only), `javax.xml.stream`, `javax.xml.validation`. Zero runtime dependencies.

**Spec:** `docs/superpowers/specs/2026-10-19-phase4-stax-xml-design.md`

## Global Constraints

- Java 25. Set `JAVA_HOME=C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot` before every Maven command.
- Zero runtime dependencies. Test dependency only: JUnit Jupiter 6.1.3.
- Package root `io.github.marinosagap.aade.mydata`; codec package `...mydata.xml`.
- UTF-8 output with an XML declaration. Compact output; no pretty-printing.
- Money is `BigDecimal`; write with `toPlainString()`.
- `LocalDate`, `LocalTime`, `LocalDateTime` use ISO formats; times always include seconds.
- Enum wire values come from `code()`; reads use strict `fromCode(...)`.
- XSD truth is AADE myDATA v2.0.2. Runtime copies live in
  `src/main/resources/io/github/marinosagap/aade/mydata/xsd/v2.0.2/`.
- **Do not run `git commit` or `git push`.** End every task at `mvn verify`. The maintainer commits manually.
- Do not create or update tests outside the tasks below.
- Every public codec and exception type gets complete Javadoc. `mvn javadoc:javadoc` must stay at exit 0.

## Review Focus

The spec implies these edges; per-type tests do not fully cover them. Each gets an explicit test in its owning task.

1. **The XSD set is ten files, not nine.** `InvoicesDoc-v2.0.2.xsd` includes `TransportTypes-v2.0.2.xsd`. Without that file, schema compilation fails. Its Java types remain deferred to Phase 3B.
2. **`RequestedDoc` wrapper/body namespaces.** `incomeClassificationsDoc`, `expensesClassificationsDoc` and `paymentMethodsDoc` wrappers are in the invoice namespace, but their bodies are income, expense and payment. The immediate child of `paymentMethodsDoc` is also invoice-namespaced. Validate this document, not just serialize it.
3. **XSD choices.** `ResponseType` is either the success sequence or `errors`, not both. Classification records are either `transactionMode` or the detail list. Fixtures use one branch; a test proves a both-branches graph fails validation.
4. **`Party` has no XML discriminator.** `issuer` reads as `Issuer`, `counterpart` as `Counterpart`, and `entityData` as `Issuer`. A `Counterpart` in `CorrelatedEntity.entityData` cannot round-trip as a `Counterpart`.
5. **Empty text.** Empty `String` is `""`; empty text for every other scalar is `null`. Absent lists stay `null`; empty lists are not representable on the wire.
6. **Strict enums.** Unknown codes must fail with the full element path, enum type and raw code. No silent nulls.
7. **`BigDecimal` scale.** `0.10` must remain `0.10`; never use scientific notation.
8. **Schema safety.** The resolver serves only the ten bundled filenames. DTDs and external entities are disabled for input parsing and validation.

---

## File Structure

### Production

| File | Responsibility |
|---|---|
| `xml/MydataXml.java` | Public static facade. Null checks, byte/string/stream adaptation, method delegation. |
| `xml/MydataXmlException.java` | Public runtime base exception. |
| `xml/XmlSerializationException.java` | Public serialization failure. |
| `xml/XmlDeserializationException.java` | Public parse/read failure. |
| `xml/XmlValidationException.java` | Public validation failure with schema file, line and column. |
| `xml/XmlNamespaces.java` | Namespace URI constants. |
| `xml/DocumentDescriptor.java` | Package-private root metadata record. |
| `xml/DocumentRegistry.java` | Root lookup, schema files, content namespaces, `RequestedDoc` overrides. |
| `xml/RecordModel.java` | Package-private immutable record metadata (`ComponentModel`, `ValueKind`). |
| `xml/ModelIntrospector.java` | Reflective record/enum cache, canonical constructor lookup, `Party` selection. |
| `xml/ScalarCodec.java` | Format and parse scalar values. |
| `xml/XmlWriterEngine.java` | StAX writer, record walk, namespace/prefix handling. |
| `xml/XmlReaderEngine.java` | StAX reader, record construction, unknown-element skipping, strict enums. |
| `xml/SchemaRegistry.java` | Cached `Schema` per root, secure validator creation. |
| `xml/BundledSchemaResolver.java` | Classpath-only `LSResourceResolver` for the ten XSD names. |

### Tests

| File | Responsibility |
|---|---|
| `xml/DocumentRegistryTest.java` | Root set, namespaces, schema files, overrides, prefixes. |
| `xml/ModelIntrospectorTest.java` | Component order, list element types, enum access, `Party` selection. |
| `xml/ScalarCodecTest.java` | Value formats, strict parsing, scale preservation. |
| `xml/XmlTestDocuments.java` | Test-only fixture builders. |
| `xml/XmlSerializationTest.java` | Output shape, namespaces, null/empty policy, stream ownership. |
| `xml/XmlDeserializationTest.java` | Round-trip, unknown elements, strict enums, duplicates, XXE, UTF-8. |
| `xml/XmlValidationTest.java` | All-root schema compilation, valid/invalid documents, choice violations. |
| `xml/GoldenDocumentTest.java` | Byte-for-byte golden files, XSD validation, record equality. |

### Resources

- `src/main/resources/io/github/marinosagap/aade/mydata/xsd/v2.0.2/` — ten XSDs plus `SOURCE.md`.
- `src/test/resources/xml/golden/` — eight golden XML documents.

---

## Task 1: Move XSDs to runtime resources and add `TransportTypes`

**Files:**
- Move: `src/test/resources/xsd/v2.0.2/*.xsd` and `SOURCE.md` to
  `src/main/resources/io/github/marinosagap/aade/mydata/xsd/v2.0.2/`
- Create: `.../xsd/v2.0.2/TransportTypes-v2.0.2.xsd`
- Modify: `src/test/java/io/github/marinosagap/aade/mydata/testing/XsdEnumParityTest.java`
- Modify: `src/test/resources/xsd/v2.0.2/` — delete after moving
- Modify: `docs/coverage.md`

**Interfaces:**
- Consumes: nothing.
- Produces: classpath base
  `/io/github/marinosagap/aade/mydata/xsd/v2.0.2/` with ten XSD files.

- [ ] **Step 1: Move the existing nine XSDs**

Run from the repository root:

```powershell
$src = 'src/test/resources/xsd/v2.0.2'
$dst = 'src/main/resources/io/github/marinosagap/aade/mydata/xsd/v2.0.2'
New-Item -ItemType Directory -Force -Path $dst | Out-Null
Get-ChildItem $src -File | Move-Item -Destination $dst
Remove-Item $src -Recurse -Force
```

- [ ] **Step 2: Add the missing `TransportTypes` schema**

`InvoicesDoc-v2.0.2.xsd` includes it. Download the exact v2.0.2 file:

```powershell
Invoke-WebRequest `
  -Uri 'https://raw.githubusercontent.com/firebed/aade-mydata/5.x/xsd/TransportTypes-v2.0.2.xsd' `
  -OutFile "$dst/TransportTypes-v2.0.2.xsd" `
  -UseBasicParsing
```

Verify:

```powershell
Get-ChildItem $dst | Select-Object Name, Length
```

Expected: ten `.xsd` files plus `SOURCE.md`; every XSD has a non-zero length.

- [ ] **Step 3: Update `SOURCE.md`**

Replace its body with:

```markdown
# Vendored AADE myDATA XSDs

Version: AADE myDATA v2.0.2
Mirror: https://github.com/firebed/aade-mydata (branch 5.x, directory xsd/)
Origin: AADE myDATA REST API specification.

These files are a runtime artifact. They are bundled so the library can validate
myDATA documents offline. `TransportTypes-v2.0.2.xsd` is included because
`InvoicesDoc-v2.0.2.xsd` includes it; its Java model is deferred to Phase 3B.

Re-vendor from AADE when the schema version changes.
```

- [ ] **Step 4: Point the enum-parity test at the new classpath**

In `XsdEnumParityTest.xsd()`, change:

```java
XsdEnumParityTest.class.getResourceAsStream("/xsd/v2.0.2/SimpleTypes-v2.0.2.xsd")
```

to:

```java
XsdEnumParityTest.class.getResourceAsStream(
        "/io/github/marinosagap/aade/mydata/xsd/v2.0.2/SimpleTypes-v2.0.2.xsd")
```

- [ ] **Step 5: Update the coverage source path**

In `docs/coverage.md`, change:

```text
The source of truth is the vendored schema in `src/test/resources/xsd/v2.0.2/`.
```

to:

```text
The source of truth is the bundled schema in
`src/main/resources/io/github/marinosagap/aade/mydata/xsd/v2.0.2/`.
```

Change the `TransportTypes-v2.0.2.xsd` deferred-schema row to:

```text
| `TransportTypes-v2.0.2.xsd` (DGM) | Bundled for schema compilation; Java types deferred to Phase 3B |
```

- [ ] **Step 6: Run the tests**

Run:

```powershell
mvn -q "-Dtest=XsdEnumParityTest" test
```

Expected: PASS.

Run:

```powershell
mvn -q verify
```

Expected: BUILD SUCCESS, 98 tests.

---

## Task 2: Root registry and namespace metadata

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/XmlNamespaces.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/DocumentDescriptor.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/DocumentRegistry.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/xml/DocumentRegistryTest.java`

**Interfaces:**
- Consumes: the ten XSD resource names from Task 1.
- Produces:

```java
final class XmlNamespaces {
    static final String INVOICE;
    static final String INCOME;
    static final String EXPENSES;
    static final String PAYMENT;
    static final String NONE; // ""
}

record DocumentDescriptor(
        Class<?> type,
        String elementName,
        String namespace,
        String schemaFile,
        Map<String, String> prefixByNamespace) {
}

final class DocumentRegistry {
    static List<Class<?>> roots();
    static DocumentDescriptor descriptorFor(Class<?> type);
    static String contentNamespace(Class<?> recordType);
    static String bodyNamespaceOverride(Class<?> parentType, String componentName);
}
```

- [ ] **Step 1: Write the failing registry test**

`DocumentRegistryTest` must assert:

- `roots()` is exactly, in order:
  `InvoicesDoc`, `PaymentMethodsDoc`, `RequestedDoc`, `RequestedVatInfo`,
  `RequestedE3Info`, `ResponseDoc`, `IncomeClassificationsDoc`,
  `ExpensesClassificationsDoc`.
- Each descriptor pins element name, namespace and schema file from the spec §5.
- `descriptorFor(CancelledInvoicesDoc.class)` throws `IllegalArgumentException`.
- `descriptorFor(null)` throws `NullPointerException`.
- `contentNamespace(InvoicePaymentMethod.class)` is `PAYMENT`.
- `contentNamespace(PaymentMethodsDoc.class)` is `PAYMENT`.
- `contentNamespace(IncomeClassification.class)`,
  `InvoiceIncomeClassification.class`,
  `InvoiceIncomeClassificationDetail.class` and
  `IncomeClassificationsDoc.class` are `INCOME`.
- The four expense-classification types are `EXPENSES`.
- `contentNamespace(ResponseDoc.class)` and every response record are `NONE`.
- `contentNamespace(PaymentMethodDetail.class)` is `INVOICE`.
- `bodyNamespaceOverride(RequestedDoc.class, "incomeClassificationsDoc")` is `INVOICE`.
- Same for `expensesClassificationsDoc` and `paymentMethodsDoc`.
- `bodyNamespaceOverride(InvoicesDoc.class, "incomeClassification")` is `null`.
- Prefix maps:
  - `InvoicesDoc`: income → `icls`, expenses → `ecls`.
  - `PaymentMethodsDoc`: invoice → `inv`.
  - `RequestedDoc`: income → `icls`, expenses → `ecls`, payment → `pm`.
  - All other roots: empty map.

Use the exact namespace strings:

```text
INVOICE  = http://www.aade.gr/myDATA/invoice/v1.0
INCOME   = https://www.aade.gr/myDATA/incomeClassificaton/v1.0
EXPENSES = https://www.aade.gr/myDATA/expensesClassificaton/v1.0
PAYMENT  = https://www.aade.gr/myDATA/paymentMethod/v1.0
NONE     = ""
```

- [ ] **Step 2: Run the test and confirm it fails**

Run:

```powershell
mvn -q "-Dtest=DocumentRegistryTest" test
```

Expected: compilation failure because the three production types do not exist.

- [ ] **Step 3: Implement `XmlNamespaces` and `DocumentDescriptor`**

`XmlNamespaces` is a package-private final class with a private constructor.

`DocumentDescriptor` is a package-private record. Its compact constructor must:

- `Objects.requireNonNull` the type, element name, namespace, schema file and prefix map.
- Store an immutable copy of the prefix map.

- [ ] **Step 4: Implement `DocumentRegistry`**

Use an immutable `List<Class<?>> ROOTS` and an immutable `Map<Class<?>, DocumentDescriptor>`.
Build descriptors explicitly; do not derive XML names from Java simple names.

`schemaFile` values:

| Root | Schema file |
|---|---|
| `InvoicesDoc` | `InvoicesDoc-v2.0.2.xsd` |
| `PaymentMethodsDoc` | `paymentMethods-v2.0.2.xsd` |
| `RequestedDoc` | `requestedInvoicesDoc-v2.0.2.xsd` |
| `RequestedVatInfo` | `RequestVatInfoResponse-v2.0.2.xsd` |
| `RequestedE3Info` | `RequestE3InfoResponse-v2.0.2.xsd` |
| `ResponseDoc` | `response-v2.0.2.xsd` |
| `IncomeClassificationsDoc` | `incomeClassification-v2.0.2.xsd` |
| `ExpensesClassificationsDoc` | `expensesClassification-v2.0.2.xsd` |

`contentNamespace` rules:

```text
response package                         -> NONE
InvoicePaymentMethod, PaymentMethodsDoc  -> PAYMENT
the four income-classification types     -> INCOME
the four expense-classification types    -> EXPENSES
everything else                          -> INVOICE
```

The four income types are `IncomeClassification`, `InvoiceIncomeClassification`,
`InvoiceIncomeClassificationDetail`, `IncomeClassificationsDoc`.
The four expense types are `ExpenseClassification`, `InvoiceExpensesClassification`,
`InvoiceExpensesClassificationDetail`, `ExpensesClassificationsDoc`.

`bodyNamespaceOverride` returns `INVOICE` only for the three `RequestedDoc`
components listed in Step 1; otherwise `null`.

`descriptorFor` throws:

```java
throw new IllegalArgumentException("Unsupported myDATA root: " + type.getName());
```

- [ ] **Step 5: Run the targeted tests**

Run:

```powershell
mvn -q "-Dtest=DocumentRegistryTest" test
```

Expected: PASS.

Run:

```powershell
mvn -q verify
```

Expected: BUILD SUCCESS.

---

## Task 3: Record introspection and scalar codec

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/RecordModel.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/ModelIntrospector.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/ScalarCodec.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/xml/ModelIntrospectorTest.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/xml/ScalarCodecTest.java`

**Interfaces:**
- Consumes: model records and enums.
- Produces:

```java
enum ValueKind {
    STRING, BIG_DECIMAL, INTEGER, LONG, BOOLEAN,
    LOCAL_DATE, LOCAL_TIME, LOCAL_DATE_TIME, ENUM, RECORD, PARTY
}

record ComponentModel(
        RecordComponent component,
        Class<?> rawType,
        Class<?> elementType, // null unless list
        boolean list,
        ValueKind kind) {
    String name();
}

record RecordModel(
        Class<?> type,
        List<ComponentModel> components,
        Map<String, ComponentModel> byName,
        Constructor<?> constructor) {
}

final class ModelIntrospector {
    static RecordModel model(Class<?> recordType);
    static Object enumCode(Object enumValue);
    static Object parseEnum(Class<?> enumType, String code);
    static Class<?> partyImplementation(String componentName);
}

final class ScalarCodec {
    static boolean isScalar(Class<?> type);
    static String format(Object value);
    static Object parse(Class<?> targetType, String text);
}
```

- [ ] **Step 1: Write the failing introspection tests**

`ModelIntrospectorTest` must assert:

- `model(InvoiceHeader.class)` has 31 components; first is `series`; order includes
  `correlatedInvoices`, `otherCorrelatedEntities`, `multipleConnectedMarks` in the
  record's declaration positions.
- `correlatedInvoices` is a list with element type `Long` and kind `LONG`.
- `model(InvoiceDetails.class).byName().get("incomeClassification")` is a list with
  element type `IncomeClassification` and kind `RECORD`.
- `model(InvoiceSummary.class).byName().get("totalNetValue")` has kind
  `BIG_DECIMAL`.
- `model(AadeBookInvoice.class).byName().get("issuer")` has kind `PARTY`.
- `enumCode(VatCategory.STANDARD_24)` is `1`.
- `enumCode(IncomeClassificationType.E3_561_001)` is `"E3_561_001"`.
- `parseEnum(VatCategory.class, "1")` is `STANDARD_24`.
- `parseEnum(IncomeClassificationType.class, "E3_561_001")` is the same constant.
- `parseEnum(VatCategory.class, "99")` throws `IllegalArgumentException`.
- `partyImplementation("issuer")` is `Issuer`.
- `partyImplementation("counterpart")` is `Counterpart`.
- `partyImplementation("entityData")` is `Issuer`.
- `partyImplementation("anythingElse")` is `Issuer`.
- `model(Party.class)` is not used; do not add a test for it.

- [ ] **Step 2: Write the failing scalar tests**

`ScalarCodecTest` must assert:

- `format(new BigDecimal("0.10"))` is `"0.10"`.
- `format(new BigDecimal("1000000"))` is `"1000000"`, not scientific notation.
- `format(LocalDate.of(2026, 10, 19))` is `"2026-10-19"`.
- `format(LocalTime.of(10, 15))` is `"10:15:00"`.
- `format(LocalTime.of(10, 15, 30, 123_000_000))` is `"10:15:30.123"`.
- `format(LocalDateTime.of(2026, 10, 19, 10, 15))` is `"2026-10-19T10:15:00"`.
- `format(true)` is `"true"`.
- `format(42)` and `format(42L)` are `"42"`.
- `format(VatCategory.STANDARD_24)` is `"1"`.
- `format(IncomeClassificationType.E3_561_001)` is `"E3_561_001"`.
- `parse(String.class, "  keep  ")` returns the text unchanged.
- `parse(BigDecimal.class, "0.10")` returns `new BigDecimal("0.10")`.
- `parse(Integer.class, "42")`, `parse(Long.class, "42")`, `parse(Boolean.class, "true")`.
- `parse(Boolean.class, "1")` is `true`; `parse(Boolean.class, "0")` is `false`.
- `parse(Boolean.class, "yes")` throws `IllegalArgumentException`.
- `parse(LocalDate.class, "2026-10-19")`, `parse(LocalTime.class, "10:15:30")`,
  `parse(LocalDateTime.class, "2026-10-19T10:15:30")`.
- `parse(VatCategory.class, "1")` and `parse(IncomeClassificationType.class, "E3_561_001")`.
- `parse(VatCategory.class, "99")` throws `IllegalArgumentException`.

- [ ] **Step 3: Run the tests and confirm they fail**

Run:

```powershell
mvn -q "-Dtest=ModelIntrospectorTest,ScalarCodecTest" test
```

Expected: compilation failure because the production types do not exist.

- [ ] **Step 4: Implement `RecordModel`**

Use package-private records:

```java
record ComponentModel(
        RecordComponent component,
        Class<?> rawType,
        Class<?> elementType,
        boolean list,
        ValueKind kind) {

    String name() {
        return component.getName();
    }
}
```

`RecordModel` validates that component names are unique and stores an immutable
`byName` map.

- [ ] **Step 5: Implement `ModelIntrospector`**

Use a `ClassValue<RecordModel>` cache. For each record:

- Read `type.getRecordComponents()` in declaration order.
- Raw type is `RecordComponent.getType()`.
- If raw type is `List.class`, read the generic type via
  `RecordComponent.getGenericType()`, cast to `ParameterizedType`, and take the
  single actual type argument as the element type.
- Determine `ValueKind` in this order:
  `String`, `BigDecimal`, `Integer`, `Long`, `Boolean`, `LocalDate`, `LocalTime`,
  `LocalDateTime`, enum, `Party`, record.
- Resolve the canonical constructor with `type.getDeclaredConstructor(componentTypes)`.
  Records in this project are public, so no `setAccessible` is required.
- Throw `IllegalArgumentException` for an unsupported component type or a non-record
  class.

Enum access:

- Cache an `EnumCodec` per enum class with `code()` and the matching static
  `fromCode(...)` method.
- `code()` may return `int` or `String`. Use the return type as the expected
  `fromCode` parameter type.
- `parseEnum` coerces `String` to `Integer` for `int`/`Integer` parameters, invokes
  `fromCode`, and rethrows an unknown-code `IllegalArgumentException` with the raw
  code in the message.

`partyImplementation`:

```java
return switch (componentName) {
    case "counterpart" -> Counterpart.class;
    default -> Issuer.class;
};
```

- [ ] **Step 6: Implement `ScalarCodec`**

`isScalar` is true for `String`, `BigDecimal`, `Integer`, `Long`, `Boolean`,
`LocalDate`, `LocalTime`, `LocalDateTime` and enum types.

`format` uses the table in spec §7.2. For enums, delegate to
`ModelIntrospector.enumCode`.

`parse`:

- `String` returns the text unchanged.
- `BigDecimal` uses `new BigDecimal(text)`.
- `Integer`/`Long` use `parseInt`/`parseLong`.
- `Boolean` accepts `true`, `false`, `1`, `0`; anything else throws
  `IllegalArgumentException`.
- Date/time use `DateTimeFormatter.ISO_LOCAL_DATE`, `ISO_LOCAL_TIME`,
  `ISO_LOCAL_DATE_TIME`.
- Enums delegate to `ModelIntrospector.parseEnum`.
- Unsupported types throw `IllegalArgumentException`.

- [ ] **Step 7: Run the targeted tests**

Run:

```powershell
mvn -q "-Dtest=ModelIntrospectorTest,ScalarCodecTest" test
```

Expected: PASS.

Run:

```powershell
mvn -q verify
```

Expected: BUILD SUCCESS.

---

## Task 4: Serialization engine and write API

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/MydataXmlException.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/XmlSerializationException.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/XmlWriterEngine.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/MydataXml.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/xml/XmlTestDocuments.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/xml/XmlSerializationTest.java`

**Interfaces:**
- Consumes: `DocumentRegistry`, `ModelIntrospector`, `ScalarCodec`.
- Produces:

```java
public final class MydataXml {
    public static String toXml(Object document);
    public static byte[] toBytes(Object document);
    public static void write(Object document, OutputStream out);
}

final class XmlWriterEngine {
    static void write(Object document, OutputStream out);
}
```

- [ ] **Step 1: Create the minimal test fixture helper**

`XmlTestDocuments` is a package-private final test class. Start with:

```java
static Address address(String city)
static Issuer issuer()
static Counterpart counterpart()
static InvoiceHeader minimalHeader()
static InvoiceDetails minimalLine()
static InvoiceSummary minimalSummary()
static AadeBookInvoice minimalInvoice()
static InvoicesDoc minimalInvoicesDoc()
```

Use valid required fields:

- `Address("Ermou", "1", "10563", "Athens")`
- `Issuer("123456789", CountryCode.GR, 0, "Πωλητής", address("Αθήνα"), null, null, null)`
- `InvoiceHeader("A", "1", LocalDate.of(2026, 10, 19), InvoiceType.SALE_INVOICE,
  null, null, null, null, null, null, null, null, null, null, null, null, null,
  null, null, null, null, null, null, null, null, null, null, null, null, null, null)`
- `InvoiceDetails(1, null, null, null, "Υπηρεσία", null, BigDecimal.ONE, null,
  null, new BigDecimal("100.00"), VatCategory.STANDARD_24,
  new BigDecimal("24.00"), null, null, null, null, null, null, null, null, null,
  null, null, null, null, null, null, null, null, null, null, null)`
- `InvoiceSummary(new BigDecimal("100.00"), new BigDecimal("24.00"),
  BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
  BigDecimal.ZERO, new BigDecimal("124.00"), null, null)`
- `AadeBookInvoice(null, null, null, null, null, issuer(), counterpart(),
  minimalHeader(), null, List.of(minimalLine()), null, minimalSummary(), null, null)`

Do not use all-null headers in tests that are later validated.

- [ ] **Step 2: Write the failing serialization tests**

`XmlSerializationTest` must assert:

- `toBytes(minimalInvoicesDoc())` starts with
  `<?xml version="1.0" encoding="UTF-8"?>`.
- The root is
  `<InvoicesDoc xmlns="http://www.aade.gr/myDATA/invoice/v1.0">`.
- `toXml(doc)` equals `new String(toBytes(doc), UTF_8)`.
- Null components are omitted: a `InvoiceHeader` with `series == null` does not
  contain `<series>`.
- An empty list is omitted: `new InvoicesDoc(List.of())` has no `<invoice>`.
- An empty string emits an empty element: `<series></series>` or `<series/>`;
  assert the output contains `<series` and does not contain a text value.
- `BigDecimal("0.10")` appears as `0.10`.
- `LocalDate`, `LocalTime` and `LocalDateTime` appear in ISO form with seconds.
- Boolean and enum values use `true` and the numeric/string wire code.
- A `PaymentMethodDetail` with `ProvidersSignature` and `ECRToken` writes those
  nested records with their exact capitalized element names.
- `InvoicesDoc` with income and expense classifications declares `xmlns:icls` and
  `xmlns:ecls` and writes classification bodies with those prefixes.
- `PaymentMethodsDoc` declares `xmlns:inv` and writes `PaymentMethodDetail` fields
  with the `inv` prefix.
- `RequestedDoc` declares `xmlns:icls`, `xmlns:ecls` and `xmlns:pm`.
- `RequestedDoc/incomeClassificationsDoc` writes the wrapper and
  `incomeInvoiceClassification` in the invoice namespace, then `icls:` fields.
- `RequestedDoc/paymentMethodsDoc` writes `paymentMethods` in the invoice namespace,
  then `pm:` fields, then unprefixed invoice-namespaced `PaymentMethodDetail` fields.
- `ResponseDoc` output contains no `xmlns`.
- `toBytes(new CancelledInvoicesDoc(...))` throws `IllegalArgumentException`.
- `toBytes(null)` throws `NullPointerException`.
- `write(doc, stream)` leaves the stream open. Use a
  `CloseTrackingOutputStream extends ByteArrayOutputStream` with a `closed` flag.

- [ ] **Step 3: Run the tests and confirm they fail**

Run:

```powershell
mvn -q "-Dtest=XmlSerializationTest" test
```

Expected: compilation failure because `MydataXml` and `XmlWriterEngine` do not exist.

- [ ] **Step 4: Implement the exception types**

`MydataXmlException`:

```java
public class MydataXmlException extends RuntimeException {
    public MydataXmlException(String message);
    public MydataXmlException(String message, Throwable cause);
}
```

`XmlSerializationException` is `public final`, extends `MydataXmlException`, and has
the same two constructors. Add Javadoc to both.

- [ ] **Step 5: Implement `MydataXml` write methods**

```java
public static String toXml(Object document) {
    return new String(toBytes(document), StandardCharsets.UTF_8);
}

public static byte[] toBytes(Object document) {
    Objects.requireNonNull(document, "document");
    ByteArrayOutputStream out = new ByteArrayOutputStream();
    write(document, out);
    return out.toByteArray();
}

public static void write(Object document, OutputStream out) {
    Objects.requireNonNull(document, "document");
    Objects.requireNonNull(out, "out");
    XmlWriterEngine.write(document, out);
}
```

Add class-level Javadoc: thread safety, compact output, no automatic validation.
Add method Javadoc with `@throws IllegalArgumentException` for unsupported roots.

- [ ] **Step 6: Implement `XmlWriterEngine`**

Algorithm:

1. Resolve `DocumentDescriptor` from `document.getClass()`. Let the registry's
   `IllegalArgumentException` propagate.
2. Create an `XMLStreamWriter` from `XMLOutputFactory.newFactory()` with UTF-8.
3. `writeStartDocument("UTF-8", "1.0")`.
4. Write the root:
   - If the root namespace is non-empty:
     - `setDefaultNamespace(namespace)`
     - `writeStartElement("", elementName, namespace)`
     - `writeDefaultNamespace(namespace)`
   - Else: `writeStartElement(elementName)`.
   - For each prefix entry: `setPrefix(prefix, namespaceUri)` and
     `writeNamespace(prefix, namespaceUri)`.
5. Write the record body with the root content namespace.
6. `writeEndDocument()`, `flush()`. Do not close the stream.

Record body:

- For each `ComponentModel` in order, invoke its accessor.
- `null` value: skip.
- List: for each item, write one element named after the component. Empty list emits
  nothing. Null item throws `XmlSerializationException`.
- Scalar: write wrapper in the parent body namespace, write formatted text, end.
- Record/Party:
  - Write wrapper in the parent body namespace.
  - Compute child body namespace:
    `DocumentRegistry.contentNamespace(runtimeType)`.
  - Apply `DocumentRegistry.bodyNamespaceOverride(parentType, componentName)` when
    non-null.
  - Write the child body with that namespace.
  - End the wrapper.

Element namespace helper:

```java
private static void startElement(
        XMLStreamWriter writer,
        String localName,
        String namespace,
        String rootNamespace,
        DocumentDescriptor descriptor) throws XMLStreamException {
    if (namespace.equals(rootNamespace)) {
        writer.writeStartElement(localName); // default namespace applies
        return;
    }
    String prefix = descriptor.prefixByNamespace().get(namespace);
    if (prefix == null) {
        throw new XmlSerializationException(
                "No prefix declared for namespace " + namespace
                        + " in " + descriptor.elementName());
    }
    writer.writeStartElement(prefix, localName, namespace);
}
```

For `ResponseDoc`, `rootNamespace` and every content namespace are `""`; this writes
unprefixed elements.

Path tracking:

- Keep a `Deque<String>` of component/root names.
- On any `XMLStreamException` or reflection failure, throw
  `XmlSerializationException("Cannot serialize " + String.join("/", path)
  + ": " + cause.getMessage(), cause)`.
- Do not wrap `IllegalArgumentException` from the registry.

- [ ] **Step 7: Run the targeted tests**

Run:

```powershell
mvn -q "-Dtest=XmlSerializationTest" test
```

Expected: PASS.

Run:

```powershell
mvn -q verify
```

Expected: BUILD SUCCESS.

---

## Task 5: Deserialization engine and read API

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/XmlDeserializationException.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/XmlReaderEngine.java`
- Modify: `src/main/java/io/github/marinosagap/aade/mydata/xml/MydataXml.java`
- Modify: `src/test/java/io/github/marinosagap/aade/mydata/xml/XmlTestDocuments.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/xml/XmlDeserializationTest.java`

**Interfaces:**
- Consumes: `DocumentRegistry`, `ModelIntrospector`, `ScalarCodec`.
- Produces:

```java
public final class MydataXml {
    public static <T> T fromXml(Class<T> type, String xml);
    public static <T> T fromBytes(Class<T> type, byte[] xml);
    public static <T> T read(Class<T> type, InputStream in);
}

final class XmlReaderEngine {
    static <T> T read(Class<T> type, InputStream in);
}
```

- [ ] **Step 1: Add failing deserialization tests**

`XmlDeserializationTest` must assert:

- `fromBytes(InvoicesDoc.class, toBytes(minimalInvoicesDoc()))` equals the original.
- `fromXml` round-trips the same document.
- `read` round-trips and leaves the caller's stream open.
- `fromBytes` round-trips Greek text in `series`, `itemDescr` and names.
- Unknown elements are skipped:
  insert `<futureField><nested>ignored</nested></futureField>` before the closing
  `</invoice>`; the read succeeds and known fields are intact.
- Unknown enum code:
  replace `<invoiceType>1.1</invoiceType>` with `<invoiceType>9.9</invoiceType>`;
  throw `XmlDeserializationException` whose message contains
  `InvoicesDoc/invoice/invoiceHeader/invoiceType`, `InvoiceType` and `9.9`.
- Root name mismatch: `<NotInvoicesDoc xmlns="...">` throws
  `XmlDeserializationException`.
- Root namespace mismatch: `<InvoicesDoc xmlns="urn:wrong">` throws
  `XmlDeserializationException`.
- Duplicate scalar: two `<invoiceType>` elements throw
  `XmlDeserializationException`.
- Absent list: XML without `<invoice>` reads as `new InvoicesDoc(null)`.
- Repeated list elements preserve order: two `<invoice>` elements produce a
  two-element list in document order.
- Empty string policy: `<series></series>` reads as `""`; an empty
  `<exchangeRate></exchangeRate>` reads as `null`.
- `Party` selection: `issuer` reads as `Issuer`, `counterpart` as `Counterpart`.
- `CorrelatedEntity.entityData` reads as `Issuer`. Add a test with a
  `Counterpart` in that slot and assert the limitation explicitly.
- DTD/XXE input throws `XmlDeserializationException`; use a document with an
  internal `SYSTEM` entity. The test must not read the referenced file.
- `ResponseDoc` with no namespace round-trips.
- `fromXml(null, ...)`, `fromXml(type, null)`, `read(type, null)` throw
  `NullPointerException`.
- `fromXml(CancelledInvoicesDoc.class, ...)` throws `IllegalArgumentException`.

- [ ] **Step 2: Run the tests and confirm they fail**

Run:

```powershell
mvn -q "-Dtest=XmlDeserializationTest" test
```

Expected: compilation failure because the read API does not exist.

- [ ] **Step 3: Implement `XmlDeserializationException`**

`public final class XmlDeserializationException extends MydataXmlException` with the
same two constructors and Javadoc.

- [ ] **Step 4: Add read methods to `MydataXml`**

```java
public static <T> T fromXml(Class<T> type, String xml) {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(xml, "xml");
    return read(type, new StringReader(xml));
}

public static <T> T fromBytes(Class<T> type, byte[] xml) {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(xml, "xml");
    return read(type, new ByteArrayInputStream(xml));
}

public static <T> T read(Class<T> type, InputStream in) {
    Objects.requireNonNull(type, "type");
    Objects.requireNonNull(in, "in");
    return XmlReaderEngine.read(type, in);
}
```

`StringReader` is not an `InputStream`; overload a package-private engine method:

```java
static <T> T read(Class<T> type, Reader reader);
static <T> T read(Class<T> type, InputStream in);
```

`fromXml` delegates to the `Reader` overload; `fromBytes` and `read` delegate to
the `InputStream` overload.

- [ ] **Step 5: Implement `XmlReaderEngine`**

Input factory:

```java
XMLInputFactory factory = XMLInputFactory.newFactory();
factory.setProperty(XMLInputFactory.IS_NAMESPACE_AWARE, true);
factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
```

Also set `XMLConstants.ACCESS_EXTERNAL_DTD` to `""` if the implementation accepts
it; ignore only `IllegalArgumentException` for that optional property. Do not
ignore failures from the three core properties.

Root check:

- `reader.nextTag()` to the first `START_ELEMENT`.
- Normalize `getNamespaceURI()` null to `""`.
- Compare local name and namespace with the descriptor.
- On mismatch throw `XmlDeserializationException` naming expected and actual.

Record read:

- `readRecord(reader, type, path)` expects `START_ELEMENT` and consumes through its
  matching `END_ELEMENT`.
- Build `seen` and `args` arrays sized to `RecordModel.components()`.
- Loop `reader.nextTag()` while `START_ELEMENT`:
  - Find `ComponentModel` by local name. Unknown: `skipElement(reader)`.
  - Non-list duplicate: throw `XmlDeserializationException` with path.
  - List: lazily create `ArrayList`, append; never treat as duplicate.
  - Scalar: `reader.getElementText()`.
  - Record/Party: `readRecord` with the declared record type or the `Party`
    implementation from `ModelIntrospector.partyImplementation(componentName)`.
- Construct with `model.constructor().newInstance(args)`.

Scalar text:

- `String`: return the text unchanged.
- Non-string: `trim()`; if empty return `null`; otherwise `ScalarCodec.parse`.
- Wrap parse failures with path, target type and raw text.

Path:

- Root name first, then each component name.
- Example: `InvoicesDoc/invoice/invoiceHeader/invoiceType`.
- Use the same path in unknown enum, duplicate and type errors.

Skip unknown:

```java
int depth = 1;
while (depth > 0) {
    int event = reader.next();
    if (event == XMLStreamConstants.START_ELEMENT) depth++;
    else if (event == XMLStreamConstants.END_ELEMENT) depth--;
}
```

After the root record, verify the reader reaches `END_DOCUMENT`; a second root
element is an error.

Wrap `XMLStreamException` and factory configuration errors in
`XmlDeserializationException` with the current path.

- [ ] **Step 6: Run the targeted tests**

Run:

```powershell
mvn -q "-Dtest=XmlDeserializationTest" test
```

Expected: PASS.

Run:

```powershell
mvn -q verify
```

Expected: BUILD SUCCESS.

---

## Task 6: Bundled XSD validation API

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/XmlValidationException.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/BundledSchemaResolver.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/xml/SchemaRegistry.java`
- Modify: `src/main/java/io/github/marinosagap/aade/mydata/xml/MydataXml.java`
- Modify: `src/test/java/io/github/marinosagap/aade/mydata/xml/XmlTestDocuments.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/xml/XmlValidationTest.java`

**Interfaces:**
- Consumes: the ten bundled XSDs, `DocumentRegistry`.
- Produces:

```java
public final class MydataXml {
    public static void validate(Class<?> documentType, byte[] xml);
    public static void validate(Class<?> documentType, InputStream xml);
    public static void validate(Object document);
    public static byte[] toValidatedBytes(Object document);
}

final class SchemaRegistry {
    static void validate(Class<?> documentType, InputStream xml);
}
```

- [ ] **Step 1: Extend `XmlTestDocuments` with minimal valid roots**

Add:

```java
static PaymentMethodsDoc minimalPaymentMethodsDoc()
static RequestedDoc minimalRequestedDoc()
static RequestedVatInfo minimalRequestedVatInfo()
static RequestedE3Info minimalRequestedE3Info()
static ResponseDoc minimalResponseDoc()
static IncomeClassificationsDoc minimalIncomeClassificationsDoc()
static ExpensesClassificationsDoc minimalExpensesClassificationsDoc()
```

Use one valid element per root. For `RequestedDoc`, include all five nested
documents so the namespace overrides are exercised. For `ResponseDoc`, use the
success branch only.

- [ ] **Step 2: Write the failing validation tests**

`XmlValidationTest` must assert:

- Every one of the eight minimal roots passes `MydataXml.validate(type, bytes)`.
  This test is what proves the `TransportTypes` dependency is present.
- `MydataXml.validate(minimalInvoicesDoc())` passes.
- `MydataXml.toValidatedBytes(minimalInvoicesDoc())` returns the same bytes as
  `toBytes`.
- An invoice with `invoiceType == null` fails validation. Assert
  `XmlValidationException.getCause()` contains a `SAXParseException`, and the
  message includes the schema filename and line/column.
- `RequestedDoc` with all nested documents passes validation.
- A `ResponseDoc` success response passes.
- A `ResponseDoc` error response passes:
  `AadeResponse(null, null, null, null, null, null, null, null, null, null,
  new ResponseErrors(List.of(new ResponseError("bad", "E1"))),
  ResponseStatusCode.VALIDATION_ERROR)`.
- A response with both `invoiceMark` and `errors` fails validation (XSD choice).
- A classification with both `transactionMode` and a detail list fails validation.
- `validate(CancelledInvoicesDoc.class, bytes)` throws `IllegalArgumentException`.
- `validate((Class<?>) null, bytes)` and `validate(InvoicesDoc.class, (byte[]) null)`
  throw `NullPointerException`.
- `validate(Class, InputStream)` leaves the stream open.
- Validation ignores `xsi:schemaLocation` and uses the bundled schema.

- [ ] **Step 3: Run the tests and confirm they fail**

Run:

```powershell
mvn -q "-Dtest=XmlValidationTest" test
```

Expected: compilation failure because the validation API does not exist.

- [ ] **Step 4: Implement `XmlValidationException`**

```java
public final class XmlValidationException extends MydataXmlException {
    public XmlValidationException(String message, Throwable cause);
    public XmlValidationException(
            String message, String schemaFile, int line, int column, Throwable cause);

    public String schemaFile();
    public int line();
    public int column();
}
```

Use `-1` for unknown line/column. Add Javadoc.

- [ ] **Step 5: Implement `BundledSchemaResolver`**

Package-private final class implementing `org.w3c.dom.ls.LSResourceResolver`.

Allowed filenames are exactly the ten runtime XSD names:

```text
InvoicesDoc-v2.0.2.xsd
SimpleTypes-v2.0.2.xsd
TransportTypes-v2.0.2.xsd
incomeClassification-v2.0.2.xsd
expensesClassification-v2.0.2.xsd
paymentMethods-v2.0.2.xsd
requestedInvoicesDoc-v2.0.2.xsd
RequestVatInfoResponse-v2.0.2.xsd
RequestE3InfoResponse-v2.0.2.xsd
response-v2.0.2.xsd
```

`resolveResource`:

- Return `null` when `systemId` is null.
- Strip everything before the last `/`.
- If the filename is not in the allowed set, return `null`.
- Load
  `/io/github/marinosagap/aade/mydata/xsd/v2.0.2/<filename>` with
  `BundledSchemaResolver.class.getResource(...)`.
- If missing, throw `IllegalStateException` naming the resource.
- Build an `LSInput` with:
  - `systemId` = classpath URL
  - `baseURI` = classpath URL
  - `publicId` = supplied public id
  - `byteStream` = opened classpath stream

Use `DOMImplementationRegistry` to create the `LSInput`:

```java
DOMImplementationLS dom = (DOMImplementationLS) DOMImplementationRegistry
        .newInstance()
        .getDOMImplementation("LS");
```

- [ ] **Step 6: Implement `SchemaRegistry`**

Cache:

```java
private static final ConcurrentHashMap<Class<?>, Schema> SCHEMA_CACHE =
        new ConcurrentHashMap<>();
```

`schemaFor(Class<?>)`:

- `DocumentRegistry.descriptorFor(documentType)` validates the root.
- `computeIfAbsent` loads the schema from the bundled root XSD.
- For each load, create a fresh `SchemaFactory`:
  - `SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)`
  - `setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)`
  - `setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "")`
  - `setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "")`
  - `setResourceResolver(new BundledSchemaResolver())`
- Compile with a `StreamSource` whose systemId is the classpath URL of the root XSD.
- Wrap `SAXException` in `XmlValidationException` with the schema filename.

Validation:

- `Schema.newValidator()` per call.
- Set `ACCESS_EXTERNAL_DTD` and `ACCESS_EXTERNAL_SCHEMA` to `""`.
- `validator.validate(new StreamSource(input))`.
- Do not close the caller's stream.
- Catch `SAXException`: find `SAXParseException` in the cause chain; build
  `"<schemaFile>:<line>:<column>: <message>"`; pass line/column/schemaFile to
  `XmlValidationException`.
- Catch `IOException` and wrap.

- [ ] **Step 7: Add validation methods to `MydataXml`**

```java
public static void validate(Class<?> documentType, byte[] xml) {
    Objects.requireNonNull(documentType, "documentType");
    Objects.requireNonNull(xml, "xml");
    validate(documentType, new ByteArrayInputStream(xml));
}

public static void validate(Class<?> documentType, InputStream xml) {
    Objects.requireNonNull(documentType, "documentType");
    Objects.requireNonNull(xml, "xml");
    SchemaRegistry.validate(documentType, xml);
}

public static void validate(Object document) {
    Objects.requireNonNull(document, "document");
    validate(document.getClass(), toBytes(document));
}

public static byte[] toValidatedBytes(Object document) {
    Objects.requireNonNull(document, "document");
    byte[] bytes = toBytes(document);
    validate(document.getClass(), bytes);
    return bytes;
}
```

Add Javadoc: validation is opt-in, compiles a schema once per root, and uses bundled
resources only.

- [ ] **Step 8: Run the targeted tests**

Run:

```powershell
mvn -q "-Dtest=XmlValidationTest" test
```

Expected: PASS.

Run:

```powershell
mvn -q verify
```

Expected: BUILD SUCCESS.

---

## Task 7: Golden documents and full-root coverage

**Files:**
- Modify: `src/test/java/io/github/marinosagap/aade/mydata/xml/XmlTestDocuments.java`
- Create: `src/test/resources/xml/golden/invoices-doc.xml`
- Create: `src/test/resources/xml/golden/payment-methods-doc.xml`
- Create: `src/test/resources/xml/golden/requested-doc.xml`
- Create: `src/test/resources/xml/golden/requested-vat-info.xml`
- Create: `src/test/resources/xml/golden/requested-e3-info.xml`
- Create: `src/test/resources/xml/golden/response-doc.xml`
- Create: `src/test/resources/xml/golden/income-classifications-doc.xml`
- Create: `src/test/resources/xml/golden/expenses-classifications-doc.xml`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/xml/GoldenDocumentTest.java`

**Interfaces:**
- Consumes: all production API.
- Produces: checked-in byte-stable XML for every root.

- [ ] **Step 1: Add full fixtures to `XmlTestDocuments`**

Add:

```java
static InvoicesDoc fullInvoicesDoc()
static PaymentMethodsDoc fullPaymentMethodsDoc()
static RequestedDoc fullRequestedDoc()
static RequestedVatInfo fullRequestedVatInfo()
static RequestedE3Info fullRequestedE3Info()
static ResponseDoc fullResponseDoc()
static IncomeClassificationsDoc fullIncomeClassificationsDoc()
static ExpensesClassificationsDoc fullExpensesClassificationsDoc()
```

`fullInvoicesDoc()` must include:

- `AadeBookInvoice` identifiers (`uid`, `mark`, `authenticationCode`,
  `transmissionFailure`), issuer and counterpart with addresses.
- A header with all 31 fields set to valid values, including correlated marks,
  other correlated entities, delivery-note header, dispatch date/time, movement
  fields and delivery flags.
- Two invoice lines with all required values and repeated scalar lists.
- Income and expense classifications in both lines and the summary.
- Payment methods with two entries; one includes `ProvidersSignature` and
  `ECRToken`.
- Tax totals with two rows.
- All summary amounts.
- Greek text in names, descriptions and comments.
- `BigDecimal` values with mixed scale such as `100.00`, `0.10` and `24.000`.
- `LocalDate`, `LocalTime` and `LocalDateTime` values.

Use `Issuer` (not `Counterpart`) for `CorrelatedEntity.entityData`.

`fullRequestedDoc()` must include:

- `ContinuationToken("partition-1", "row-1")`.
- `fullInvoicesDoc()`.
- A `CancelledInvoicesDoc` with two cancellations.
- An income classification document using the detail-list choice (not
  `transactionMode`).
- An expense classification document using the detail-list choice and a
  `classificationPostMode`.
- A payment-methods document.

`fullRequestedVatInfo()` sets every `InvoiceVatDetail` component.
`fullRequestedE3Info()` sets every `InvoiceE3Detail` component.
`fullResponseDoc()` uses the success branch with all fields set, including
reception providers and emails.
`fullIncomeClassificationsDoc()` and `fullExpensesClassificationsDoc()` use the
detail-list choice.

- [ ] **Step 2: Write the failing golden test**

`GoldenDocumentTest` uses a record case:

```java
record GoldenCase(String file, Object document, Class<?> type) {}
```

`@MethodSource` supplies the eight cases. For each:

```java
byte[] actual = MydataXml.toBytes(testCase.document());
assertArrayEquals(readGolden(testCase.file()), actual, testCase.file());
MydataXml.validate(testCase.type(), actual);
assertEquals(testCase.document(), MydataXml.fromBytes(testCase.type(), actual),
        testCase.file() + " round-trip");
```

`readGolden` loads `/xml/golden/<file>` from the test classpath.

- [ ] **Step 3: Generate the first golden files**

Add a temporary test helper method or a temporary JUnit test in the same package
that writes each `full*` fixture with `MydataXml.toBytes` to
`target/golden/<name>.xml`. Run it once:

```powershell
mvn -q "-Dtest=GoldenFixtureWriterTest" test
```

Inspect each generated file. Confirm:

- XML declaration and UTF-8 Greek text are present.
- Namespace declarations and prefixes match the spec tables.
- `RequestedDoc` wrappers and bodies have the expected namespaces.
- No `xsi:schemaLocation`.
- No unintended whitespace or indentation.

Copy the generated bytes from `target/golden/` into
`src/test/resources/xml/golden/`, then delete the temporary writer test. Do not
leave a source-writing test in the suite.

- [ ] **Step 4: Run the golden tests**

Run:

```powershell
mvn -q "-Dtest=GoldenDocumentTest" test
```

Expected: PASS for all eight roots: exact bytes, XSD validation, record equality.

- [ ] **Step 5: Run the full build**

Run:

```powershell
mvn -q verify
```

Expected: BUILD SUCCESS, all tests green.

---

## Task 8: Documentation, Javadoc and final verification

**Files:**
- Modify: `README.md`
- Modify: `CHANGELOG.md`
- Modify: `docs/coverage.md`
- Verify: all public codec/exception Javadoc

**Interfaces:**
- Consumes: the completed codec.
- Produces: user-facing documentation and a verified build.

- [ ] **Step 1: Update `README.md`**

- Change the status paragraph to say the model and XML codec are implemented; the
  HTTP client is still pending.
- Add a `## XML` section after `## Dependencies` with examples:

```java
InvoicesDoc document = ...;

byte[] xml = MydataXml.toBytes(document);
MydataXml.validate(document);

InvoicesDoc parsed = MydataXml.fromBytes(InvoicesDoc.class, xml);
```

- Document:
  - Validation is opt-in; `toBytes` and `fromXml` do not validate.
  - Unknown elements are skipped; unknown enum codes fail.
  - The facade is thread-safe; streams passed to `write`/`read` are not closed.
  - Bundled v2.0.2 schemas are used for offline validation.
- Mark Phase 4 complete in the roadmap.
- Keep the zero-runtime-dependency statement.

- [ ] **Step 2: Update `CHANGELOG.md`**

Add under `[Unreleased]` / `### Added`:

```markdown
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
```

- [ ] **Step 3: Update `docs/coverage.md`**

- Add a `## XML roots` table listing all eight roots, their namespaces and schema
  files, with `Phase 4` status.
- State that `CancelledInvoicesDoc` is nested-only and not a root.
- Keep the `TransportTypes` row as bundled-for-compilation / Java types deferred.
- Fix any remaining test-resource path references.

- [ ] **Step 4: Check public Javadoc**

Confirm every public type and method in `xml` has Javadoc, especially:

- `MydataXml` class and all ten methods.
- All four exception types.
- `@throws NullPointerException`, `@throws IllegalArgumentException`,
  `@throws XmlSerializationException`, `@throws XmlDeserializationException`,
  `@throws XmlValidationException` where applicable.
- Thread-safety and stream-ownership notes.

- [ ] **Step 5: Run the full verification**

```powershell
$env:JAVA_HOME='C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot'
mvn clean verify
mvn javadoc:javadoc
mvn dependency:list -DincludeScope=runtime
jdeps --print-module-deps target/aade-mydata-java-0.1.0-SNAPSHOT.jar
git diff --check
```

Expected:

- `mvn clean verify`: BUILD SUCCESS.
- `mvn javadoc:javadoc`: exit 0.
- Runtime dependency list: none.
- `jdeps`: only JDK modules, expected `java.base,java.xml`.
- `git diff --check`: exit 0.

- [ ] **Step 6: Review the working tree**

Run:

```powershell
git status --short
```

Confirm only intended files changed. Do not commit or push.

Suggested commit messages for the maintainer (do not execute):

```text
feat(xml): add StAX codec for myDATA v2.0.2 documents
feat(xml): validate documents with bundled AADE schemas
test(xml): add golden documents and codec edge cases
docs: document the XML codec and mark Phase 4 complete
```

---

## Acceptance Checklist

- [ ] Eight roots serialize and deserialize.
- [ ] `InvoicesDoc`, `PaymentMethodsDoc` and `RequestedDoc` validate with mixed namespaces.
- [ ] Unknown elements are skipped; unknown enum codes fail with path/type/code.
- [ ] Empty string, empty list and `null` behaviour matches the spec.
- [ ] `ResponseDoc` and classification XSD choices are validated.
- [ ] `BigDecimal` scale and ISO date/time formats survive round-trip.
- [ ] DTD/XXE input is rejected; schemas load from bundled resources only.
- [ ] Golden files match byte-for-byte and validate against v2.0.2.
- [ ] `mvn clean verify`, `mvn javadoc:javadoc`, zero-runtime-dependency and `jdeps`
      checks pass.
- [ ] README, CHANGELOG and coverage docs are updated.
- [ ] No commits or pushes were made by the agent.
