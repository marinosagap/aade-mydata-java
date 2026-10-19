# Phase 2 — Core Domain Models: Design Spec

**Date:** 2026-10-19
**Status:** Awaiting maintainer review
**Scope:** Domain model types only (records + enums). No HTTP, no serialization, no client.

---

## 1. Summary

Phase 2 introduces the myDATA domain model as immutable Java records and enums,
plus the small enums those fields require. It is a pure data layer: annotation-free,
zero runtime dependencies, and structured so that a later hand-written StAX
layer (Phase 4) can serialize it with exact XSD fidelity.

The model follows `firebed/aade-mydata` (AADE schema **v2.0.2**) for *wire
fidelity* — element names, ordering, and enum codes — while deliberately
deviating on some public type names for clarity (see §5).

---

## 2. Goals

- Immutable, `record`-based model types for the core invoice graph.
- Exact parity with AADE `InvoicesDoc-v2.0.2.xsd` element names and order.
- Zero runtime dependencies (JDK only).
- Enum codes identical to AADE, with readable Java constant names.
- Defensive immutability for collection components.
- Full Javadoc, including the official AADE Greek descriptions.

## 3. Non-goals (deferred)

- XML serialization / deserialization (Phase 4).
- Schema validation helper.
- Unknown-field retention (`HasExtraFields` equivalent).
- Income/expense classifications, taxes totals, transport, digital goods,
  packaging, delivery lifecycle, provider signatures, ECR tokens.
- HTTP transport, authentication, client configuration (Phase 3).
- Builder APIs (records are constructed directly or via constructors).

---

## 4. Constraints

| Constraint | Value |
|---|---|
| Java | 25 (LTS) |
| Runtime dependencies | **none** (JDK only) |
| Test dependency | JUnit Jupiter 6.1.3 |
| XML namespace (Phase 4) | `http://www.aade.gr/myDATA/invoice/v1.0` |
| Schema version | AADE myDATA v2.0.2 |
| Package root | `io.github.marinosagap.aade.mydata` |

---

## 5. Naming policy and deviations from firebed

### 5.1 Deliberate deviations

| firebed | This library | Reason |
|---|---|---|
| `Invoice` | `AadeBookInvoice` | Matches the XSD `AadeBookInvoiceType`; avoids the generic name `Invoice` |
| `PaymentMethod` (enum) | `PaymentMethodType` | Disambiguates it from `PaymentMethodDetail` |
| `VatExemption` (enum) | `VatExemptionCategory` | Matches the field/element name `vatExemptionCategory` |
| `TYPE_1_1`, `VAT_1`, `METHOD_1` | readable names (`SALE_INVOICE`, `STANDARD_24`, `CASH`) | Public API readability; the AADE code is preserved on every constant |
| `Type` / `TypeArray` base classes | none | Records cannot extend; wrappers become list-holding records |
| `float` amounts | `BigDecimal` | Financial correctness |
| `string` dates | `LocalDate` / `LocalTime` | Type safety; no timezone exists on the wire |

### 5.2 Field names are XML element names

Because serialization will be hand-written with no annotations, **a record
component's name is the XML element name**. This forces some non-idiomatic Java
identifiers, accepted deliberately:

`TaricNo` (capital T), `uid`, `aa`, `mark`, `quantity15`, `notVAT195`.

> Record **class** names never appear in XML. Only component names and wrapper
> components do. Renaming `Invoice` → `AadeBookInvoice` does not affect the wire.

### 5.3 Naming rule going forward

Component names must match the XSD element name exactly. If a future field
needs a Java-idiomatic name that differs, that is a deliberate, documented
exception — not a silent one.

---

## 6. Package layout

```
io.github.marinosagap.aade.mydata.model
├── Address
├── Party                (sealed interface)
├── Issuer               (record, implements Party)
├── Counterpart          (record, implements Party)
├── InvoiceHeader
├── InvoiceDetails
├── InvoiceSummary
├── PaymentMethodDetail
├── PaymentMethods       (wrapper record)
├── AadeBookInvoice
├── InvoicesDoc          (root wrapper record)
└── enums
    ├── InvoiceType
    ├── VatCategory
    ├── PaymentMethodType
    ├── VatExemptionCategory
    ├── CountryCode
    └── CurrencyCode
```

---

## 7. Enums

