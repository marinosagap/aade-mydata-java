# Phase 3 — ERP-Core Model Completeness: Design Spec

**Date:** 2026-10-19
**Status:** Awaiting maintainer review
**Scope:** Complete the domain model for the ERP core myDATA documents (records + enums).
No HTTP, no serialization, no client, no schema validation.

**Supersedes:** the Phase 2 spec note that "HTTP transport, authentication, client
configuration" is Phase 3. That work moves to Phase 5 (see §3 and §17).

---

## 1. Summary

Phase 2 shipped 17 types covering 72 of 99 fields across five core invoice types,
but it deliberately omitted whole document families. A consumer cannot yet express
income/expense classifications, payment-method submission, invoice cancellation,
requested documents, or any server response without falling back to raw XML.

Phase 3 closes that gap for the **ERP core**: every document family an ERP talks to
for invoicing, classification, payment, cancellation and retrieval — plus the
complete response model. Digital-goods-movement (DGM) and statement documents stay
deferred (Phase 3B), because they are a self-contained subsystem with their own
lifecycle, endpoints and enums.

The same rules as Phase 2 apply: immutable records, JDK-only, zero runtime
dependencies, component name = XML element name, and AADE v2.0.2 as the wire truth.

---

## 2. Goals

- Complete the five core invoice types to full `InvoicesDoc-v2.0.2.xsd` coverage,
  minus DGM-only fields (§6).
- Add the ERP-core document families: classifications, payment methods,
  cancellations, requested documents, responses.
- Add every enum the in-scope fields require, with exact AADE codes.
- Keep the public API usable without raw XML for the in-scope flows.
- Publish `docs/coverage.md`: an XSD-type → Java-type → status matrix.

## 3. Non-goals (deferred)

- **Phase 3B (DGM + statements):** `packingsDeclarations`, `invoiceDeliveryStatus`,
  `deliveryLifecycle`, `TransportTypes`, `DeliveryEvent`, `RegisterTransfer`,
  `ConfirmDeliveryOutcome`, `ConfirmDeliveryReturn`, `RejectDeliveryNote`,
  `GenerateGroupQRCode*`, `RequestGroupQRDetails`, `SendStatement`,
  `RequestedStatementDoc`, `RequestedProviderDoc` and their enums.
- **Phase 4:** StAX serialization/deserialization, XSD validation, golden files.
- **Phase 5:** HTTP transport, configuration, authentication, base URLs.
- **Phase 6:** endpoint methods, result types, mapped exceptions, retries.
- **Phase 6/7:** builder APIs and validation helpers. Records keep canonical
  constructors in Phase 3. Rationale: the field set must freeze before builders are
  written, or every builder is regenerated; builders land once serialization has
  proved the fields.

---

## 4. Constraints

| Constraint | Value |
|---|---|
| Java | 25 (LTS) |
| Runtime dependencies | **none** (JDK only) |
| Test dependency | JUnit Jupiter 6.1.3 |
| Schema version | AADE myDATA v2.0.2 |
| Package root | `io.github.marinosagap.aade.mydata` |
| Money | `BigDecimal` |
| Date / time | `LocalDate` / `LocalTime`; `LocalDateTime` for `xs:dateTime` |
| Boolean XML spellings | `true` / `false` (Phase 4) |

Document namespaces (recorded for Phase 4, not used in Phase 3):

| Document | Namespace |
|---|---|
| `InvoicesDoc`, `RequestedDoc`, `RequestedVatInfo`, `RequestedE3Info` | `http://www.aade.gr/myDATA/invoice/v1.0` |
| `IncomeClassificationsDoc` | `https://www.aade.gr/myDATA/incomeClassificaton/v1.0` |
| `ExpensesClassificationsDoc` | `https://www.aade.gr/myDATA/expensesClassificaton/v1.0` |
| `PaymentMethodsDoc` | `https://www.aade.gr/myDATA/paymentMethod/v1.0` |
| `ResponseDoc` | *(none — the response XSD has no target namespace)* |

> The two `...Classificaton` spellings are AADE's own; reproduce them exactly.

---

## 5. Package layout

