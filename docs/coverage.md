# AADE myDATA v2.0.2 coverage

Status legend:

- **Phase 2** — shipped with the core invoice model.
- **Phase 3** — shipped with ERP-core completeness.
- **Phase 3B** — deferred to the DGM/statements phase.
- **Phase 4** — serializable and validatable with the StAX XML codec.
- **N/A** — no Java type is needed; the value maps to a JDK type.

The source of truth is the bundled schema in
`src/main/resources/io/github/marinosagap/aade/mydata/xsd/v2.0.2/`.
The XSD-type tables below name the XSD type, the Java type that represents it,
and its status.

## XML roots

The codec serializes and deserializes these nine root documents and validates
them against the matching bundled schema.

| Java root | XML element | Namespace | Schema | Status |
|---|---|---|---|---|
| `InvoicesDoc` | `InvoicesDoc` | `http://www.aade.gr/myDATA/invoice/v1.0` | `InvoicesDoc-v2.0.2.xsd` | Phase 4 |
| `PaymentMethodsDoc` | `PaymentMethodsDoc` | `https://www.aade.gr/myDATA/paymentMethod/v1.0` | `paymentMethods-v2.0.2.xsd` | Phase 4 |
| `RequestedDoc` | `RequestedDoc` | `http://www.aade.gr/myDATA/invoice/v1.0` | `requestedInvoicesDoc-v2.0.2.xsd` | Phase 4 |
| `RequestedVatInfo` | `RequestedVatInfo` | `http://www.aade.gr/myDATA/invoice/v1.0` | `RequestVatInfoResponse-v2.0.2.xsd` | Phase 4 |
| `RequestedE3Info` | `RequestedE3Info` | `http://www.aade.gr/myDATA/invoice/v1.0` | `RequestE3InfoResponse-v2.0.2.xsd` | Phase 4 |
| `RequestedBookInfo` | `RequestedBookInfo` | `https://www.aade.gr/myDATA/requestedBookInfo/v1.0` | `requestedBookInfo-v1.0.xsd` (derived) | Phase 6 |
| `ResponseDoc` | `ResponseDoc` | none | `response-v2.0.2.xsd` | Phase 4 |
| `IncomeClassificationsDoc` | `IncomeClassificationsDoc` | `https://www.aade.gr/myDATA/incomeClassificaton/v1.0` | `incomeClassification-v2.0.2.xsd` | Phase 4 |
| `ExpensesClassificationsDoc` | `ExpensesClassificationsDoc` | `https://www.aade.gr/myDATA/expensesClassificaton/v1.0` | `expensesClassification-v2.0.2.xsd` | Phase 4 |

`CancelledInvoicesDoc` is not a root: it appears only as the nested
`cancelledInvoicesDoc` wrapper inside `RequestedDoc`. The codec rejects it as a
root with an `IllegalArgumentException`.

The official v2.0.2 XSD bundle has no `requestedBookInfo` schema, so
`requestedBookInfo-v1.0.xsd` is derived from the AADE book-response
documentation. It keeps the uncertain date and code fields as strings.

## InvoicesDoc-v2.0.2.xsd

| XSD type | Java type | Status |
|---|---|---|
| `AadeBookInvoiceType` | `AadeBookInvoice` | Phase 3 (14 in-scope components; 3 DGM fields deferred) |
| `InvoiceHeaderType` | `InvoiceHeader` | Phase 3 (31/31) |
| `InvoiceRowType` | `InvoiceDetails` | Phase 3 (33/33) |
| `InvoiceSummaryType` | `InvoiceSummary` | Phase 3 (10/10) |
| `PartyType` | `Party` sealed interface, `Issuer`, `Counterpart` | Phase 2 |
| `AddressType` | `Address` | Phase 2 |
| `ShipType` | `Ship` | Phase 3 |
| `PaymentMethodDetailType` | `PaymentMethodDetail` | Phase 3 (8/8) |
| `TaxTotalsType` | `TaxTotals` | Phase 3 |
| `EntityType` | `CorrelatedEntity` | Phase 3 |
| `OtherDeliveryNoteHeaderType` | `OtherDeliveryNoteHeader` | Phase 3 |
| `ProviderSignatureType` | `ProvidersSignature` | Phase 3 |
| `ECRTokenType` | `ECRToken` | Phase 3 |
| `DeliveryEventType`, delivery lifecycle types | — | Phase 3B |

