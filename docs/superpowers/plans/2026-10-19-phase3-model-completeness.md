# Phase 3 — ERP-Core Model Completeness Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Complete the myDATA domain model to full AADE v2.0.2 ERP-core coverage (classifications, payment methods, cancellations, requested documents, responses) as immutable, dependency-free Java 25 records and enums.

**Architecture:** Pure JDK records. A record component name is the XML element name; component order is XSD order. List components are defensively copied while preserving `null` vs empty. Enums carry the AADE wire code and a strict `fromCode`. Three new subpackages isolate the classification, request and response families. No serialization or transport in this phase.

**Tech Stack:** Java 25, Maven, JUnit Jupiter 6.1.3 (test only). Zero runtime dependencies.

**Spec:** `docs/superpowers/specs/2026-10-19-phase3-model-completeness-design.md`

## Global Constraints

- Java 25; all source/target at 25. `JAVA_HOME=C:\Program Files\Microsoft\jdk-25.0.4.101-hotspot` must be set for `mvn`.
- Zero runtime dependencies. No Jackson, no Spring, no Lombok, no third-party HTTP client.
- Test dependency only: JUnit Jupiter 6.1.3.
- Package root `io.github.marinosagap.aade.mydata`; models under `...mydata.model`, enums under `...model.enums`.
- Component name **is** the XML element name (exact case). Component order **is** XSD order; deferred fields are inserted, never appended.
- Money is `BigDecimal`; `xs:date` → `LocalDate`; `xs:time` → `LocalTime`; `xs:dateTime` → `LocalDateTime`.
- List components: `newList == null ? null : List.copyOf(newList)`. Null lists stay null; null elements are rejected by `List.copyOf`.
- Every enum: `code()` accessor and strict `fromCode(...)` that throws `IllegalArgumentException` for unknown codes; Greek AADE label in Javadoc.
- XSD truth is AADE myDATA v2.0.2. Vendored copies live in `src/test/resources/xsd/v2.0.2/`.
- **Do not run `git commit` or `git push`.** End every task at `mvn verify`. The maintainer commits manually.
- Update `docs/coverage.md` in the task that adds a family, not at the end.

## Review Focus

Inputs/conditions the spec implies and the per-type tests do not fully exercise. Each has a test in its owning task.

1. **Sparse enum code sets** — `FuelCode` has gaps (no 16, no 39, no 45–49). `fromCode(16)` must throw, never silently map to a neighbour.
2. **`null` vs empty list components** — a null list must stay null (element omitted later); an empty list must stay an empty list. `List.copyOf(null)` throws, so every compact constructor must guard.
3. **Component order after insertion** — `InvoiceHeader` and `InvoiceDetails` gained fields mid-list; a test that only checks the set of names would pass with wrong order.
4. **Choice fields accepted together** — `InvoiceIncomeClassification`/`InvoiceExpensesClassification` may hold both `transactionMode` and the detail list; the record accepts it (validation is Phase 6), and the test documents that.
5. **`TaxTotals.taxCategory` is untyped** — it is an `Integer` whose meaning depends on `taxType`; a test pins that the record stores the raw code without range checking.

---

## Task 1: Test infrastructure and vendored XSDs

**Files:**
- Create: `src/test/resources/xsd/v2.0.2/InvoicesDoc-v2.0.2.xsd`
- Create: `src/test/resources/xsd/v2.0.2/SimpleTypes-v2.0.2.xsd`
- Create: `src/test/resources/xsd/v2.0.2/incomeClassification-v2.0.2.xsd`
- Create: `src/test/resources/xsd/v2.0.2/expensesClassification-v2.0.2.xsd`
- Create: `src/test/resources/xsd/v2.0.2/paymentMethods-v2.0.2.xsd`
- Create: `src/test/resources/xsd/v2.0.2/requestedInvoicesDoc-v2.0.2.xsd`
- Create: `src/test/resources/xsd/v2.0.2/RequestVatInfoResponse-v2.0.2.xsd`
- Create: `src/test/resources/xsd/v2.0.2/RequestE3InfoResponse-v2.0.2.xsd`
- Create: `src/test/resources/xsd/v2.0.2/response-v2.0.2.xsd`
- Create: `src/test/resources/xsd/v2.0.2/SOURCE.md`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/testing/RecordComponents.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/testing/EnumAssertions.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/testing/TestingSupportTest.java`

**Interfaces:**
- Consumes: nothing.
- Produces:
  - `RecordComponents.names(Class<?> recordType) -> List<String>`
  - `RecordComponents.assertNames(Class<?> recordType, String... expected) -> void`
  - `EnumAssertions.codes(Class<? extends Enum<?>> type) -> List<Object>`
  - `EnumAssertions.assertCodes(Class<? extends Enum<?>> type, Object... expected) -> void`

- [ ] **Step 1: Download the nine XSDs**

Run from the repo root (PowerShell):

```powershell
$dir = 'src/test/resources/xsd/v2.0.2'
New-Item -ItemType Directory -Force -Path $dir | Out-Null
$files = @(
  'InvoicesDoc-v2.0.2.xsd','SimpleTypes-v2.0.2.xsd',
  'incomeClassification-v2.0.2.xsd','expensesClassification-v2.0.2.xsd',
  'paymentMethods-v2.0.2.xsd','requestedInvoicesDoc-v2.0.2.xsd',
  'RequestVatInfoResponse-v2.0.2.xsd','RequestE3InfoResponse-v2.0.2.xsd',
  'response-v2.0.2.xsd'
)
foreach ($f in $files) {
  Invoke-WebRequest -Uri "https://raw.githubusercontent.com/firebed/aade-mydata/5.x/xsd/$f" -OutFile "$dir/$f"
}
```

Confirm each file is non-empty afterwards (`Get-ChildItem $dir | Select Name,Length`).

- [ ] **Step 2: Write `SOURCE.md`**

```markdown
# Vendored AADE myDATA XSDs

Version: AADE myDATA v2.0.2
Mirror: https://github.com/firebed/aade-mydata (branch 5.x, directory xsd/)
Origin: AADE myDATA REST API specification.