```
io.github.marinosagap.aade.mydata.model
├── Address, Party, Issuer, Counterpart            (existing)
├── InvoiceHeader, InvoiceDetails, InvoiceSummary  (existing, extended)
├── PaymentMethodDetail, PaymentMethods            (existing, extended)
├── AadeBookInvoice, InvoicesDoc                   (existing, extended)
├── TaxesTotals, TaxTotals                         (new)
├── OtherDeliveryNoteHeader                        (new)
├── Ship                                           (new)
├── CorrelatedEntity                               (new)
├── ProvidersSignature, ECRToken                   (new)
├── PaymentMethodsDoc, InvoicePaymentMethod        (new)
├── CancelledInvoicesDoc, CancelledInvoice         (new)
├── classification/
│   ├── IncomeClassificationsDoc
│   ├── InvoiceIncomeClassification
│   ├── InvoiceIncomeClassificationDetail
│   ├── IncomeClassification
│   ├── ExpensesClassificationsDoc
│   ├── InvoiceExpensesClassification
│   ├── InvoiceExpensesClassificationDetail
│   └── ExpenseClassification
├── request/
│   ├── ContinuationToken
│   ├── RequestedDoc
│   ├── RequestedVatInfo, InvoiceVatDetail
│   └── RequestedE3Info, InvoiceE3Detail
├── response/
│   ├── ResponseDoc, AadeResponse, ResponseStatusCode
│   ├── ResponseErrors, ResponseError
│   ├── ReceptionProviders, ProviderInfo
│   └── ReceptionEmails
└── enums/                                         (existing + new)
```

Invoice, payment and cancellation types stay in `model` next to their Phase 2
siblings. Classification, request and response types are large enough families to
justify subpackages.

---

## 6. Changes to existing Phase 2 types

> Adding components changes the canonical record constructor. Pre-1.0 and no
> external consumers, so this is accepted. Component order always follows the XSD,
> so deferred fields are **inserted**, never appended.

### 6.1 `InvoiceHeader` — 24 → 31 components

Insert `movePurpose` after `vehicleNumber`, and the rest in XSD order:

| # | Component | Type |
|---|---|---|
| 1–12 | *(unchanged from Phase 2)* | |
| 13 | `movePurpose` | `MovePurpose` |
| 14 | `fuelInvoice` | `Boolean` |
| 15 | `specialInvoiceCategory` | `SpecialInvoiceCategory` |
| 16 | `invoiceVariationType` | `InvoiceVariationType` |
| 17 | `otherCorrelatedEntities` | `List<CorrelatedEntity>` |
| 18 | `otherDeliveryNoteHeader` | `OtherDeliveryNoteHeader` |
| 19–25 | *(unchanged: `isDeliveryNote` … `reverseDeliveryNote`)* | |
| 26 | `reverseDeliveryNotePurpose` | `ReverseDeliveryNotePurpose` |
| 27 | `toWeigh` | `Boolean` |
| 28 | `receivingNotePurpose` | `ReceivingNotePurpose` |
| 29 | `otherReceivingNotePurposeTitle` | `String` |
| 30 | `nonObligatedRecipient` | `Boolean` |
| 31 | `withoutDigitalTransportTracking` | `Boolean` |

`movePurpose` is a header field, not a line field; `movePurposeLine` covers the
per-line case (§6.2). Both use the same `MovePurpose` enum.

### 6.2 `InvoiceDetails` — 21 → 33 components

| # | Component | Type |
|---|---|---|
| 1 | `lineNumber` | `Integer` |
| 2 | `recType` | `RecType` |
| 3–5 | `TaricNo`, `itemCode`, `itemDescr` | `String` |
| 6 | `fuelCode` | `FuelCode` |
| 7 | `quantity` | `BigDecimal` |
| 8 | `measurementUnit` | `UnitMeasurement` |
| 9 | `invoiceDetailType` | `InvoiceDetailType` |
| 10–13 | `netValue`, `vatCategory`, `vatAmount`, `vatExemptionCategory` | |
| 14 | `dienergia` | `Ship` |
| 15 | `discountOption` | `Boolean` |
| 16 | `withheldAmount` | `BigDecimal` |
| 17 | `withheldPercentCategory` | `WithheldPercentCategory` |
| 18 | `stampDutyAmount` | `BigDecimal` |
| 19 | `stampDutyPercentCategory` | `StampDutyPercentCategory` |
| 20 | `feesAmount` | `BigDecimal` |
| 21 | `feesPercentCategory` | `FeesPercentCategory` |
| 22 | `otherTaxesPercentCategory` | `OtherTaxesPercentCategory` |
| 23 | `otherTaxesAmount` | `BigDecimal` |
| 24 | `deductionsAmount` | `BigDecimal` |
| 25 | `lineComments` | `String` |
| 26 | `incomeClassification` | `List<IncomeClassification>` |
| 27 | `expensesClassification` | `List<ExpenseClassification>` |
| 28 | `quantity15` | `BigDecimal` |
| 29 | `otherMeasurementUnitQuantity` | `Integer` |
| 30 | `otherMeasurementUnitTitle` | `String` |
| 31 | `notVAT195` | `Boolean` |
| 32 | `movePurposeLine` | `MovePurpose` |
| 33 | `otherMovePurposeLineTitle` | `String` |