Inline enumerations inside these types map as follows:

| XSD location | Java enum |
|---|---|
| `AadeBookInvoiceType/transmissionFailure` | `TransmissionFailure` (on `AadeBookInvoice`) |
| `InvoiceHeaderType/movePurpose` | `MovePurpose` |
| `InvoiceHeaderType/specialInvoiceCategory` | `SpecialInvoiceCategory` |
| `InvoiceHeaderType/invoiceVariationType` | `InvoiceVariationType` |
| `InvoiceHeaderType/reverseDeliveryNotePurpose` | `ReverseDeliveryNotePurpose` |
| `InvoiceHeaderType/receivingNotePurpose` | `ReceivingNotePurpose` |
| `InvoiceRowType/recType` | `RecType` |
| `InvoiceRowType/invoiceDetailType` | `InvoiceDetailType` |
| `InvoiceRowType/movePurposeLine` | `MovePurpose` |
| `TaxTotalsType/taxType` | `TaxType` |

## SimpleTypes-v2.0.2.xsd

| XSD simple type | Java type | Status |
|---|---|---|
| `CountryType` | `CountryCode` | Phase 2 |
| `InvoiceType` | `InvoiceType` | Phase 2 |
| `CurrencyType` | `CurrencyCode` | Phase 2 |
| `DeliveryOutcomeType` | — | Phase 3B |
| `ExchangeRateType` | `BigDecimal` | N/A (decimal alias) |
| `InvoiceDetailType` | `InvoiceDetailType` | Phase 3 |
| `QuantityType` | `UnitMeasurement` | Phase 3 |
| `VatType` | `VatCategory` | Phase 2 |
| `VatExemptionType` | `VatExemptionCategory` | Phase 2 |
| `WithheldType` | `WithheldPercentCategory` | Phase 3 |
| `StampDutyType` | `StampDutyPercentCategory` | Phase 3 |
| `FeesType` | `FeesPercentCategory` | Phase 3 |
| `OtherTaxesType` | `OtherTaxesPercentCategory` | Phase 3 |
| `DeductionsType` | `BigDecimal` | N/A (decimal alias) |
| `AmountType` | `BigDecimal` | N/A (decimal alias) |
| `AmountType2` | `BigDecimal` | N/A (decimal alias) |
| `FuelCodes` | `FuelCode` | Phase 3 (sparse set) |
| `SpecialInvoiceCategoryType` | `SpecialInvoiceCategory` | Phase 3 |
| `InvoiceVariationType` | `InvoiceVariationType` | Phase 3 |
| `ExpensesClassificationValueType` | `ExpenseClassificationType` | Phase 3 |
| `ExpensesClassificationCategoryType` | `ExpenseClassificationCategory` | Phase 3 |
| `IncomeClassificationValueType` | `IncomeClassificationType` | Phase 3 |
| `IncomeClassificationCategoryType` | `IncomeClassificationCategory` | Phase 3 |
| `ReverseDeliveryNotePurposeType` | `ReverseDeliveryNotePurpose` | Phase 3 |
| `ReceivingNotePurposeType` | `ReceivingNotePurpose` | Phase 3 |

`EntityType` and `transactionMode` are not named simple types in
`SimpleTypes-v2.0.2.xsd`; they are inline enumerations covered by `EntityType`
and `TransactionMode`. `TransactionMode` is a deliberate superset of its inline
restriction: the schema allows 1–2, but AADE emits `0` in real book responses,
so `ACCEPTANCE(0)` exists for decoding and is rejected by schema validation.
The response `statusCode` is an unrestricted `xs:string`;
`ResponseStatusCode` exposes the four AADE-documented values.

