# Phase 2 — Core Domain Models Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the myDATA invoice domain model as immutable records and enums, with zero runtime dependencies and exact AADE v2.0.2 element parity.

**Architecture:** Plain Java records/enums under `io.github.marinosagap.aade.mydata.model` and `.model.enums`. No annotations, no serialization code. Record component names are the XML element names, declared in XSD order, so a later reflective StAX layer can serialize them unchanged.

**Tech Stack:** Java 25, Maven, JUnit Jupiter 6.1.3 (test only). No runtime dependencies.

**Spec:** `docs/superpowers/specs/2026-10-19-phase2-domain-models-design.md`

## Global Constraints

- Java release: `25` (`maven.compiler.release`).
- Runtime dependencies: **none**. JUnit is `test` scope only.
- **No Jackson imports** anywhere in `src/main` (Jackson was removed from the project).
- Root package: `io.github.marinosagap.aade.mydata.model`, enums in `.model.enums`.
- A record component's name **is** the XML element name; declaration order **is** XSD order.
- Amounts are `BigDecimal`; dates `LocalDate`; times `LocalTime`; **no timezone**.
- Records with `List` components defensively copy with `List.copyOf(...)` in a compact constructor.
- Full Javadoc, including the official AADE description on every enum constant.
- `AGENTS.md` rule: **agents must not run `git commit` or `git push`.** Each task ends by *proposing* a commit message; the maintainer commits.

## Review Focus

1. **Null optional components** — constructing any record with `null` optionals must succeed; equals/hashCode/toString must not throw.
2. **`BigDecimal` scale sensitivity** — `1.0` and `1.00` are `equals`-false in records; callers must know scale is preserved, not normalized.
3. **Unknown enum codes** — `fromCode` must throw `IllegalArgumentException` with the offending code in the message, never return `null`.
4. **Mutable list leakage** — a caller mutating the list passed to a wrapper must not change the record.
5. **Component-name drift** — a renamed component silently changes the XML element; parity tests pin every name and order.

---

### Task 1: `CountryCode` and `CurrencyCode`

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/enums/CountryCode.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/enums/CurrencyCode.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/enums/CountryCodeTest.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/enums/CurrencyCodeTest.java`

**Interfaces:**
- Produces:
  - `public enum CountryCode { ...; public String code(); public static CountryCode fromCode(String code); }` — 247 constants, constant name equals code.
  - `public enum CurrencyCode { ...; public String code(); public static CurrencyCode fromCode(String code); }` — 166 constants, constant name equals code.

- [ ] **Step 1: Write the failing tests**

```java
// CountryCodeTest
@Test void hasAllCodes() { assertEquals(247, CountryCode.values().length); }
@Test void exposesCode() { assertEquals("GR", CountryCode.GR.code()); }
@Test void roundTrips() { assertSame(CountryCode.GR, CountryCode.fromCode("GR")); }
@Test void rejectsUnknown() {
    var ex = assertThrows(IllegalArgumentException.class, () -> CountryCode.fromCode("XX"));
    assertTrue(ex.getMessage().contains("XX"));
}