`discountType` / `discountValue` are not in the XSD `expectedOrder` and stay out.

### 6.3 `InvoiceSummary` — 8 → 10 components

Add `incomeClassification` (`List<IncomeClassification>`) and
`expensesClassification` (`List<ExpenseClassification>`) after `totalGrossValue`.

### 6.4 `PaymentMethodDetail` — 6 → 8 components

Add `ProvidersSignature` (`ProvidersSignature`) and `ECRToken` (`ECRToken`).
Component names keep the XSD capitalisation because they are the element names.

### 6.5 `AadeBookInvoice` — 13 → 14 in scope

- `transmissionFailure`: `Integer` → `TransmissionFailure` (codes 1–4).
- Insert `taxesTotals` (`TaxesTotals`) **before** `invoiceSummary`.
- Still deferred to Phase 3B: `packingsDeclarations`, `invoiceDeliveryStatus`,
  `deliveryLifecycle`.

### 6.6 Unchanged

`Address`, `Party`, `Issuer`, `Counterpart`, `PaymentMethods`, `InvoicesDoc`.

---

## 7. New invoice-support records

| Record | Components |
|---|---|
| `TaxesTotals` | `List<TaxTotals> taxes` |
| `TaxTotals` | `TaxType taxType`, `Integer taxCategory`, `BigDecimal underlyingValue`, `BigDecimal taxAmount`, `Integer id` |
| `OtherDeliveryNoteHeader` | `Address loadingAddress`, `Address deliveryAddress`, `Integer startShippingBranch`, `Integer completeShippingBranch` |
| `Ship` | `String applicationId`, `LocalDate applicationDate`, `String doy`, `String shipId` |
| `CorrelatedEntity` | `EntityType type`, `Party entityData` |
| `ProvidersSignature` | `String SigningAuthor`, `String Signature`, `String EndToEndReferenceID` |
| `ECRToken` | `String SigningAuthor`, `String SessionNumber` |

Notes:

- `TaxTotals.taxCategory` stays `Integer`: its meaning depends on `taxType`
  (withheld / fees / other taxes / digital transaction fee / deductions tables),
  so no single enum is honest.
  Phase 4 serializes it verbatim; a typed overlay can come later.
- `CorrelatedEntity` is the Java-facing name; the enum that carries its `type`
  keeps the XSD/firebed name `EntityType`. This avoids a record/enum name clash
  while staying wire-exact.
- `ProvidersSignature` / `ECRToken` component names are deliberately capitalised
  to satisfy the component-name = element-name invariant.

---

## 8. Classification models (`model.classification`)

| Record | Components |
|---|---|
| `IncomeClassificationsDoc` | `List<InvoiceIncomeClassification> incomeInvoiceClassification` |
| `InvoiceIncomeClassification` | `Long invoiceMark`, `Long classificationMark`, `String entityVatNumber`, `TransactionMode transactionMode`, `List<InvoiceIncomeClassificationDetail> invoicesIncomeClassificationDetails` |
| `InvoiceIncomeClassificationDetail` | `Integer lineNumber`, `List<IncomeClassification> incomeClassificationDetailData` |
| `IncomeClassification` | `IncomeClassificationType classificationType`, `IncomeClassificationCategory classificationCategory`, `BigDecimal amount`, `Integer id` |
| `ExpensesClassificationsDoc` | `List<InvoiceExpensesClassification> expensesInvoiceClassification` |
| `InvoiceExpensesClassification` | `Long invoiceMark`, `Long classificationMark`, `String entityVatNumber`, `TransactionMode transactionMode`, `List<InvoiceExpensesClassificationDetail> invoicesExpensesClassificationDetails`, `Integer classificationPostMode` |
| `InvoiceExpensesClassificationDetail` | `Integer lineNumber`, `List<ExpenseClassification> expensesClassificationDetailData` |
| `ExpenseClassification` | `ExpenseClassificationType classificationType`, `ExpenseClassificationCategory classificationCategory`, `BigDecimal amount`, `BigDecimal vatAmount`, `VatCategory vatCategory`, `VatExemptionCategory vatExemptionCategory`, `Integer id` |