## incomeClassification-v2.0.2.xsd

| XSD type | Java type | Status |
|---|---|---|
| `IncomeClassificationType` | `IncomeClassification` | Phase 3 |
| `InvoiceIncomeClassificationType` | `InvoiceIncomeClassification` | Phase 3 |
| `InvoicesIncomeClassificationDetailType` | `InvoiceIncomeClassificationDetail` | Phase 3 |
| root `IncomeClassificationsDoc` | `IncomeClassificationsDoc` | Phase 3 |

## expensesClassification-v2.0.2.xsd

| XSD type | Java type | Status |
|---|---|---|
| `ExpensesClassificationType` | `ExpenseClassification` | Phase 3 |
| `InvoiceExpensesClassificationType` | `InvoiceExpensesClassification` | Phase 3 |
| `InvoicesExpensesClassificationDetailType` | `InvoiceExpensesClassificationDetail` | Phase 3 |
| root `ExpensesClassificationsDoc` | `ExpensesClassificationsDoc` | Phase 3 |

## paymentMethods-v2.0.2.xsd

| XSD type | Java type | Status |
|---|---|---|
| `PaymentMethodType` | `InvoicePaymentMethod` | Phase 3 |
| root `PaymentMethodsDoc` | `PaymentMethodsDoc` | Phase 3 |

## requestedInvoicesDoc-v2.0.2.xsd

| XSD type | Java type | Status |
|---|---|---|
| root `RequestedDoc` | `RequestedDoc` | Phase 3 |
| `continuationTokenType` | `ContinuationToken` | Phase 3 |
| `CancelledInvoiceType` | `CancelledInvoice` | Phase 3 |
| nested element `cancelledInvoicesDoc` | `CancelledInvoicesDoc` | Phase 3 |

## RequestVatInfoResponse-v2.0.2.xsd

| XSD type | Java type | Status |
|---|---|---|
| `ContinuationTokenType` | `ContinuationToken` | Phase 3 |
| `InvoiceVatDetailType` | `InvoiceVatDetail` | Phase 3 (39/39) |
| `RequestedVatInfoType` | `RequestedVatInfo` | Phase 3 |

## RequestE3InfoResponse-v2.0.2.xsd

| XSD type | Java type | Status |
|---|---|---|
| `ContinuationTokenType` | `ContinuationToken` | Phase 3 |
| `InvoiceE3DetailType` | `InvoiceE3Detail` | Phase 3 (8/8) |
| `RequestedE3InfoType` | `RequestedE3Info` | Phase 3 |

## response-v2.0.2.xsd

| XSD type | Java type | Status |
|---|---|---|
| root `ResponseDoc` | `ResponseDoc` | Phase 3 |
| `ResponseType` | `AadeResponse` | Phase 3 |
| errors container | `ResponseErrors` | Phase 3 |
| `ErrorType` | `ResponseError` | Phase 3 |
| `receptionProvidersType` | `ReceptionProviders` | Phase 3 |
| `ProviderInfoType` | `ProviderInfo` | Phase 3 |
| `receptionEmailsType` | `ReceptionEmails` | Phase 3 |
| `statusCode` (AADE-documented values) | `ResponseStatusCode` | Phase 3 |

## Deferred schemas

| XSD family | Status |
|---|---|
| `TransportTypes-v2.0.2.xsd` (DGM) | Bundled for schema compilation; Java types deferred to Phase 3B |
| Statement schemas | Phase 3B |

## Deferred field list

Deferred on `AadeBookInvoice`:

- `packingsDeclarations`
- `invoiceDeliveryStatus`
- `deliveryLifecycle`

Deferred response marks:

- `statementId`
- `recallId`
- `transferMark`
- `rejectMark`
- `deliveryOutcomeMark`
- `deliveryReturnMark`