// CurrencyCodeTest
@Test void hasAllCodes() { assertEquals(166, CurrencyCode.values().length); }
@Test void exposesCode() { assertEquals("EUR", CurrencyCode.EUR.code()); }
@Test void roundTrips() { assertSame(CurrencyCode.EUR, CurrencyCode.fromCode("EUR")); }
@Test void rejectsUnknown() {
    var ex = assertThrows(IllegalArgumentException.class, () -> CurrencyCode.fromCode("XXX"));
    assertTrue(ex.getMessage().contains("XXX"));
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn -q -Dtest=CountryCodeTest,CurrencyCodeTest test`
Expected: compilation failure — the enums do not exist.

- [ ] **Step 3: Implement the enums**

`CountryCode` constants (all 247):

`AD AE AF AG AI AL AM AN AO AQ AR AS AT AU AW AX AZ BA BB BD BE BF BG BH BI BJ BL BM BN BO BR BS BT BV BW BY BZ CA CC CD CF CG CH CI CK CL CM CN CO CR CU CV CX CY CZ DE DJ DK DM DO DZ EC EE EG EH ER ES ET FI FJ FK FM FO FR GA GB GD GE GF GG GH GI GL GM GN GP GQ GR GS GT GU GW GY HK HM HN HR HT HU ID IE IL IM IN IO IQ IR IS IT JE JM JO JP KE KG KH KI KM KN KP KR KW KY KZ LA LB LC LI LK LR LS LT LU LV LY MA MC MD ME MF MG MH MK ML MM MN MO MP MQ MR MS MT MU MV MW MX MY MZ NA NC NE NF NG NI NL NO NP NR NU NZ OC OM PA PE PF PG PH PK PL PM PN PR PS PT PW PY QA RE RO RS RU RW SA SB SC SD SE SG SH SI SJ SK SL SM SN SO SR ST SV SY SZ TC TD TF TG TH TJ TK TL TM TN TO TR TT TV TW TZ UA UG UM US UY UZ VA VC VE VG VI VN VU WF WS YE YT ZA ZM ZW`

`CurrencyCode` constants (all 166):

`AED AFN ALL AMD ANG AOA ARS AUD AWG AZN BAM BBD BDT BGN BHD BIF BMD BND BOB BOV BRL BSD BTN BWP BYR BZD CAD CDF CHF CLF CLP CNY COP COU CRC CUC CUP CVE CZK DJF DKK DOP DZD EEK EGP ERN ETB EUR FJD FKP GBP GEL GHS GIP GMD GNF GTQ GWP GYD HKD HNL HRK HTG HUF IDR ILS INR IQD IRR ISK JMD JOD JPY KES KGS KHR KMF KPW KRW KWD KYD KZT LAK LBP LKR LRD LSL LTL LVL LYD MAD MDL MGA MKD MMK MNT MOP MRO MUR MVR MWK MXN MXV MYR MZN NAD NGN NIO NOK NPR NZD OMR PAB PEN PGK PHP PKR PLN PYG QAR RON RSD RUB RWF SAR SBD SCR SDG SEK SGD SHP SLL SOS SRD STD SVC SYP SZL THB TJS TMT TND TOP TRY TTD TVD TWD TZS UAH UGX USD UYU UZS VEF VND VUV WST XAF XCD XOF XPD XPF YER ZAR ZMK ZWL`

Implementation shape:

```java
public enum CountryCode {
    AD, AE, /* ... all codes ... */ ZW;

    public String code() { return name(); }

    public static CountryCode fromCode(String code) {
        return CountryCode.valueOf(code);
    }
}
```

`valueOf` already throws `IllegalArgumentException` containing the bad name; wrap it only if the message must be customised.

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn -q -Dtest=CountryCodeTest,CurrencyCodeTest test`
Expected: PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add CountryCode and CurrencyCode enums

ISO 3166-1 alpha-2 and ISO 4217 code sets required by Party and
InvoiceHeader.
```

---

### Task 2: AADE code enums

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/enums/InvoiceType.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/enums/VatCategory.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/enums/PaymentMethodType.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/enums/VatExemptionCategory.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/enums/AadeEnumsTest.java`

**Interfaces:**
- Produces:
  - `InvoiceType`: `String code()`, `static InvoiceType fromCode(String)`, 55 constants per spec §7.1.
  - `VatCategory`: `int code()`, `static VatCategory fromCode(int)`, 10 constants per spec §7.2.
  - `PaymentMethodType`: `int code()`, `static PaymentMethodType fromCode(int)`, 8 constants per spec §7.3.
  - `VatExemptionCategory`: `int code()`, `static VatExemptionCategory fromCode(int)`, 31 constants per spec §7.4.

- [ ] **Step 1: Write the failing tests**

```java
@Test void invoiceTypeCount() { assertEquals(55, InvoiceType.values().length); }
@Test void invoiceTypeCodes() {
    assertEquals("1.1", InvoiceType.SALE_INVOICE.code());
    assertEquals("11.1", InvoiceType.RETAIL_RECEIPT.code());
    assertEquals("17.6", InvoiceType.EXPENSE_ADJUSTMENT_TAX.code());
    assertEquals("4", InvoiceType.CODE_4.code());
    assertEquals("12", InvoiceType.CODE_12.code());
}
@Test void vatCategoryCodes() {
    assertEquals(10, VatCategory.values().length);
    assertEquals(1, VatCategory.STANDARD_24.code());
    assertEquals(7, VatCategory.ZERO.code());
    assertEquals(10, VatCategory.REDUCED_4_ART_31.code());
}
@Test void paymentMethodCodes() {
    assertEquals(8, PaymentMethodType.values().length);
    assertEquals(3, PaymentMethodType.CASH.code());
    assertEquals(5, PaymentMethodType.ON_CREDIT.code());
    assertEquals(7, PaymentMethodType.POS.code());
    assertEquals(8, PaymentMethodType.IRIS.code());
}
@Test void vatExemptionCodes() {
    assertEquals(31, VatExemptionCategory.values().length);
    assertEquals(1, VatExemptionCategory.ARTICLE_2_3.code());
    assertEquals(31, VatExemptionCategory.ARTICLE_58_IOSS.code());
}
@Test void fromCodeRoundTripsAndRejectsUnknown() {
    assertSame(InvoiceType.SALE_INVOICE, InvoiceType.fromCode("1.1"));
    assertSame(VatCategory.STANDARD_24, VatCategory.fromCode(1));
    assertSame(PaymentMethodType.CASH, PaymentMethodType.fromCode(3));
    assertSame(VatExemptionCategory.ARTICLE_2_3, VatExemptionCategory.fromCode(1));
    assertThrows(IllegalArgumentException.class, () -> InvoiceType.fromCode("99.9"));
    assertThrows(IllegalArgumentException.class, () -> VatCategory.fromCode(99));
}
```

- [ ] **Step 2: Run tests to verify they fail**

Run: `mvn -q -Dtest=AadeEnumsTest test`
Expected: compilation failure.

- [ ] **Step 3: Implement the four enums**

Use the exact constant→code tables in spec §7.1–§7.4. Shape:

```java
public enum InvoiceType {
    SALE_INVOICE("1.1"), /* ... */ ;
    private final String code;
    InvoiceType(String code) { this.code = code; }
    public String code() { return code; }
    public static InvoiceType fromCode(String code) { /* linear scan, throw IAE with code */ }
}
```

Int enums are identical with `int` and `int code`.

Every constant gets Javadoc with the official AADE description (spec §7), e.g.
`/** Τιμολόγιο Πώλησης / Sale invoice. */`.

- [ ] **Step 4: Run tests to verify they pass**

Run: `mvn -q -Dtest=AadeEnumsTest test`
Expected: PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add AADE invoice, VAT, payment and exemption enums

Codes match AADE v2.0.2; constant names are descriptive while the
original wire code is preserved on each constant.
```

---

### Task 3: `Address`

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/Address.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/AddressTest.java`

**Interfaces:**
- Produces: `public record Address(String street, String number, String postalCode, String city) {}`

- [ ] **Step 1: Write the failing test**

```java
@Test void componentNamesMatchXsdOrder() {
    assertArrayEquals(
        new String[]{"street", "number", "postalCode", "city"},
        java.util.Arrays.stream(Address.class.getRecordComponents())
            .map(java.lang.reflect.RecordComponent::getName).toArray(String[]::new));
}
@Test void constructsAndCompares() {
    var a = new Address("Ermou", "1", "10563", "Athens");
    assertEquals("Athens", a.city());
    assertEquals(a, new Address("Ermou", "1", "10563", "Athens"));
}
@Test void permitsNullOptionals() {
    var a = new Address(null, null, null, null);
    assertDoesNotThrow(a::hashCode);
}
```

- [ ] **Step 2: Run test to verify it fails** — `mvn -q -Dtest=AddressTest test` → compilation failure.

- [ ] **Step 3: Implement `Address`** exactly as the signature above.

- [ ] **Step 4: Run test to verify it passes** — `mvn -q -Dtest=AddressTest test` → PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add Address record
```

---

### Task 4: `Party` / `Issuer` / `Counterpart`

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/Party.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/Issuer.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/Counterpart.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/PartyTest.java`

**Interfaces:**
- Produces:
  - `public sealed interface Party permits Issuer, Counterpart {}`
  - `public record Issuer(String vatNumber, CountryCode country, Integer branch, String name, Address address, String documentIdNo, String supplyAccountNo, CountryCode countryDocumentId) implements Party {}`
  - `public record Counterpart(...same components...) implements Party {}`

- [ ] **Step 1: Write the failing test**

```java
@Test void issuerAndCounterpartDeclareIdenticalComponents() {
    assertArrayEquals(names(Issuer.class), names(Counterpart.class));
    assertArrayEquals(types(Issuer.class), types(Counterpart.class));
}
@Test void componentNamesMatchXsdOrder() {
    assertArrayEquals(
        new String[]{"vatNumber","country","branch","name","address",
                     "documentIdNo","supplyAccountNo","countryDocumentId"},
        names(Issuer.class));
}
@Test void isSealedAndPermitsBoth() {
    assertTrue(Party.class.isSealed());
    assertTrue(java.util.Arrays.asList(Party.class.getPermittedSubclasses())
        .containsAll(java.util.List.of(Issuer.class, Counterpart.class)));
}
@Test void permitsNullOptionals() {
    var p = new Issuer(null, null, null, null, null, null, null, null);
    assertDoesNotThrow(p::hashCode);
}
```

Helpers `names(Class)` / `types(Class)` map `getRecordComponents()`.

- [ ] **Step 2: Run test to verify it fails** — `mvn -q -Dtest=PartyTest test` → compilation failure.

- [ ] **Step 3: Implement the three types** as specified. No annotations.

- [ ] **Step 4: Run test to verify it passes** — `mvn -q -Dtest=PartyTest test` → PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add Party hierarchy with Issuer and Counterpart
```

---

### Task 5: `InvoiceHeader`

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/InvoiceHeader.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/InvoiceHeaderTest.java`

**Interfaces:**
- Produces: `public record InvoiceHeader(String series, String aa, LocalDate issueDate, InvoiceType invoiceType, Boolean vatPaymentSuspension, CurrencyCode currency, BigDecimal exchangeRate, List<Long> correlatedInvoices, Boolean selfPricing, LocalDate dispatchDate, LocalTime dispatchTime, String vehicleNumber, Boolean fuelInvoice, Boolean isDeliveryNote, String otherMovePurposeTitle, Boolean thirdPartyCollection, List<Long> multipleConnectedMarks, String tableAA, Boolean totalCancelDeliveryOrders, Boolean reverseDeliveryNote, Boolean toWeigh, String otherReceivingNotePurposeTitle, Boolean nonObligatedRecipient, Boolean withoutDigitalTransportTracking)`

- [ ] **Step 1: Write the failing test**

```java
@Test void componentNamesMatchXsdOrder() {
    assertArrayEquals(new String[]{
        "series","aa","issueDate","invoiceType","vatPaymentSuspension","currency",
        "exchangeRate","correlatedInvoices","selfPricing","dispatchDate","dispatchTime",
        "vehicleNumber","fuelInvoice","isDeliveryNote","otherMovePurposeTitle",
        "thirdPartyCollection","multipleConnectedMarks","tableAA",
        "totalCancelDeliveryOrders","reverseDeliveryNote","toWeigh",
        "otherReceivingNotePurposeTitle","nonObligatedRecipient",
        "withoutDigitalTransportTracking"}, names(InvoiceHeader.class));
}
@Test void defensivelyCopiesLists() {
    var marks = new ArrayList<Long>(); marks.add(1L);
    var h = new InvoiceHeader("A", "1", LocalDate.of(2026,10,19), InvoiceType.SALE_INVOICE,
        null, CurrencyCode.EUR, new BigDecimal("1.00"), List.of(), null, null, null,
        null, null, null, null, null, marks, null, null, null, null, null, null, null);
    marks.add(2L);
    assertEquals(List.of(1L), h.multipleConnectedMarks());
    assertThrows(UnsupportedOperationException.class, () -> h.multipleConnectedMarks().add(3L));
}
@Test void permitsAllNulls() { assertDoesNotThrow(() -> new InvoiceHeader(
    null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
    null,null,null,null,null,null,null,null,null).hashCode()); }
```

- [ ] **Step 2: Run test to verify it fails** — compilation failure.

- [ ] **Step 3: Implement `InvoiceHeader`** with the 24 components in the exact order above and a compact constructor:

```java
public InvoiceHeader {
    correlatedInvoices = correlatedInvoices == null ? null : List.copyOf(correlatedInvoices);
    multipleConnectedMarks = multipleConnectedMarks == null ? null : List.copyOf(multipleConnectedMarks);
}
```

- [ ] **Step 4: Run test to verify it passes** — PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add InvoiceHeader record

Covers the in-scope header fields; movement and delivery-purpose
enums land in a later phase.
```

---

### Task 6: `InvoiceDetails`

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/InvoiceDetails.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/InvoiceDetailsTest.java`

**Interfaces:**
- Produces: `public record InvoiceDetails(Integer lineNumber, String TaricNo, String itemCode, String itemDescr, BigDecimal quantity, BigDecimal netValue, VatCategory vatCategory, BigDecimal vatAmount, VatExemptionCategory vatExemptionCategory, Boolean discountOption, BigDecimal withheldAmount, BigDecimal stampDutyAmount, BigDecimal feesAmount, BigDecimal otherTaxesAmount, BigDecimal deductionsAmount, String lineComments, BigDecimal quantity15, Integer otherMeasurementUnitQuantity, String otherMeasurementUnitTitle, Boolean notVAT195, String otherMovePurposeLineTitle)`

- [ ] **Step 1: Write the failing test**

```java
@Test void componentNamesMatchXsdOrder() {
    assertArrayEquals(new String[]{
        "lineNumber","TaricNo","itemCode","itemDescr","quantity","netValue",
        "vatCategory","vatAmount","vatExemptionCategory","discountOption",
        "withheldAmount","stampDutyAmount","feesAmount","otherTaxesAmount",
        "deductionsAmount","lineComments","quantity15",
        "otherMeasurementUnitQuantity","otherMeasurementUnitTitle",
        "notVAT195","otherMovePurposeLineTitle"}, names(InvoiceDetails.class));
}
@Test void preservesTaricNoCapitalisation() {
    assertEquals("TaricNo",
        InvoiceDetails.class.getRecordComponents()[1].getName());
}
@Test void permitsAllNulls() { assertDoesNotThrow(() -> new InvoiceDetails(
    null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
    null,null,null,null,null,null).hashCode()); }
```

- [ ] **Step 2: Run test to verify it fails** — compilation failure.

- [ ] **Step 3: Implement `InvoiceDetails`** with the 21 components in the exact order above.

- [ ] **Step 4: Run test to verify it passes** — PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add InvoiceDetails record
```

---

### Task 7: `InvoiceSummary`

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/InvoiceSummary.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/InvoiceSummaryTest.java`

**Interfaces:**
- Produces: `public record InvoiceSummary(BigDecimal totalNetValue, BigDecimal totalVatAmount, BigDecimal totalWithheldAmount, BigDecimal totalFeesAmount, BigDecimal totalStampDutyAmount, BigDecimal totalOtherTaxesAmount, BigDecimal totalDeductionsAmount, BigDecimal totalGrossValue)`

- [ ] **Step 1: Write the failing test**

```java
@Test void componentNamesMatchXsdOrder() {
    assertArrayEquals(new String[]{
        "totalNetValue","totalVatAmount","totalWithheldAmount","totalFeesAmount",
        "totalStampDutyAmount","totalOtherTaxesAmount","totalDeductionsAmount",
        "totalGrossValue"}, names(InvoiceSummary.class));
}
@Test void preservesBigDecimalScale() {
    var a = new InvoiceSummary(new BigDecimal("1.0"), null, null, null, null, null, null, null);
    var b = new InvoiceSummary(new BigDecimal("1.00"), null, null, null, null, null, null, null);
    assertEquals(0, a.totalNetValue().compareTo(b.totalNetValue()));
    assertNotEquals(a, b); // records use BigDecimal.equals, which is scale-sensitive
}
```

- [ ] **Step 2: Run test to verify it fails** — compilation failure.

- [ ] **Step 3: Implement `InvoiceSummary`** with the 8 components in order. Do **not** normalize scale.

- [ ] **Step 4: Run test to verify it passes** — PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add InvoiceSummary record

BigDecimal scale is preserved; equality is therefore scale-sensitive.
```

---

### Task 8: `PaymentMethodDetail` and `PaymentMethods`

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/PaymentMethodDetail.java`
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/PaymentMethods.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/PaymentMethodsTest.java`

**Interfaces:**
- Produces:
  - `public record PaymentMethodDetail(PaymentMethodType type, BigDecimal amount, String paymentMethodInfo, BigDecimal tipAmount, String transactionId, String tid) {}`
  - `public record PaymentMethods(List<PaymentMethodDetail> paymentMethodDetails) {}` with compact constructor `List.copyOf`.

- [ ] **Step 1: Write the failing test**

```java
@Test void detailComponentNamesMatchXsdOrder() {
    assertArrayEquals(new String[]{
        "type","amount","paymentMethodInfo","tipAmount","transactionId","tid"},
        names(PaymentMethodDetail.class));
}
@Test void wrapperUsesSingularElementName() {
    assertArrayEquals(new String[]{"paymentMethodDetails"}, names(PaymentMethods.class));
}
@Test void wrapperDefensivelyCopies() {
    var list = new ArrayList<>(List.of(new PaymentMethodDetail(
        PaymentMethodType.CASH, new BigDecimal("10.00"), null, null, null, null)));
    var w = new PaymentMethods(list);
    list.clear();
    assertEquals(1, w.paymentMethodDetails().size());
    assertThrows(UnsupportedOperationException.class,
        () -> w.paymentMethodDetails().clear());
}
```

- [ ] **Step 2: Run test to verify it fails** — compilation failure.

- [ ] **Step 3: Implement both records.**

- [ ] **Step 4: Run test to verify it passes** — PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add PaymentMethodDetail and PaymentMethods wrapper
```

---

### Task 9: `AadeBookInvoice`

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/AadeBookInvoice.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/AadeBookInvoiceTest.java`

**Interfaces:**
- Produces: `public record AadeBookInvoice(String uid, Long mark, Long cancelledByMark, String authenticationCode, Integer transmissionFailure, Issuer issuer, Counterpart counterpart, InvoiceHeader invoiceHeader, PaymentMethods paymentMethods, List<InvoiceDetails> invoiceDetails, InvoiceSummary invoiceSummary, String qrCodeUrl, String downloadingInvoiceUrl)`

- [ ] **Step 1: Write the failing test**

```java
@Test void componentNamesMatchXsdOrder() {
    assertArrayEquals(new String[]{
        "uid","mark","cancelledByMark","authenticationCode","transmissionFailure",
        "issuer","counterpart","invoiceHeader","paymentMethods","invoiceDetails",
        "invoiceSummary","qrCodeUrl","downloadingInvoiceUrl"}, names(AadeBookInvoice.class));
}
@Test void defensivelyCopiesInvoiceDetails() {
    var rows = new ArrayList<InvoiceDetails>();
    var inv = new AadeBookInvoice(null, null, null, null, null, null, null,
        null, null, rows, null, null, null);
    rows.add(null);
    assertEquals(0, inv.invoiceDetails().size());
}
@Test void permitsAllNulls() { assertDoesNotThrow(() -> new AadeBookInvoice(
    null,null,null,null,null,null,null,null,null,null,null,null,null).hashCode()); }
```

- [ ] **Step 2: Run test to verify it fails** — compilation failure.

- [ ] **Step 3: Implement `AadeBookInvoice`** with the 13 components in order and `List.copyOf` guard on `invoiceDetails`.

- [ ] **Step 4: Run test to verify it passes** — PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add AadeBookInvoice record
```

---

### Task 10: `InvoicesDoc` and full-graph test

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/InvoicesDoc.java`
- Test: `src/test/java/io/github/marinosagap/aade/mydata/model/InvoicesDocTest.java`

**Interfaces:**
- Produces: `public record InvoicesDoc(List<AadeBookInvoice> invoice) {}` with `List.copyOf`.
- Consumes: every type from Tasks 1–9.

- [ ] **Step 1: Write the failing test**

```java
@Test void rootComponentIsSingularInvoice() {
    assertArrayEquals(new String[]{"invoice"}, names(InvoicesDoc.class));
}
@Test void buildsAndComparesAFullGraph() {
    var address = new Address("Ermou", "1", "10563", "Athens");
    var issuer = new Issuer("123456789", CountryCode.GR, 0, "Seller", address,
        null, null, null);
    var counterpart = new Counterpart("987654321", CountryCode.GR, 0, "Buyer",
        address, null, null, null);
    var header = new InvoiceHeader("A", "1", LocalDate.of(2026,10,19),
        InvoiceType.SALE_INVOICE, false, CurrencyCode.EUR, null, List.of(),
        null, null, null, null, null, false, null, null, null, null, null,
        null, null, null, null, null);
    var row = new InvoiceDetails(1, null, null, "Widget", new BigDecimal("1"),
        new BigDecimal("100.00"), VatCategory.STANDARD_24, new BigDecimal("24.00"),
        null, null, null, null, null, null, null, null, null, null, null, null, null);
    var summary = new InvoiceSummary(new BigDecimal("100.00"),
        new BigDecimal("24.00"), null, null, null, null, null,
        new BigDecimal("124.00"));
    var invoice = new AadeBookInvoice(null, null, null, null, null, issuer,
        counterpart, header, new PaymentMethods(List.of(
            new PaymentMethodDetail(PaymentMethodType.CASH,
                new BigDecimal("124.00"), null, null, null, null))),
        List.of(row), summary, null, null);
    var doc = new InvoicesDoc(List.of(invoice));

    assertEquals(invoice, doc.invoice().getFirst());
    assertEquals(1, doc.invoice().size());
}
@Test void defensivelyCopiesRootList() {
    var list = new ArrayList<AadeBookInvoice>();
    var doc = new InvoicesDoc(list);
    list.add(null);
    assertEquals(0, doc.invoice().size());
}
```

- [ ] **Step 2: Run test to verify it fails** — compilation failure.

- [ ] **Step 3: Implement `InvoicesDoc`.**

- [ ] **Step 4: Run test to verify it passes** — PASS.

- [ ] **Step 5: Propose commit message** (do not run `git commit`)

```
feat(model): add InvoicesDoc root wrapper and full-graph test
```

---

### Task 11: Final verification

**Files:**
- Modify: none (verification only).

- [ ] **Step 1: Run the full build on JDK 25**

Run: `mvn -B -ntp verify`
Expected: `BUILD SUCCESS`; all tests pass.

- [ ] **Step 2: Prove there are no runtime dependencies and no Jackson**

Run:
```bash
mvn -q dependency:list -DincludeScope=runtime
grep -ri jackson src/main/java
```
Expected: no runtime dependencies listed; `grep` finds nothing.

- [ ] **Step 3: Prove every record component list matches the spec**

Run: `mvn -q test`
Expected: all parity tests (Tasks 3–10) pass.

- [ ] **Step 4: Propose commit message** (do not run `git commit`)

```
chore: verify Phase 2 domain model
```

---

## Self-Review

- **Spec coverage:** §7 enums → Tasks 1–2. §8.1 Address → 3. §8.2 Party → 4. §8.3 Header → 5. §8.4 Details → 6. §8.5 Summary → 7. §8.6–8.7 Payment → 8. §8.8 Invoice → 9. §8.9 Doc → 10. §10 tests distributed across tasks; §10.5 full-graph → 10. §11 acceptance → 11.
- **Step scan:** each step names one file/signature/test; no "handle edge cases" placeholders.
- **Type consistency:** component names/types in the `Interfaces` blocks match the spec tables exactly; `TaricNo` capitalisation preserved.
- **Review Focus mapped:** nulls → Tasks 3,4,5,6,9; BigDecimal scale → Task 7; unknown codes → Tasks 1–2; list leakage → Tasks 5,8,9,10; name drift → Tasks 3–10 parity tests.