- `IncomeClassification` / `ExpenseClassification` are shared by invoice lines
  (§6.2), invoice summaries (§6.3) and the standalone classification documents.
- The XSD models `transactionMode` and the classification-detail list as an
  `xs:choice` (one or the other). Both components are nullable and the caller sets
  exactly one; enforcing that is a validation concern (Phase 6), not a record one.
- `classificationMark` is included from the XSD even though firebed's expected
  order omits it; XSD wins.

---

## 9. Payment models (`model`)

| Record | Components |
|---|---|
| `PaymentMethodsDoc` | `List<InvoicePaymentMethod> paymentMethods` |
| `InvoicePaymentMethod` | `Long invoiceMark`, `Long paymentMethodMark`, `String entityVatNumber`, `List<PaymentMethodDetail> paymentMethodDetails` |

`InvoicePaymentMethod` is the per-invoice payment submission; it is distinct from
the enum `PaymentMethodType` (a code 1–8) and from `PaymentMethods` (the Phase 2
in-invoice wrapper).

---

## 10. Cancellation models (`model`)

| Record | Components |
|---|---|
| `CancelledInvoicesDoc` | `List<CancelledInvoice> cancelledInvoice` |
| `CancelledInvoice` | `Long invoiceMark`, `Long cancellationMark`, `LocalDate cancellationDate` |

`CancelledInvoicesDoc` serves both the outbound cancellation request (only
`invoiceMark` set) and the inbound requested-document list (all three set).

---

## 11. Request models (`model.request`)

| Record | Components |
|---|---|
| `ContinuationToken` | `String nextPartitionKey`, `String nextRowKey` |
| `RequestedDoc` | `ContinuationToken continuationToken`, `InvoicesDoc invoicesDoc`, `CancelledInvoicesDoc cancelledInvoicesDoc`, `IncomeClassificationsDoc incomeClassificationsDoc`, `ExpensesClassificationsDoc expensesClassificationsDoc`, `PaymentMethodsDoc paymentMethodsDoc` |
| `RequestedVatInfo` | `ContinuationToken continuationToken`, `List<InvoiceVatDetail> VatInfo` |
| `InvoiceVatDetail` | `String Mark`, `Boolean IsCancelled`, `LocalDateTime IssueDate`, 36 `BigDecimal Vat*` components |
| `RequestedE3Info` | `ContinuationToken continuationToken`, `List<InvoiceE3Detail> E3Info` |
| `InvoiceE3Detail` | `String V_Afm`, `String V_Mark`, `String vBook`, `Boolean IsCancelled`, `LocalDateTime IssueDate`, `String V_Class_Category`, `String V_Class_Type`, `BigDecimal V_Class_Value` |

- `RequestedDoc` reuses the Phase 3 document wrappers, whose repeated child element
  names already match the nested XML (`invoice`, `cancelledInvoice`,
  `incomeInvoiceClassification`, `expensesInvoiceClassification`, `paymentMethods`).
- `InvoiceVatDetail` mirrors `InvoiceVatDetailType` exactly: `Vat301`–`Vat306`,
  `Vat331`–`Vat336`, `Vat361`–`Vat366`, `Vat381`–`Vat386`, then `Vat342`, `Vat345`,
  `Vat348`, `Vat349`, `Vat310`, `Vat402`, `Vat407`, `Vat411`, `Vat423`, `Vat422`,
  `VatUnclassified361`, `VatUnclassified381`. Order and capitalisation are the XSD's.
- `IssueDate` is `xs:dateTime` → `LocalDateTime` (the only date-time in scope).