These files are used read-only by tests (enum-parity checks). They are not a
runtime artifact. Re-vendor from AADE when the schema version changes.
```

- [ ] **Step 3: Write the test helper classes**

`RecordComponents.java`:

```java
package io.github.marinosagap.aade.mydata.testing;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class RecordComponents {

    private RecordComponents() {
    }

    public static List<String> names(Class<?> recordType) {
        return Arrays.stream(recordType.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();
    }

    public static void assertNames(Class<?> recordType, String... expected) {
        assertEquals(List.of(expected), names(recordType), recordType.getSimpleName() + " components");
    }
}
```

`EnumAssertions.java` (calls `code()` reflectively so it works for `int` and `String` codes):

```java
package io.github.marinosagap.aade.mydata.testing;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class EnumAssertions {

    private EnumAssertions() {
    }

    public static List<Object> codes(Class<? extends Enum<?>> type) {
        Method code;
        try {
            code = type.getMethod("code");
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException(type.getSimpleName() + " has no code()", e);
        }
        return Arrays.stream(type.getEnumConstants()).map(c -> {
            try {
                return code.invoke(c);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }).toList();
    }

    public static void assertCodes(Class<? extends Enum<?>> type, Object... expected) {
        assertEquals(List.of(expected), codes(type), type.getSimpleName() + " codes");
    }
}
```

- [ ] **Step 4: Write a self-test for the helpers**

`TestingSupportTest.java`:

```java
package io.github.marinosagap.aade.mydata.testing;

import io.github.marinosagap.aade.mydata.model.Address;
import io.github.marinosagap.aade.mydata.model.enums.CountryCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestingSupportTest {

    @Test
    void readsRecordComponentNamesInDeclarationOrder() {
        RecordComponents.assertNames(Address.class, "street", "number", "postalCode", "city");
    }

    @Test
    void readsRealEnumCodes() {
        assertEquals(247, EnumAssertions.codes(CountryCode.class).size());
    }

    @Test
    void missingCodeAccessorFailsLoudly() {
        assertThrows(IllegalStateException.class, () -> EnumAssertions.codes(java.time.DayOfWeek.class));
    }
}
```

- [ ] **Step 5: Run the tests, then the build**

Run: `mvn -q "-Dtest=TestingSupportTest" test`
Expected: PASS (3 tests).

Run: `mvn -q verify`
Expected: BUILD SUCCESS, 51+ tests.

---

## Task 2: Invoice/line enums (8)

**Files:**
- Create: `src/main/java/io/github/marinosagap/aade/mydata/model/enums/MovePurpose.java`
- Create: `.../model/enums/RecType.java`
- Create: `.../model/enums/InvoiceDetailType.java`
- Create: `.../model/enums/InvoiceVariationType.java`
- Create: `.../model/enums/SpecialInvoiceCategory.java`
- Create: `.../model/enums/ReverseDeliveryNotePurpose.java`
- Create: `.../model/enums/ReceivingNotePurpose.java`
- Create: `.../model/enums/UnitMeasurement.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/model/enums/InvoiceLineEnumsTest.java`

**Interfaces:**
- Consumes: `EnumAssertions`, `RecordComponents` from Task 1.
- Produces: enums with `int code()` and `static E fromCode(int)`.

- [ ] **Step 1: Write the failing enum test**

`InvoiceLineEnumsTest.java`:

```java
package io.github.marinosagap.aade.mydata.model.enums;

import io.github.marinosagap.aade.mydata.testing.EnumAssertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceLineEnumsTest {

    @Test
    void movePurposeCodes() {
        EnumAssertions.assertCodes(MovePurpose.class, 1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20);
        assertEquals(MovePurpose.SALE, MovePurpose.fromCode(1));
    }

    @Test
    void recTypeCodes() {
        EnumAssertions.assertCodes(RecType.class, 1,2,3,4,5,6,7);
    }

    @Test
    void invoiceDetailTypeCodes() {
        EnumAssertions.assertCodes(InvoiceDetailType.class, 1,2);
    }

    @Test
    void invoiceVariationTypeCodes() {
        EnumAssertions.assertCodes(InvoiceVariationType.class, 1,2,3,4);
    }

    @Test
    void specialInvoiceCategoryCodes() {
        EnumAssertions.assertCodes(SpecialInvoiceCategory.class, 1,2,3,4,5,6,7,8,9,10,11,12,13);
    }

    @Test
    void reverseDeliveryNotePurposeCodes() {
        EnumAssertions.assertCodes(ReverseDeliveryNotePurpose.class, 1,2,3,4,5);
    }

    @Test
    void receivingNotePurposeCodes() {
        EnumAssertions.assertCodes(ReceivingNotePurpose.class, 1,2,3,4,5,6,7);
    }

    @Test
    void unitMeasurementCodes() {
        EnumAssertions.assertCodes(UnitMeasurement.class, 1,2,3,4,5,6,7);
    }

    @Test
    void unknownCodeThrows() {
        assertThrows(IllegalArgumentException.class, () -> MovePurpose.fromCode(21));
        assertThrows(IllegalArgumentException.class, () -> UnitMeasurement.fromCode(0));
    }
}
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=InvoiceLineEnumsTest" test`
Expected: compilation failure — types not found.

- [ ] **Step 3: Implement the 8 enums**

Each enum follows the Phase 2 enum shape: `private final int code;` `code()`, `fromCode(int)` looping `values()`, Javadoc per constant with the Greek AADE label.

Constant names:

| Enum | code → constant |
|---|---|
| `MovePurpose` | 1 `SALE`, 2 `SALE_ON_BEHALF_OF_THIRD_PARTY`, 3 `SAMPLE`, 4 `EXHIBITION`, 5 `RETURN`, 6 `SAFEKEEPING`, 7 `PROCESSING_ASSEMBLY_DISASSEMBLY`, 8 `INTERNAL_MOVEMENT`, 9 `PURCHASE`, 10 `SHIP_AIRCRAFT_SUPPLY`, 11 `FREE_DISTRIBUTION`, 12 `WARRANTY`, 13 `LOAN_FOR_USE`, 14 `STORAGE_AT_THIRD_PARTY`, 15 `RETURN_FROM_SAFEKEEPING`, 16 `RECYCLING`, 17 `DESTRUCTION_OF_USELESS_MATERIAL`, 18 `FIXED_ASSETS_MOVEMENT`, 19 `OTHER_MOVEMENTS`, 20 `TRANSPORT_COURIER` |
| `RecType` | 1 `WITHHELD_TAX_SPECIAL_LINE_INACTIVE`, 2 `FEE_LINE_WITH_VAT`, 3 `OTHER_TAXES_LINE_WITH_VAT`, 4 `DIGITAL_FEE_SPECIAL_LINE_INACTIVE`, 5 `DEDUCTIONS_SPECIAL_LINE_INACTIVE`, 6 `GIFT_VOUCHER`, 7 `NEGATIVE_VALUES` |
| `InvoiceDetailType` | 1 `TAX_EVASION`, 2 `VAT_INCLUSIVE` |
| `InvoiceVariationType` | 1 `GENERAL`, 2 `CANCELLATION`, 3 `AMENDING`, 4 `CHANGE` |
| `SpecialInvoiceCategory` | 1 `SALE_ON_BEHALF_OF_THIRD_PARTY`, 2 `COMMON_USE`, 3 `RESTAURANT`, 4 `TAX_FREE`, 5 `RENT_ITEM_START_STOP`, 6 `ARTICLE_3_OF_LAW_139818_2022`, 7 `ARTICLE_41_CTRC`, 8 `VAT_PAYMENT_SUSPENSION_1`, 9 `VAT_PAYMENT_SUSPENSION_2`, 10 `VAT_PAYMENT_SUSPENSION_NON_REGULATED`, 11 `WAREHOUSE_RECEIPT`, 12 `CONSIGNMENT_SALE`, 13 `CONTINUOUS_SUPPLY` |
| `ReverseDeliveryNotePurpose` | 1 `NOT_OBLIGED_TO_ISSUE`, 2 `REFUSAL_OR_INADVERTENT_NON_ISSUANCE`, 3 `INTRA_COMMUNITY_ACQUISITION`, 4 `THIRD_COUNTRY_ACQUISITION`, 5 `REVERSE_CHARGE` |
| `ReceivingNotePurpose` | 1 `NOT_OBLIGED_TO_ISSUE`, 2 `REFUSAL_OR_INADVERTENT_NON_ISSUANCE`, 3 `INTRA_COMMUNITY_ACQUISITION`, 4 `THIRD_COUNTRY_ACQUISITION`, 5 `QUANTITATIVE_CONTROL`, 6 `NON_OR_PARTIAL_DELIVERY`, 7 `OTHER_CASES` |
| `UnitMeasurement` | 1 `PIECES`, 2 `KILOGRAMS`, 3 `LITRES`, 4 `METRES`, 5 `SQUARE_METRES`, 6 `CUBIC_METRES`, 7 `OTHER` |

The exact Greek label text for each constant is the `self::<NAME> => "…"` string in the matching file under `https://raw.githubusercontent.com/firebed/aade-mydata/5.x/src/Enums/` (`MovePurpose.php`, `RecType.php`, `InvoiceDetailType.php`, `InvoiceVariationType.php`, `SpecialInvoiceCategory.php`, `ReverseDeliveryNotePurpose.php`, `ReceivingNotePurpose.php`, `UnitMeasurement.php`). Copy it into the constant's Javadoc.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=InvoiceLineEnumsTest" test`
Expected: PASS.

---

## Task 3: Tax and fuel enums (6)

**Files:**
- Create: `.../model/enums/WithheldPercentCategory.java`
- Create: `.../model/enums/StampDutyPercentCategory.java`
- Create: `.../model/enums/FeesPercentCategory.java`
- Create: `.../model/enums/OtherTaxesPercentCategory.java`
- Create: `.../model/enums/TaxType.java`
- Create: `.../model/enums/FuelCode.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/model/enums/TaxAndFuelEnumsTest.java`

**Interfaces:**
- Consumes: Task 1 helpers.
- Produces: enums with `int code()` / `fromCode(int)`.

- [ ] **Step 1: Write the failing test**

```java
package io.github.marinosagap.aade.mydata.model.enums;

import io.github.marinosagap.aade.mydata.testing.EnumAssertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TaxAndFuelEnumsTest {

    @Test
    void withheldPercentCategoryCodes() {
        EnumAssertions.assertCodes(WithheldPercentCategory.class,
                1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18);
    }

    @Test
    void stampDutyPercentCategoryCodes() {
        EnumAssertions.assertCodes(StampDutyPercentCategory.class, 1,2,3,4);
    }

    @Test
    void feesPercentCategoryCodes() {
        EnumAssertions.assertCodes(FeesPercentCategory.class,
                1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22);
    }

    @Test
    void otherTaxesPercentCategoryCodes() {
        EnumAssertions.assertCodes(OtherTaxesPercentCategory.class,
                1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30);
    }

    @Test
    void taxTypeCodes() {
        EnumAssertions.assertCodes(TaxType.class, 1,2,3,4,5);
    }

    @Test
    void fuelCodeCodesAreSparse() {
        EnumAssertions.assertCodes(FuelCode.class,
                10,11,12,13,14,15,20,21,30,31,32,33,34,35,36,37,38,40,41,42,43,44,50,60,61,70,71,72,999);
    }

    @Test
    void sparseFuelCodeRejectsGaps() {
        assertThrows(IllegalArgumentException.class, () -> FuelCode.fromCode(16));
        assertThrows(IllegalArgumentException.class, () -> FuelCode.fromCode(39));
    }
}
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=TaxAndFuelEnumsTest" test`
Expected: compilation failure — types not found.

- [ ] **Step 3: Implement the 6 enums**

`StampDutyPercentCategory`: 1 `ONE_POINT_TWO_PERCENT`, 2 `TWO_POINT_FOUR_PERCENT`, 3 `THREE_POINT_SIX_PERCENT`, 4 `OTHER_CASE_DIGITAL_TRANSACTION_FEE`.

`TaxType`: 1 `WITHHELD_TAX`, 2 `FEE`, 3 `OTHER_TAX`, 4 `DIGITAL_TRANSACTION_FEE`, 5 `DEDUCTIONS`.

`FuelCode` constant names: `FUEL_10`…`FUEL_999` are not acceptable; use the code as a suffix with the English product name from the firebed label, e.g. `BENZINE_95` (10), `BENZINE_95_PLUS` (11), `BENZINE_100` (12), `BENZINE_LRP` (13), `DIESEL` (20), `DIESEL_PREMIUM` (21), `DIESEL_HEATING` (30), `DIESEL_HEATING_PREMIUM` (31), `DIESEL_LIGHT` (32), `LPG` (40), `CNG` (50), `WHITE_SPIRIT` (70), `OTHER_FUEL_TYPES` (999). For every other code, read the Greek label from `https://raw.githubusercontent.com/firebed/aade-mydata/5.x/src/Enums/FuelCode.php` and translate it to a short English constant name; the Greek label goes in Javadoc. If a label cannot be translated confidently, keep the naming honest with `CODE_<n>` and a Javadoc note — do not guess a product name.

`WithheldPercentCategory`, `FeesPercentCategory`, `OtherTaxesPercentCategory`: read the Greek labels from the same directory (`WithheldPercentCategory.php`, `FeesPercentCategory.php`, `OtherTaxesPercentCategory.php`) and derive a short English constant name per label (e.g. `WithheldPercentCategory.INTEREST_15`, `FeesPercentCategory.TURNOVER_UP_TO_50`, `OtherTaxesPercentCategory.RESIDENCE_TAX`). Keep the Greek label in Javadoc. Do not reuse the upstream `TAX_n` names.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=TaxAndFuelEnumsTest" test`
Expected: PASS.

---

## Task 4: Mapping enums (3)

**Files:**
- Create: `.../model/enums/TransmissionFailure.java`
- Create: `.../model/enums/EntityType.java`
- Create: `.../model/enums/TransactionMode.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/model/enums/MappingEnumsTest.java`

**Interfaces:**
- Consumes: Task 1 helpers.
- Produces:
  - `TransmissionFailure` 1–4
  - `EntityType` 1–6
  - `TransactionMode` 1–2

- [ ] **Step 1: Write the failing test**

```java
package io.github.marinosagap.aade.mydata.model.enums;

import io.github.marinosagap.aade.mydata.testing.EnumAssertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class MappingEnumsTest {

    @Test
    void transmissionFailureCodes() {
        EnumAssertions.assertCodes(TransmissionFailure.class, 1,2,3,4);
    }

    @Test
    void entityTypeCodes() {
        EnumAssertions.assertCodes(EntityType.class, 1,2,3,4,5,6);
    }

    @Test
    void transactionModeCodesFollowXsd() {
        EnumAssertions.assertCodes(TransactionMode.class, 1,2);
        assertThrows(IllegalArgumentException.class, () -> TransactionMode.fromCode(0));
    }
}
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=MappingEnumsTest" test`
Expected: compilation failure.

- [ ] **Step 3: Implement the 3 enums**

`TransmissionFailure`: 1 `ERP_CONNECTION_FAILURE`, 2 `MYDATA_CONNECTION_FAILURE`, 3 `CONNECTION_LOSS`, 4 `UTILITY_SUPPLIER_CONNECTION_FAILURE`.

`EntityType`: 1 `GREEK_ENTITY`, 2 `FOREIGN_ENTITY`, 3 `BRANCH`, 4 `OTHER_GREEK_ENTITY`, 5 `OTHER_FOREIGN_ENTITY`, 6 `OTHER_COUNTRY_ENTITY`.

`TransactionMode`: the XSD allows only `1` and `2`. Firebed's `ACCEPT = 0` is **out of range and must not be copied**. Resolve the two labels from the AADE myDATA appendix before naming the constants, and record the labels in Javadoc. If the labels cannot be confirmed, name them `MODE_1` and `MODE_2` with a Javadoc note, and leave a TODO for the maintainer — do not invent semantics.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=MappingEnumsTest" test`
Expected: PASS.

---

## Task 5: Classification enums (4)

**Files:**
- Create: `.../model/enums/IncomeClassificationType.java`
- Create: `.../model/enums/IncomeClassificationCategory.java`
- Create: `.../model/enums/ExpenseClassificationType.java`
- Create: `.../model/enums/ExpenseClassificationCategory.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/model/enums/ClassificationEnumsTest.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/testing/XsdEnumParityTest.java`

**Interfaces:**
- Consumes: Task 1 helpers and vendored `SimpleTypes-v2.0.2.xsd`.
- Produces: enums with `String code()` / `fromCode(String)`.

- [ ] **Step 1: Write the failing classification test**

```java
package io.github.marinosagap.aade.mydata.model.enums;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClassificationEnumsTest {

    @Test
    void incomeTypeCodesRoundTrip() {
        assertEquals(34, IncomeClassificationType.values().length);
        for (var v : IncomeClassificationType.values()) {
            assertEquals(v, IncomeClassificationType.fromCode(v.code()), v.name());
        }
    }

    @Test
    void incomeCategoryCodesRoundTrip() {
        assertEquals(12, IncomeClassificationCategory.values().length);
        assertEquals("category1_1", IncomeClassificationCategory.CATEGORY_1_1.code());
        assertEquals("category3", IncomeClassificationCategory.CATEGORY_3.code());
        assertEquals("category1_95", IncomeClassificationCategory.CATEGORY_1_95.code());
    }

    @Test
    void expenseTypeCodesRoundTrip() {
        assertEquals(91, ExpenseClassificationType.values().length);
        for (var v : ExpenseClassificationType.values()) {
            assertEquals(v, ExpenseClassificationType.fromCode(v.code()), v.name());
        }
    }

    @Test
    void expenseCategoryCodesRoundTrip() {
        assertEquals(15, ExpenseClassificationCategory.values().length);
        assertEquals("category2_1", ExpenseClassificationCategory.CATEGORY_2_1.code());
        assertEquals("category2_95", ExpenseClassificationCategory.CATEGORY_2_95.code());
    }

    @Test
    void unknownClassificationCodeThrows() {
        assertThrows(IllegalArgumentException.class, () -> IncomeClassificationType.fromCode("E3_000"));
    }
}
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=ClassificationEnumsTest" test`
Expected: compilation failure.

- [ ] **Step 3: Implement the 4 enums**

- `IncomeClassificationType`: one constant per value of `IncomeClassificationValueType` in `SimpleTypes-v2.0.2.xsd`; **constant name equals the code** (`E3_561_001`, `E3_598_001`, …).
- `ExpenseClassificationType`: one constant per value of `ExpensesClassificationValueType`; constant name equals the code (`E3_101`, `VAT_361`, `NOT_VAT_295`, …).
- `IncomeClassificationCategory`: 34 codes → `CATEGORY_1_1` … `CATEGORY_1_95`, `CATEGORY_3`; `code()` returns the exact lowercase AADE value.
- `ExpenseClassificationCategory`: 15 codes → `CATEGORY_2_1` … `CATEGORY_2_95`; `code()` exact.

- [ ] **Step 4: Write the XSD parity test**

`XsdEnumParityTest.java` reads the vendored `SimpleTypes-v2.0.2.xsd` with the JDK DOM parser and asserts each enum's code set equals the XSD enumeration values:

```java
package io.github.marinosagap.aade.mydata.testing;

import io.github.marinosagap.aade.mydata.model.enums.*;
import java.io.InputStream;
import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Test;
import org.w3c.dom.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class XsdEnumParityTest {

    private static Document xsd() throws Exception {
        try (InputStream in = XsdEnumParityTest.class.getResourceAsStream("/xsd/v2.0.2/SimpleTypes-v2.0.2.xsd")) {
            return DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in);
        }
    }

    private static Set<String> enumValues(Document doc, String simpleTypeName) {
        NodeList types = doc.getElementsByTagNameNS("http://www.w3.org/2001/XMLSchema", "simpleType");
        for (int i = 0; i < types.getLength(); i++) {
            Element t = (Element) types.item(i);
            if (!simpleTypeName.equals(t.getAttribute("name"))) continue;
            Set<String> out = new TreeSet<>();
            NodeList enums = t.getElementsByTagNameNS("http://www.w3.org/2001/XMLSchema", "enumeration");
            for (int j = 0; j < enums.getLength(); j++) {
                out.add(((Element) enums.item(j)).getAttribute("value"));
            }
            return out;
        }
        throw new IllegalStateException("missing simpleType " + simpleTypeName);
    }

    @Test
    void classificationEnumsMatchXsd() throws Exception {
        Document doc = xsd();
        assertEquals(enumValues(doc, "IncomeClassificationValueType"),
                codes(IncomeClassificationType.class));
        assertEquals(enumValues(doc, "IncomeClassificationCategoryType"),
                codes(IncomeClassificationCategory.class));
        assertEquals(enumValues(doc, "ExpensesClassificationValueType"),
                codes(ExpenseClassificationType.class));
        assertEquals(enumValues(doc, "ExpensesClassificationCategoryType"),
                codes(ExpenseClassificationCategory.class));
    }

    @Test
    void existingEnumsMatchXsd() throws Exception {
        Document doc = xsd();
        assertEquals(enumValues(doc, "InvoiceType"),
                codes(io.github.marinosagap.aade.mydata.model.enums.InvoiceType.class));
        assertEquals(enumValues(doc, "CountryType"),
                codes(io.github.marinosagap.aade.mydata.model.enums.CountryCode.class));
        assertEquals(enumValues(doc, "CurrencyType"),
                codes(io.github.marinosagap.aade.mydata.model.enums.CurrencyCode.class));
        assertEquals(enumValues(doc, "FuelCodes"),
                codes(io.github.marinosagap.aade.mydata.model.enums.FuelCode.class));
    }

    private static Set<String> codes(Class<? extends Enum<?>> type) {
        Set<String> out = new TreeSet<>();
        for (Object c : EnumAssertions.codes(type)) {
            out.add(String.valueOf(c));
        }
        return out;
    }
}
```

- [ ] **Step 5: Run all enum tests**

Run: `mvn -q "-Dtest=ClassificationEnumsTest,XsdEnumParityTest" test`
Expected: PASS. If `existingEnumsMatchXsd` fails, fix the new enum, not the test.

---

## Task 6: Invoice-support records (7)

**Files:**
- Create: `.../model/TaxesTotals.java`, `.../model/TaxTotals.java`
- Create: `.../model/OtherDeliveryNoteHeader.java`
- Create: `.../model/Ship.java`
- Create: `.../model/CorrelatedEntity.java`
- Create: `.../model/ProvidersSignature.java`, `.../model/ECRToken.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/model/InvoiceSupportRecordsTest.java`

**Interfaces:**
- Consumes: `TaxType`, `EntityType`, `Party`, `Address` (existing/new).
- Produces:

```java
public record TaxesTotals(List<TaxTotals> taxes) {}
public record TaxTotals(TaxType taxType, Integer taxCategory, BigDecimal underlyingValue, BigDecimal taxAmount, Integer id) {}
public record OtherDeliveryNoteHeader(Address loadingAddress, Address deliveryAddress, Integer startShippingBranch, Integer completeShippingBranch) {}
public record Ship(String applicationId, LocalDate applicationDate, String doy, String shipId) {}
public record CorrelatedEntity(EntityType type, Party entityData) {}
public record ProvidersSignature(String SigningAuthor, String Signature, String EndToEndReferenceID) {}
public record ECRToken(String SigningAuthor, String SessionNumber) {}
```

- [ ] **Step 1: Write the failing test**

```java
package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.testing.RecordComponents;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceSupportRecordsTest {

    @Test
    void componentOrderMatchesXsd() {
        RecordComponents.assertNames(TaxesTotals.class, "taxes");
        RecordComponents.assertNames(TaxTotals.class, "taxType", "taxCategory", "underlyingValue", "taxAmount", "id");
        RecordComponents.assertNames(OtherDeliveryNoteHeader.class, "loadingAddress", "deliveryAddress", "startShippingBranch", "completeShippingBranch");
        RecordComponents.assertNames(Ship.class, "applicationId", "applicationDate", "doy", "shipId");
        RecordComponents.assertNames(CorrelatedEntity.class, "type", "entityData");
        RecordComponents.assertNames(ProvidersSignature.class, "SigningAuthor", "Signature", "EndToEndReferenceID");
        RecordComponents.assertNames(ECRToken.class, "SigningAuthor", "SessionNumber");
    }

    @Test
    void listComponentsAreDefensivelyCopiedAndNullPreserved() {
        var src = new java.util.ArrayList<>(List.of(new TaxTotals(null, null, null, BigDecimal.ONE, null)));
        var totals = new TaxesTotals(src);
        src.clear();
        assertEquals(1, totals.taxes().size());
        assertNull(new TaxesTotals(null).taxes());
        assertThrows(NullPointerException.class, () -> new TaxesTotals(java.util.Arrays.asList((TaxTotals) null)));
    }

    @Test
    void taxCategoryStoresRawCode() {
        var t = new TaxTotals(null, 18, null, BigDecimal.ONE, null);
        assertEquals(18, t.taxCategory());
    }

    @Test
    void equalityByValue() {
        assertEquals(new Ship("A", LocalDate.of(2026, 1, 2), "DOY", "S1"),
                     new Ship("A", LocalDate.of(2026, 1, 2), "DOY", "S1"));
    }
}
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=InvoiceSupportRecordsTest" test`
Expected: compilation failure.

- [ ] **Step 3: Implement the 7 records**

Each list component uses the guarded compact constructor from Global Constraints. Non-list records need no compact constructor.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=InvoiceSupportRecordsTest" test`
Expected: PASS.

---

## Task 7: Complete `InvoiceHeader` (24 → 31)

**Files:**
- Modify: `src/main/java/io/github/marinosagap/aade/mydata/model/InvoiceHeader.java`
- Modify: `src/test/java/io/github/marinosagap/aade/mydata/model/InvoiceHeaderTest.java` (existing parity test)

**Interfaces:**
- Consumes: `MovePurpose`, `SpecialInvoiceCategory`, `InvoiceVariationType`, `CorrelatedEntity`, `OtherDeliveryNoteHeader`, `ReverseDeliveryNotePurpose`, `ReceivingNotePurpose`.
- Produces: `InvoiceHeader` with 31 components in XSD order.

- [ ] **Step 1: Update the failing parity test**

In the existing header test, replace the expected component list with:

```java
RecordComponents.assertNames(InvoiceHeader.class,
    "series", "aa", "issueDate", "invoiceType", "vatPaymentSuspension", "currency",
    "exchangeRate", "correlatedInvoices", "selfPricing", "dispatchDate", "dispatchTime",
    "vehicleNumber", "movePurpose", "fuelInvoice", "specialInvoiceCategory",
    "invoiceVariationType", "otherCorrelatedEntities", "otherDeliveryNoteHeader",
    "isDeliveryNote", "otherMovePurposeTitle", "thirdPartyCollection",
    "multipleConnectedMarks", "tableAA", "totalCancelDeliveryOrders",
    "reverseDeliveryNote", "reverseDeliveryNotePurpose", "toWeigh",
    "receivingNotePurpose", "otherReceivingNotePurposeTitle", "nonObligatedRecipient",
    "withoutDigitalTransportTracking");
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=InvoiceHeaderTest" test`
Expected: FAIL — component list mismatch.

- [ ] **Step 3: Insert the 7 components at the exact XSD positions**

New components and types: `movePurpose` (`MovePurpose`, after `vehicleNumber`), `specialInvoiceCategory`, `invoiceVariationType`, `otherCorrelatedEntities` (`List<CorrelatedEntity>`), `otherDeliveryNoteHeader`, `reverseDeliveryNotePurpose`, `receivingNotePurpose`. Keep all existing components and their relative order. List component gets the guarded `List.copyOf` copy.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=InvoiceHeaderTest" test`
Expected: PASS.

---

## Task 8: Complete `InvoiceDetails` (21 → 33)

**Files:**
- Modify: `src/main/java/io/github/marinosagap/aade/mydata/model/InvoiceDetails.java`
- Modify: `src/test/java/io/github/marinosagap/aade/mydata/model/InvoiceDetailsTest.java`

**Interfaces:**
- Consumes: `RecType`, `FuelCode`, `UnitMeasurement`, `InvoiceDetailType`, `Ship`, `WithheldPercentCategory`, `StampDutyPercentCategory`, `FeesPercentCategory`, `OtherTaxesPercentCategory`, `MovePurpose`, plus `IncomeClassification` and `ExpenseClassification` from Task 10.
- Produces: `InvoiceDetails` with 33 components.
- **Execute Task 10 before this task** (the two list components need the classification records).

- [ ] **Step 1: Update the failing parity test**

```java
RecordComponents.assertNames(InvoiceDetails.class,
    "lineNumber", "recType", "TaricNo", "itemCode", "itemDescr", "fuelCode",
    "quantity", "measurementUnit", "invoiceDetailType", "netValue", "vatCategory",
    "vatAmount", "vatExemptionCategory", "dienergia", "discountOption",
    "withheldAmount", "withheldPercentCategory", "stampDutyAmount",
    "stampDutyPercentCategory", "feesAmount", "feesPercentCategory",
    "otherTaxesPercentCategory", "otherTaxesAmount", "deductionsAmount",
    "lineComments", "incomeClassification", "expensesClassification", "quantity15",
    "otherMeasurementUnitQuantity", "otherMeasurementUnitTitle", "notVAT195",
    "movePurposeLine", "otherMovePurposeLineTitle");
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=InvoiceDetailsTest" test`
Expected: FAIL.

- [ ] **Step 3: Insert the 12 components at XSD positions**

Types: `recType` `RecType`; `fuelCode` `FuelCode`; `measurementUnit` `UnitMeasurement`; `invoiceDetailType` `InvoiceDetailType`; `dienergia` `Ship`; `withheldPercentCategory` `WithheldPercentCategory`; `stampDutyPercentCategory` `StampDutyPercentCategory`; `feesPercentCategory` `FeesPercentCategory`; `otherTaxesPercentCategory` `OtherTaxesPercentCategory`; `incomeClassification` `List<IncomeClassification>`; `expensesClassification` `List<ExpenseClassification>`; `movePurposeLine` `MovePurpose`. Guarded `List.copyOf` on both lists. `movePurposeLine` reuses `MovePurpose` — same 1–20 code set.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=InvoiceDetailsTest" test`
Expected: PASS.

---

## Task 9: Complete `InvoiceSummary`, `PaymentMethodDetail`, `AadeBookInvoice`

**Files:**
- Modify: `.../model/InvoiceSummary.java`, `.../model/PaymentMethodDetail.java`, `.../model/AadeBookInvoice.java`
- Modify: their existing tests.

**Interfaces:**
- Consumes: `IncomeClassification`, `ExpenseClassification` (Task 10), `ProvidersSignature`, `ECRToken`, `TaxesTotals`, `TransmissionFailure`.
- Produces:
- **Execute Task 10 before this task.**
  - `InvoiceSummary` 10 components
  - `PaymentMethodDetail` 8 components
  - `AadeBookInvoice` 14 in-scope components (`taxesTotals` before `invoiceSummary`; `transmissionFailure` is `TransmissionFailure`)

- [ ] **Step 1: Update the failing parity tests**

```java
RecordComponents.assertNames(InvoiceSummary.class,
    "totalNetValue", "totalVatAmount", "totalWithheldAmount", "totalFeesAmount",
    "totalStampDutyAmount", "totalOtherTaxesAmount", "totalDeductionsAmount",
    "totalGrossValue", "incomeClassification", "expensesClassification");

RecordComponents.assertNames(PaymentMethodDetail.class,
    "type", "amount", "paymentMethodInfo", "tipAmount", "transactionId", "tid",
    "ProvidersSignature", "ECRToken");

RecordComponents.assertNames(AadeBookInvoice.class,
    "uid", "mark", "cancelledByMark", "authenticationCode", "transmissionFailure",
    "issuer", "counterpart", "invoiceHeader", "paymentMethods", "invoiceDetails",
    "taxesTotals", "invoiceSummary", "qrCodeUrl", "downloadingInvoiceUrl");
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=InvoiceSummaryTest,PaymentMethodDetailTest,AadeBookInvoiceTest" test`
Expected: FAIL.

- [ ] **Step 3: Implement the insertions**

- `InvoiceSummary`: add `incomeClassification` / `expensesClassification` (`List<…>`) after `totalGrossValue`.
- `PaymentMethodDetail`: add `ProvidersSignature` (`ProvidersSignature`) and `ECRToken` (`ECRToken`) at the end. Component names keep the capitalisation.
- `AadeBookInvoice`: change `transmissionFailure` from `Integer` to `TransmissionFailure`; insert `taxesTotals` (`TaxesTotals`) immediately **before** `invoiceSummary`. Do not add the Phase 3B fields.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=InvoiceSummaryTest,PaymentMethodDetailTest,AadeBookInvoiceTest" test`
Expected: PASS.

---

## Task 10: Classification records (8)

**Files:**
- Create: `.../model/classification/IncomeClassificationsDoc.java`
- Create: `.../model/classification/InvoiceIncomeClassification.java`
- Create: `.../model/classification/InvoiceIncomeClassificationDetail.java`
- Create: `.../model/classification/IncomeClassification.java`
- Create: `.../model/classification/ExpensesClassificationsDoc.java`
- Create: `.../model/classification/InvoiceExpensesClassification.java`
- Create: `.../model/classification/InvoiceExpensesClassificationDetail.java`
- Create: `.../model/classification/ExpenseClassification.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/model/classification/ClassificationRecordsTest.java`

**Interfaces:**
- Consumes: `TransactionMode`, classification enums, `VatCategory`, `VatExemptionCategory`.
- Produces:

```java
public record IncomeClassificationsDoc(List<InvoiceIncomeClassification> incomeInvoiceClassification) {}
public record InvoiceIncomeClassification(Long invoiceMark, Long classificationMark, String entityVatNumber,
        TransactionMode transactionMode, List<InvoiceIncomeClassificationDetail> invoicesIncomeClassificationDetails) {}
public record InvoiceIncomeClassificationDetail(Integer lineNumber, List<IncomeClassification> incomeClassificationDetailData) {}
public record IncomeClassification(IncomeClassificationType classificationType,
        IncomeClassificationCategory classificationCategory, BigDecimal amount, Integer id) {}

public record ExpensesClassificationsDoc(List<InvoiceExpensesClassification> expensesInvoiceClassification) {}
public record InvoiceExpensesClassification(Long invoiceMark, Long classificationMark, String entityVatNumber,
        TransactionMode transactionMode, List<InvoiceExpensesClassificationDetail> invoicesExpensesClassificationDetails,
        Integer classificationPostMode) {}
public record InvoiceExpensesClassificationDetail(Integer lineNumber, List<ExpenseClassification> expensesClassificationDetailData) {}
public record ExpenseClassification(ExpenseClassificationType classificationType,
        ExpenseClassificationCategory classificationCategory, BigDecimal amount, BigDecimal vatAmount,
        VatCategory vatCategory, VatExemptionCategory vatExemptionCategory, Integer id) {}
```

- [ ] **Step 1: Write the failing test**

Assert every component list with `RecordComponents.assertNames`, plus:

```java
@Test
void choiceFieldsMayBeSetTogetherAtRecordLevel() {
    var detail = new InvoiceIncomeClassificationDetail(1, List.of(
        new IncomeClassification(IncomeClassificationType.E3_561_001,
                IncomeClassificationCategory.CATEGORY_1_1, new BigDecimal("100.00"), 1)));
    var c = new InvoiceIncomeClassification(1L, null, null, TransactionMode.fromCode(1), List.of(detail));
    assertNotNull(c.transactionMode());
    assertEquals(1, c.invoicesIncomeClassificationDetails().size());
}

@Test
void listsAreGuarded() {
    assertNull(new IncomeClassificationsDoc(null).incomeInvoiceClassification());
    assertThrows(NullPointerException.class, () ->
        new ExpensesClassification(ExpenseClassificationType.E3_101, null, BigDecimal.ONE, null, null, null, null));
}
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=ClassificationRecordsTest" test`
Expected: compilation failure.

- [ ] **Step 3: Implement the 8 records**

Insert XSD order exactly as in the spec §8. Note `classificationMark` sits between `invoiceMark` and `entityVatNumber`. Guard every `List` component.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=ClassificationRecordsTest" test`
Expected: PASS.

---

## Task 11: Payment and cancellation records (4)

**Files:**
- Create: `.../model/PaymentMethodsDoc.java`, `.../model/InvoicePaymentMethod.java`
- Create: `.../model/CancelledInvoicesDoc.java`, `.../model/CancelledInvoice.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/model/PaymentAndCancellationRecordsTest.java`

**Interfaces:**
- Consumes: `PaymentMethodDetail`.
- Produces:

```java
public record PaymentMethodsDoc(List<InvoicePaymentMethod> paymentMethods) {}
public record InvoicePaymentMethod(Long invoiceMark, Long paymentMethodMark, String entityVatNumber,
        List<PaymentMethodDetail> paymentMethodDetails) {}
public record CancelledInvoicesDoc(List<CancelledInvoice> cancelledInvoice) {}
public record CancelledInvoice(Long invoiceMark, Long cancellationMark, LocalDate cancellationDate) {}
```

- [ ] **Step 1: Write the failing test**

Assert component names/order and guarded lists:

```java
RecordComponents.assertNames(PaymentMethodsDoc.class, "paymentMethods");
RecordComponents.assertNames(InvoicePaymentMethod.class,
    "invoiceMark", "paymentMethodMark", "entityVatNumber", "paymentMethodDetails");
RecordComponents.assertNames(CancelledInvoicesDoc.class, "cancelledInvoice");
RecordComponents.assertNames(CancelledInvoice.class,
    "invoiceMark", "cancellationMark", "cancellationDate");
assertNull(new PaymentMethodsDoc(null).paymentMethods());
assertNull(new CancelledInvoicesDoc(null).cancelledInvoice());
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=PaymentAndCancellationRecordsTest" test`
Expected: compilation failure.

- [ ] **Step 3: Implement the 4 records**

Guard both list components.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=PaymentAndCancellationRecordsTest" test`
Expected: PASS.

---

## Task 12: Request records (6)

**Files:**
- Create: `.../model/request/ContinuationToken.java`
- Create: `.../model/request/RequestedDoc.java`
- Create: `.../model/request/RequestedVatInfo.java`, `.../model/request/InvoiceVatDetail.java`
- Create: `.../model/request/RequestedE3Info.java`, `.../model/request/InvoiceE3Detail.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/model/request/RequestRecordsTest.java`

**Interfaces:**
- Consumes: `InvoicesDoc`, `CancelledInvoicesDoc`, `IncomeClassificationsDoc`, `ExpensesClassificationsDoc`, `PaymentMethodsDoc`.
- Produces: record declarations exactly as spec §11:
  - `ContinuationToken(String nextPartitionKey, String nextRowKey)`
  - `RequestedDoc(ContinuationToken continuationToken, InvoicesDoc invoicesDoc, CancelledInvoicesDoc cancelledInvoicesDoc, IncomeClassificationsDoc incomeClassificationsDoc, ExpensesClassificationsDoc expensesClassificationsDoc, PaymentMethodsDoc paymentMethodsDoc)`
  - `RequestedVatInfo(ContinuationToken continuationToken, List<InvoiceVatDetail> VatInfo)`
  - `InvoiceE3Detail(String V_Afm, String V_Mark, String vBook, Boolean IsCancelled, LocalDateTime IssueDate, String V_Class_Category, String V_Class_Type, BigDecimal V_Class_Value)`
  - `RequestedE3Info(ContinuationToken continuationToken, List<InvoiceE3Detail> E3Info)`
  - `InvoiceVatDetail(String Mark, Boolean IsCancelled, LocalDateTime IssueDate,` **39 components total** `)`

- [ ] **Step 1: Write the failing test**

```java
@Test
void invoiceVatDetailMatchesXsd() {
    RecordComponents.assertNames(InvoiceVatDetail.class,
        "Mark", "IsCancelled", "IssueDate",
        "Vat301", "Vat302", "Vat303", "Vat304", "Vat305", "Vat306",
        "Vat331", "Vat332", "Vat333", "Vat334", "Vat335", "Vat336",
        "Vat361", "Vat362", "Vat363", "Vat364", "Vat365", "Vat366",
        "Vat381", "Vat382", "Vat383", "Vat384", "Vat385", "Vat386",
        "Vat342", "Vat345", "Vat348", "Vat349", "Vat310",
        "Vat402", "Vat407", "Vat411", "Vat423", "Vat422",
        "VatUnclassified361", "VatUnclassified381");
    assertEquals(39, InvoiceVatDetail.class.getRecordComponents().length);
}

@Test
void requestedDocReusesDocumentWrappers() {
    RecordComponents.assertNames(RequestedDoc.class,
        "continuationToken", "invoicesDoc", "cancelledInvoicesDoc",
        "incomeClassificationsDoc", "expensesClassificationsDoc", "paymentMethodsDoc");
}

@Test
void requestedListsAreGuarded() {
    assertNull(new RequestedVatInfo(null, null).VatInfo());
    assertNull(new RequestedE3Info(null, null).E3Info());
}
```

Also assert `RequestedVatInfo`, `RequestedE3Info`, `InvoiceE3Detail`, `ContinuationToken` component names.

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=RequestRecordsTest" test`
Expected: compilation failure.

- [ ] **Step 3: Implement the 6 records**

Component names keep XSD capitalisation (`VatInfo`, `E3Info`, `Mark`, `IsCancelled`, `IssueDate`, `V_Afm`, …). Guard the three list components.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=RequestRecordsTest" test`
Expected: PASS.

---

## Task 13: Response records and status enum (7 + 1)

**Files:**
- Create: `.../model/response/ResponseDoc.java`, `.../model/response/AadeResponse.java`
- Create: `.../model/response/ResponseErrors.java`, `.../model/response/ResponseError.java`
- Create: `.../model/response/ReceptionProviders.java`, `.../model/response/ProviderInfo.java`, `.../model/response/ReceptionEmails.java`
- Create: `.../model/response/ResponseStatusCode.java`
- Create: `src/test/java/io/github/marinosagap/aade/mydata/model/response/ResponseRecordsTest.java`

**Interfaces:**
- Consumes: Task 1 helpers.
- Produces:

```java
public record ResponseDoc(List<AadeResponse> response) {}
public record AadeResponse(Integer index, String invoiceUid, Long invoiceMark, Long classificationMark,
        Long cancellationMark, Long paymentMethodMark, String authenticationCode,
        ReceptionProviders receptionProviders, ReceptionEmails receptionEmails, String qrUrl,
        ResponseErrors errors, ResponseStatusCode statusCode) {}
public record ResponseErrors(List<ResponseError> error) {}
public record ResponseError(String message, String code) {}
public record ReceptionProviders(List<ProviderInfo> ProviderInfo) {}
public record ProviderInfo(List<String> VATNumber) {}
public record ReceptionEmails(List<String> email) {}
```

- [ ] **Step 1: Write the failing test**

```java
@Test
void responseComponentOrder() {
    RecordComponents.assertNames(AadeResponse.class,
        "index", "invoiceUid", "invoiceMark", "classificationMark", "cancellationMark",
        "paymentMethodMark", "authenticationCode", "receptionProviders", "receptionEmails",
        "qrUrl", "errors", "statusCode");
    RecordComponents.assertNames(ResponseError.class, "message", "code");
    RecordComponents.assertNames(ProviderInfo.class, "VATNumber");
    RecordComponents.assertNames(ReceptionEmails.class, "email");
    RecordComponents.assertNames(ResponseErrors.class, "error");
}

@Test
void statusCodesMatchAade() {
    EnumAssertions.assertCodes(ResponseStatusCode.class,
        "Success", "ValidationError", "TechnicalError", "XMLSyntaxError");
    assertThrows(IllegalArgumentException.class, () -> ResponseStatusCode.fromCode("SystemError"));
}

@Test
void responseListsAreGuarded() {
    assertNull(new ResponseDoc(null).response());
    assertNull(new ResponseErrors(null).error());
    assertEquals(0, new ReceptionEmails(List.of()).email().size());
}
```

- [ ] **Step 2: Run to verify it fails**

Run: `mvn -q "-Dtest=ResponseRecordsTest" test`
Expected: compilation failure.

- [ ] **Step 3: Implement the 7 records and the enum**

`ResponseStatusCode` constants: `SUCCESS("Success")`, `VALIDATION_ERROR("ValidationError")`, `TECHNICAL_ERROR("TechnicalError")`, `XML_SYNTAX_ERROR("XMLSyntaxError")`. `SystemError` must not exist. `fromCode` is strict. Guard every list component. Do not add the Phase 3B response marks.

- [ ] **Step 4: Run to verify it passes**

Run: `mvn -q "-Dtest=ResponseRecordsTest" test`
Expected: PASS.

---

## Task 14: Coverage document

**Files:**
- Create: `docs/coverage.md`

**Interfaces:**
- Consumes: the type inventory from the spec.
- Produces: a status table per XSD type.

- [ ] **Step 1: Write `docs/coverage.md`**

One section per XSD file. Each row: XSD type → Java type → status (`Phase 2`, `Phase 3`, `Phase 3B`, `N/A`). Cover:

- `InvoicesDoc-v2.0.2.xsd`: `AadeBookInvoiceType` (Phase 3, minus 3 DGM fields), `InvoiceHeaderType` (Phase 3, 31/31), `InvoiceRowType` (Phase 3, 33/33), `InvoiceSummaryType` (Phase 3, 10/10), `PartyType`, `AddressType`, `ShipType`, `PaymentMethodDetailType` (8/8), `TaxTotalsType`, `EntityType`, `OtherDeliveryNoteHeaderType`, `ProviderSignatureType`, `ECRTokenType`; `DeliveryEventType` etc. → Phase 3B.
- `SimpleTypes-v2.0.2.xsd`: every `simpleType` → the enum that implements it, or `N/A` for the `AmountType`/`ExchangeRateType`/`DeductionsType` decimal aliases.
- `incomeClassification-v2.0.2.xsd`, `expensesClassification-v2.0.2.xsd`, `paymentMethods-v2.0.2.xsd`, `requestedInvoicesDoc-v2.0.2.xsd`, `RequestVatInfoResponse-v2.0.2.xsd`, `RequestE3InfoResponse-v2.0.2.xsd`, `response-v2.0.2.xsd`: all types → Phase 3.
- `TransportTypes-v2.0.2.xsd` and DGM/statement files → Phase 3B.

End with a "Deferred field list" section naming the three DGM fields on `AadeBookInvoice` and the response marks.

- [ ] **Step 2: Verify the table is complete**

Run: `mvn -q verify`
Expected: BUILD SUCCESS. (Docs do not affect the build.)

---

## Task 15: README roadmap, CHANGELOG, AGENTS update

**Files:**
- Modify: `README.md` (roadmap section)
- Modify: `CHANGELOG.md` (`[Unreleased]` section)
- Modify: `AGENTS.md` (phase map, if it lists phases)

**Interfaces:**
- Consumes: nothing.
- Produces: documentation that matches the spec's phase map.

- [ ] **Step 1: Update the README roadmap**

Set the phase list to: Phase 1 bootstrap, Phase 2 core invoice models, Phase 3 ERP-core model completeness, Phase 3B DGM + statements, Phase 4 StAX serialization + XSD validation, Phase 5 HTTP transport + config + auth, Phase 6 endpoints + results + exceptions, Phase 7 builders/ergonomics + release. Link `docs/coverage.md`.

- [ ] **Step 2: Add the CHANGELOG entry**

Under `[Unreleased]`: classification, payment, cancellation, requested-document and response models; completed invoice header/row/summary/payment fields; 21 enums; `docs/coverage.md`.

- [ ] **Step 3: Update AGENTS.md if it carries a phase table**

If `AGENTS.md` names the phases, apply the same map as Step 1; otherwise skip.

- [ ] **Step 4: Final verification**

Run: `mvn -q verify`
Expected: BUILD SUCCESS; dependency list still reports no runtime dependencies.

---

## Execution Notes

- **Ordering:** Task 10 (classification records) must precede Tasks 8 and 9, which reference `IncomeClassification`/`ExpenseClassification`. Either run Task 10 first or do 8/9/10 in one sitting. Every other task depends only on lower-numbered tasks.
- **Enum count check:** after Task 5, `model.enums` must contain 27 enums (6 from Phase 2 + 21 new).
- **No commits:** stop at `mvn verify`; the maintainer commits.
- **Proposed commits** (maintainer, when ready), one per logical group:
  - `test: add record/enum test helpers and vendored v2.0.2 XSDs`
  - `feat: add invoice, tax, mapping and classification enums`
  - `feat: complete core invoice records to full XSD coverage`
  - `feat: add classification, payment and cancellation models`
  - `feat: add requested-document and response models`
  - `docs: add XSD coverage matrix and refresh roadmap`
