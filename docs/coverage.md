# AADE myDATA v2.0.2 coverage

Status legend:

- **Phase 2** — shipped with the core invoice model.
- **Phase 3** — shipped with ERP-core completeness.
- **Phase 3B** — deferred to the DGM/statements phase.
- **N/A** — no Java type is needed; the value maps to a JDK type.

The source of truth is the vendored schema in `src/test/resources/xsd/v2.0.2/`.
Every row below names the XSD type, the Java type that represents it, and its
status.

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
and `TransactionMode`. The response `statusCode` is an unrestricted
`xs:string`; `ResponseStatusCode` exposes the four AADE-documented values.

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
| root `CancelledInvoicesDoc` | `CancelledInvoicesDoc` | Phase 3 |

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
| `TransportTypes-v2.0.2.xsd` (DGM) | Phase 3B |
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