---

## 12. Response models (`model.response`)

| Record / enum | Components |
|---|---|
| `ResponseDoc` | `List<AadeResponse> response` |
| `AadeResponse` | `Integer index`, `String invoiceUid`, `Long invoiceMark`, `Long classificationMark`, `Long cancellationMark`, `Long paymentMethodMark`, `String authenticationCode`, `ReceptionProviders receptionProviders`, `ReceptionEmails receptionEmails`, `String qrUrl`, `ResponseErrors errors`, `ResponseStatusCode statusCode` |
| `ResponseErrors` | `List<ResponseError> error` |
| `ResponseError` | `String message`, `String code` |
| `ReceptionProviders` | `List<ProviderInfo> ProviderInfo` |
| `ProviderInfo` | `List<String> VATNumber` |
| `ReceptionEmails` | `List<String> email` |
| `ResponseStatusCode` | enum: `Success`, `ValidationError`, `TechnicalError`, `XMLSyntaxError` |

- Only the four valid `statusCode` values are modelled. `SystemError` is **not** a
  valid AADE value and is excluded.
- `ResponseError` follows XSD order (`message`, then `code`).
- DGM/statement marks (`statementId`, `recallId`, `transferMark`, `rejectMark`,
  `deliveryOutcomeMark`, `deliveryReturnMark`) are deferred with Phase 3B.
- Response models are **inbound only**. They still keep wire-shaped containers
  (`ResponseErrors`, `ReceptionProviders`, `ReceptionEmails`) so that a future
  reader or round-trip test needs no reshaping.
- **Unknown `statusCode`:** `ResponseStatusCode.fromCode` stays strict, like every
  other enum. Phase 4 owns the lenient parse policy (raw fallback / `lookup`). This
  keeps one consistent enum contract instead of a one-off `UNKNOWN` constant.

---

## 13. New enums (`model.enums`)

Small/code enums follow the Phase 2 shape: `code()` + strict `fromCode()`.

| Enum | Code | Source | Count |
|---|---|---|---|
| `MovePurpose` | int 1–20 | inline `movePurpose` / `movePurposeLine` | 20 |
| `RecType` | int 1–7 | inline `recType` | 7 |
| `FuelCode` | int (sparse) | `FuelCodes` | 29 |
| `UnitMeasurement` | int 1–7 | `QuantityType` | 7 |
| `InvoiceDetailType` | int 1–2 | `InvoiceDetailType` | 2 |
| `WithheldPercentCategory` | int 1–18 | `WithheldType` | 18 |
| `StampDutyPercentCategory` | int 1–4 | `StampDutyType` | 4 |
| `FeesPercentCategory` | int 1–22 | `FeesType` | 22 |
| `OtherTaxesPercentCategory` | int 1–30 | `OtherTaxesType` | 30 |
| `SpecialInvoiceCategory` | int 1–13 | `SpecialInvoiceCategoryType` | 13 |
| `InvoiceVariationType` | int 1–4 | `InvoiceVariationType` | 4 |
| `ReverseDeliveryNotePurpose` | int 1–5 | `ReverseDeliveryNotePurposeType` | 5 |
| `ReceivingNotePurpose` | int 1–7 | `ReceivingNotePurposeType` | 7 |
| `TaxType` | int 1–5 | inline `taxType` | 5 |
| `TransmissionFailure` | int 1–4 | inline `transmissionFailure` | 4 |
| `TransactionMode` | int 1–2 | inline `transactionMode` | 2 |
| `EntityType` | int 1–6 | inline `CorrelatedEntity.type` | 6 |
| `IncomeClassificationType` | String `E3_…` | `IncomeClassificationValueType` | 34 |
| `IncomeClassificationCategory` | String `categoryN_M` | `IncomeClassificationCategoryType` | 12 |
| `ExpenseClassificationType` | String `E3_…` / `VAT_…` / `NOT_VAT_295` | `ExpensesClassificationValueType` | 91 |
| `ExpenseClassificationCategory` | String `category2_N` | `ExpensesClassificationCategoryType` | 15 |

Naming rules:

- Classification **type** enums use the AADE code as the constant name where it is
  already a legal identifier (`E3_561_001`, `VAT_361`, `NOT_VAT_295`), matching the
  `CountryCode` precedent.