Every enum has a `code()` accessor returning the AADE wire value and a static
`fromCode(...)` lookup that throws `IllegalArgumentException` for unknown codes.
Each constant carries the official AADE description in Javadoc.

### 7.1 `InvoiceType` — `String code`

| Code | Constant |
|---|---|
| 1.1 | `SALE_INVOICE` |
| 1.2 | `SALE_INTRA_EU` |
| 1.3 | `SALE_THIRD_COUNTRY` |
| 1.4 | `SALE_ON_BEHALF_OF_THIRD_PARTY` |
| 1.5 | `SALE_THIRD_PARTY_SETTLEMENT` |
| 1.6 | `SALE_SUPPLEMENTARY` |
| 2.1 | `SERVICE_INVOICE` |
| 2.2 | `SERVICE_INTRA_EU` |
| 2.3 | `SERVICE_THIRD_COUNTRY` |
| 2.4 | `SERVICE_SUPPLEMENTARY` |
| 3.1 | `TITLE_OF_ACQUISITION` |
| 3.2 | `TITLE_OF_ACQUISITION_REFUSED` |
| 4 | `CODE_4` (undocumented in AADE's current list) |
| 5.1 | `CREDIT_NOTE_LINKED` |
| 5.2 | `CREDIT_NOTE_UNLINKED` |
| 6.1 | `SELF_DELIVERY` |
| 6.2 | `SELF_USE` |
| 7.1 | `CONTRACT_INCOME` |
| 8.1 | `RENT_INCOME` |
| 8.2 | `CLIMATE_RESILIENCE_FEE` |
| 8.4 | `POS_RECEIPT` |
| 8.5 | `POS_REFUND_RECEIPT` |
| 8.6 | `RESTAURANT_ORDER` |
| 9.1 | `DELIVERY_NOTE_LINKED` |
| 9.2 | `DELIVERY_NOTE_CONSOLIDATED` |
| 9.3 | `DELIVERY_NOTE_UNLINKED` |
| 10.1 | `QUANTITY_RECEIPT_LINKED` |
| 10.2 | `QUANTITY_RECEIPT_UNLINKED` |
| 11.1 | `RETAIL_RECEIPT` |
| 11.2 | `RETAIL_SERVICE_RECEIPT` |
| 11.3 | `SIMPLIFIED_INVOICE` |
| 11.4 | `RETAIL_CREDIT_NOTE` |
| 11.5 | `RETAIL_ON_BEHALF_OF_THIRD_PARTY` |
| 12 | `CODE_12` (undocumented in AADE's current list) |
| 13.1 | `EXPENSE_RETAIL_PURCHASES` |
| 13.2 | `EXPENSE_RETAIL_SERVICES` |
| 13.3 | `EXPENSE_COMMON_CHARGES` |
| 13.4 | `EXPENSE_SUBSCRIPTIONS` |
| 13.30 | `EXPENSE_SELF_ISSUED_DYNAMIC` |
| 13.31 | `EXPENSE_RETAIL_CREDIT_NOTE` |
| 14.1 | `EXPENSE_INTRA_EU_ACQUISITION` |
| 14.2 | `EXPENSE_THIRD_COUNTRY_ACQUISITION` |
| 14.3 | `EXPENSE_INTRA_EU_SERVICES` |
| 14.4 | `EXPENSE_THIRD_COUNTRY_SERVICES` |
| 14.5 | `EXPENSE_SOCIAL_SECURITY` |
| 14.30 | `EXPENSE_SELF_ISSUED_DYNAMIC_FOREIGN` |
| 14.31 | `EXPENSE_CREDIT_NOTE` |
| 15.1 | `CONTRACT_EXPENSE` |
| 16.1 | `RENT_EXPENSE` |
| 17.1 | `PAYROLL` |
| 17.2 | `DEPRECIATION` |
| 17.3 | `INCOME_ADJUSTMENT_ACCOUNTING` |
| 17.4 | `INCOME_ADJUSTMENT_TAX` |
| 17.5 | `EXPENSE_ADJUSTMENT_ACCOUNTING` |
| 17.6 | `EXPENSE_ADJUSTMENT_TAX` |

### 7.2 `VatCategory` — `int code`

| Code | Constant | Meaning |
|---|---|---|
| 1 | `STANDARD_24` | 24% |
| 2 | `REDUCED_13` | 13% |
| 3 | `REDUCED_6` | 6% |
| 4 | `REDUCED_17` | 17% |
| 5 | `REDUCED_9` | 9% |
| 6 | `REDUCED_4` | 4% |
| 7 | `ZERO` | 0%, no VAT |
| 8 | `NO_VAT_ENTRIES` | payroll, depreciation |
| 9 | `REDUCED_3_ART_31` | 3% (art. 31, n. 5057/2023) |
| 10 | `REDUCED_4_ART_31` | 4% (art. 31, n. 5057/2023) |

### 7.3 `PaymentMethodType` — `int code`

| Code | Constant |
|---|---|
| 1 | `DOMESTIC_BANK_ACCOUNT` |
| 2 | `FOREIGN_BANK_ACCOUNT` |
| 3 | `CASH` |
| 4 | `CHEQUE` |
| 5 | `ON_CREDIT` |
| 6 | `WEB_BANKING` |
| 7 | `POS` |
| 8 | `IRIS` |

### 7.4 `VatExemptionCategory` — `int code`

| Code | Constant |
|---|---|
| 1 | `ARTICLE_2_3` |
| 2 | `ARTICLE_5` |
| 3 | `ARTICLE_17` |
| 4 | `ARTICLE_18` |
| 5 | `ARTICLE_21` |
| 6 | `ARTICLE_24` |
| 7 | `ARTICLE_27` |
| 8 | `ARTICLE_29` |
| 9 | `ARTICLE_30` |
| 10 | `ARTICLE_31` |
| 11 | `ARTICLE_32` |
| 12 | `ARTICLE_32_SEA_VESSELS` |
| 13 | `ARTICLE_32_1_C_SEA_VESSELS` |
| 14 | `ARTICLE_33` |
| 15 | `ARTICLE_44` |
| 16 | `ARTICLE_45` |
| 17 | `ARTICLE_47` |
| 18 | `ARTICLE_48` |
| 19 | `ARTICLE_54` |
| 20 | `VAT_INCLUDED_ARTICLE_50` |
| 21 | `VAT_INCLUDED_ARTICLE_51` |
| 22 | `VAT_INCLUDED_ARTICLE_52` |
| 23 | `VAT_INCLUDED_ARTICLE_53` |
| 24 | `ARTICLE_8` |
| 25 | `POL_1029_1995` |
| 26 | `POL_1167_2015` |
| 27 | `OTHER_EXEMPTIONS` |
| 28 | `ARTICLE_29B_TAX_FREE` |
| 29 | `ARTICLE_56_OSS_NON_EU` |
| 30 | `ARTICLE_57_OSS_EU` |
| 31 | `ARTICLE_58_IOSS` |

### 7.5 `CountryCode` — `String code`

All 247 ISO 3166-1 alpha-2 codes from firebed's `CountryCode`, one constant per
code (constant name equals the code, e.g. `GR`, `CY`, `DE`).

### 7.6 `CurrencyCode` — `String code`

All 166 ISO 4217 codes from firebed's `CurrencyCode` (e.g. `EUR`, `USD`, `GBP`).

---

## 8. Records

All amount fields are `BigDecimal`; all dates are `LocalDate`; all times are
`LocalTime`. Optional fields are boxed types / nullable references. Records with
`List` components use a compact constructor with `List.copyOf(...)` for
defensive immutability.

### 8.1 `Address`

| Component | Type |
|---|---|
| `street` | `String` |
| `number` | `String` |
| `postalCode` | `String` |
| `city` | `String` |

### 8.2 `Party` / `Issuer` / `Counterpart`

```java
public sealed interface Party permits Issuer, Counterpart {}
```

`Issuer` and `Counterpart` are records with the same eight components:

| Component | Type |
|---|---|
| `vatNumber` | `String` |
| `country` | `CountryCode` |
| `branch` | `Integer` |
| `name` | `String` |
| `address` | `Address` |
| `documentIdNo` | `String` |
| `supplyAccountNo` | `String` |
| `countryDocumentId` | `CountryCode` |

> The duplication is intentional: it preserves firebed's distinction between
> issuer and counterpart, prevents swapping them, and keeps the wire shape
> identical. A test asserts the two component lists stay identical.

### 8.3 `InvoiceHeader` (24 of 31 components in scope)

| # | Component | Type |
|---|---|---|
| 1 | `series` | `String` |
| 2 | `aa` | `String` |
| 3 | `issueDate` | `LocalDate` |
| 4 | `invoiceType` | `InvoiceType` |
| 5 | `vatPaymentSuspension` | `Boolean` |
| 6 | `currency` | `CurrencyCode` |
| 7 | `exchangeRate` | `BigDecimal` |
| 8 | `correlatedInvoices` | `List<Long>` |
| 9 | `selfPricing` | `Boolean` |
| 10 | `dispatchDate` | `LocalDate` |
| 11 | `dispatchTime` | `LocalTime` |
| 12 | `vehicleNumber` | `String` |
| 13 | `fuelInvoice` | `Boolean` |
| 14 | `isDeliveryNote` | `Boolean` |
| 15 | `otherMovePurposeTitle` | `String` |
| 16 | `thirdPartyCollection` | `Boolean` |
| 17 | `multipleConnectedMarks` | `List<Long>` |
| 18 | `tableAA` | `String` |
| 19 | `totalCancelDeliveryOrders` | `Boolean` |
| 20 | `reverseDeliveryNote` | `Boolean` |
| 21 | `toWeigh` | `Boolean` |
| 22 | `otherReceivingNotePurposeTitle` | `String` |
| 23 | `nonObligatedRecipient` | `Boolean` |
| 24 | `withoutDigitalTransportTracking` | `Boolean` |

Deferred: `movePurpose`, `specialInvoiceCategory`, `invoiceVariationType`,
`otherCorrelatedEntities`, `otherDeliveryNoteHeader`,
`reverseDeliveryNotePurpose`, `receivingNotePurpose`.

> `issueTime` exists as a getter in firebed but is **not** part of
> `InvoiceHeaderType` in the XSD and is omitted.

### 8.4 `InvoiceDetails` (21 of 33 components in scope)

| # | Component | Type |
|---|---|---|
| 1 | `lineNumber` | `Integer` |
| 2 | `TaricNo` | `String` |
| 3 | `itemCode` | `String` |
| 4 | `itemDescr` | `String` |
| 5 | `quantity` | `BigDecimal` |
| 6 | `netValue` | `BigDecimal` |
| 7 | `vatCategory` | `VatCategory` |
| 8 | `vatAmount` | `BigDecimal` |
| 9 | `vatExemptionCategory` | `VatExemptionCategory` |
| 10 | `discountOption` | `Boolean` |
| 11 | `withheldAmount` | `BigDecimal` |
| 12 | `stampDutyAmount` | `BigDecimal` |
| 13 | `feesAmount` | `BigDecimal` |
| 14 | `otherTaxesAmount` | `BigDecimal` |
| 15 | `deductionsAmount` | `BigDecimal` |
| 16 | `lineComments` | `String` |
| 17 | `quantity15` | `BigDecimal` |
| 18 | `otherMeasurementUnitQuantity` | `Integer` |
| 19 | `otherMeasurementUnitTitle` | `String` |
| 20 | `notVAT195` | `Boolean` |
| 21 | `otherMovePurposeLineTitle` | `String` |

Deferred: `recType`, `fuelCode`, `measurementUnit`, `invoiceDetailType`,
`dienergia`, `withheldPercentCategory`, `stampDutyPercentCategory`,
`feesPercentCategory`, `otherTaxesPercentCategory`, `incomeClassification`,
`expensesClassification`, `movePurposeLine`.

> firebed also exposes `discountType` / `discountValue`, which are **not** in
> `expectedOrder` (not serialized). Omitted.

### 8.5 `InvoiceSummary` (8 components)

| Component | Type |
|---|---|
| `totalNetValue` | `BigDecimal` |
| `totalVatAmount` | `BigDecimal` |
| `totalWithheldAmount` | `BigDecimal` |
| `totalFeesAmount` | `BigDecimal` |
| `totalStampDutyAmount` | `BigDecimal` |
| `totalOtherTaxesAmount` | `BigDecimal` |
| `totalDeductionsAmount` | `BigDecimal` |
| `totalGrossValue` | `BigDecimal` |

Deferred: `incomeClassification`, `expensesClassification`.

### 8.6 `PaymentMethodDetail` (6 of 8 components in scope)

| Component | Type |
|---|---|
| `type` | `PaymentMethodType` |
| `amount` | `BigDecimal` |
| `paymentMethodInfo` | `String` |
| `tipAmount` | `BigDecimal` |
| `transactionId` | `String` |
| `tid` | `String` |

Deferred: `ProvidersSignature`, `ECRToken`.

### 8.7 `PaymentMethods` (wrapper)

```java
record PaymentMethods(List<PaymentMethodDetail> paymentMethodDetails) {}
```

### 8.8 `AadeBookInvoice` (13 of 17 components in scope)

| # | Component | Type |
|---|---|---|
| 1 | `uid` | `String` |
| 2 | `mark` | `Long` |
| 3 | `cancelledByMark` | `Long` |
| 4 | `authenticationCode` | `String` |
| 5 | `transmissionFailure` | `Integer` |
| 6 | `issuer` | `Issuer` |
| 7 | `counterpart` | `Counterpart` |
| 8 | `invoiceHeader` | `InvoiceHeader` |
| 9 | `paymentMethods` | `PaymentMethods` |
| 10 | `invoiceDetails` | `List<InvoiceDetails>` |
| 11 | `invoiceSummary` | `InvoiceSummary` |
| 12 | `qrCodeUrl` | `String` |
| 13 | `downloadingInvoiceUrl` | `String` |

Deferred: `taxesTotals`, `packingsDeclarations`, `invoiceDeliveryStatus`,
`deliveryLifecycle`.

> `transmissionFailure` is modelled as `Integer` (a raw AADE code) until its
> enum is introduced.

### 8.9 `InvoicesDoc` (root)

```java
record InvoicesDoc(List<AadeBookInvoice> invoice) {}
```

`invoice` is singular because it is the repeated XML element name.

---

## 9. Serialization strategy (Phase 4 — design only)

- Hand-written **StAX** (`javax.xml.stream`) writer and reader. No Jackson.
- Root element `<InvoicesDoc xmlns="http://www.aade.gr/myDATA/invoice/v1.0">`.
- Reflective writer: `Class.getRecordComponents()` yields components in
  declaration order, which is already the XSD order.
  - `null` → element omitted.
  - `List<T>` → repeated element named after the component.
  - nested record → nested element.
  - `BigDecimal` → `toPlainString()` (never scientific notation).
  - `LocalDate` → `yyyy-MM-dd`; `LocalTime` → `HH:mm:ss`.
  - enum → `code()`; `Boolean` → `true` / `false`.
- Reader: StAX parse into records; unknown enum codes are a known risk to
  resolve in Phase 4.
- A **golden-file test validates generated XML against the vendored
  `InvoicesDoc-v2.0.2.xsd`** using `javax.xml.validation` (JDK only).

**Why this beats Jackson here:** zero dependencies, exact control of the
default namespace (no `ns0:` prefix risk), and no annotations on the model.

---

## 10. Testing (Phase 2)

1. **Enum code parity** — every constant's `code()` equals its AADE value, and
   `fromCode()` round-trips. Counts asserted: 55 / 10 / 8 / 31 / 247 / 166.
2. **Component-name parity** — reflection test asserting each record's component
   names and order equal a checked-in expected list derived from the XSD.
3. **Issuer/Counterpart symmetry** — both records declare identical components.
4. **Defensive immutability** — mutating a source list after construction does
   not affect the record; `List.copyOf` behaviour verified.
5. **Construction/equality** — a fully populated `InvoicesDoc` builds and
   compares by value.

XSD golden-file validation lands in Phase 4, not here.

---

## 11. Acceptance criteria

- [ ] All 6 enums compile with `code()` / `fromCode()` and full Javadoc.
- [ ] All 11 model types exist in the agreed packages as records (or sealed
      interface + records).
- [ ] Record component order matches the XSD element order for every in-scope
      field.
- [ ] `mvn verify` passes on JDK 25 with zero runtime dependencies.
- [ ] No Jackson import anywhere in `src/main`.
- [ ] Tests in §10 pass.

---

## 12. Known risks

| Risk | Mitigation |
|---|---|
| Unknown enum codes returned by AADE break parsing | Resolve in Phase 4 (raw-value fallback or lenient mapping) |
| `BigDecimal` scale inconsistencies in output | Writer normalizes with `toPlainString`; document that scale is caller-controlled |
| Component-name = element-name rule makes future renames breaking | Explicitly documented; parity test guards it |
| Codes 4 and 12 are undocumented | Named `CODE_4` / `CODE_12` with explanatory Javadoc |
| `CountryCode` enum rejects a future/non-ISO value | Same Phase 4 fallback decision |