- Classification **category** enums use readable constants with the exact code on
  `code()`: `CATEGORY_1_1` ↔ `category1_1`, `CATEGORY_1_95` ↔ `category1_95`.
- Small enums use readable names as in Phase 2 (e.g. `MovePurpose.SALE`,
  `RecType.ITEM`), with the Greek AADE description in Javadoc.
- Every constant carries the official AADE description in Javadoc. Exact labels are
  taken from `SimpleTypes-v2.0.2.xsd` annotations and cross-checked against
  firebed's enum descriptions.

---

## 14. Coverage matrix deliverable

`docs/coverage.md` lists, per XSD file, every `complexType` / `simpleType` and its
status:

| Status | Meaning |
|---|---|
| `Phase 2` | shipped |
| `Phase 3` | this spec |
| `Phase 3B` | DGM + statements, deferred |
| `N/A` | transport/wrapper type with no Java counterpart needed |

It also carries the deferred-field list per type, so the remaining gap is visible
without reading the spec.

---

## 15. Testing

Same style as Phase 2, extended:

1. **Component-name parity** — reflection test per record against a checked-in
   expected list derived from the XSD (all new and changed records).
2. **Enum parity** — every constant's `code()` and full-map counts; classification
   enums pinned by complete `code → constant` maps (the Phase 2 v1.0.6-VAT regression
   guard).
3. **XSD code-set parity** — a test reads the vendored `SimpleTypes-v2.0.2.xsd`
   (test resource only, JDK XML parser) and asserts each enum's code set equals the
   XSD enumeration / range. This catches future AADE drift mechanically.
4. **Defensive immutability** — `List.copyOf` behaviour on every new list component.
5. **Reuse symmetry** — `IncomeClassification` / `ExpenseClassification` are usable
   in a line, a summary and a standalone doc; `RequestedDoc` wrappers round-trip
   between construction and accessors.
6. **Construction/equality** — a fully populated `RequestedDoc` and `ResponseDoc`
   build and compare by value.

XSD files are vendored under `src/test/resources/xsd/v2.0.2/` with a `SOURCE.md`
naming the origin (AADE spec via the `firebed/aade-mydata` mirror) and version, so
test 3 works offline. Golden-file serialization validation stays in Phase 4.

---

## 16. Acceptance criteria

- [ ] All 21 new enums compile with `code()` / `fromCode()` and full Javadoc.
- [ ] All 32 new records exist in the agreed packages.
- [ ] The five changed records carry full XSD field sets in XSD order.
- [ ] Classification, payment, cancellation and response documents are constructible
      without raw XML.
- [ ] `mvn verify` passes on JDK 25 with zero runtime dependencies.
- [ ] Tests in §15 pass; enum counts asserted as listed in §13.
- [ ] `docs/coverage.md` exists and marks every in-scope XSD type.
- [ ] No Jackson or third-party import anywhere in `src/main`.

---

## 17. Risks and open items

| Risk | Mitigation |
|---|---|
| Strict `fromCode` breaks on a future AADE code | Phase 4 lenient-parse policy; XSD-parity test surfaces drift early |
| Adding components breaks Phase 2 constructors | Pre-1.0; documented; parity tests make the new order explicit |
| `TaxTotals.taxCategory` is a union of four tables | Kept `Integer`; typed overlay deferred, not faked |
| Vendored XSD licensing | AADE publishes the schema for implementers; `SOURCE.md` records origin and version; revisit before 1.0 |
| Phase boundary drift (DGM leaking into core) | `docs/coverage.md` marks every deferred type; DGM fields excluded from core records |
| Large phase, ~50 types | Plan sequences it as 3a invoice completion, 3b classification/payment/cancellation, 3c request/response |

**README roadmap** is stale (it still says Phase 3 = HTTP transport) and is updated
as part of Phase 3 execution, not in this spec.

---

## 18. Impact summary

| Area | Change |
|---|---|
| Existing records | 5 extended to full XSD field sets |
| Existing enums | 0 changed |
| New records | 32 |
| New enums | 21 |
| New packages | `model.classification`, `model.request`, `model.response` |
| New docs | `docs/coverage.md` |
| Runtime dependencies | still none |
| Phase 5/6 | unchanged in intent, renumbered around this phase |
