package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.classification.ExpenseClassification;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassification;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.FeesPercentCategory;
import io.github.marinosagap.aade.mydata.model.enums.FuelCode;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceDetailType;
import io.github.marinosagap.aade.mydata.model.enums.MovePurpose;
import io.github.marinosagap.aade.mydata.model.enums.OtherTaxesPercentCategory;
import io.github.marinosagap.aade.mydata.model.enums.RecType;
import io.github.marinosagap.aade.mydata.model.enums.StampDutyPercentCategory;
import io.github.marinosagap.aade.mydata.model.enums.TaxType;
import io.github.marinosagap.aade.mydata.model.enums.UnitMeasurement;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import io.github.marinosagap.aade.mydata.model.enums.VatExemptionCategory;
import io.github.marinosagap.aade.mydata.model.enums.WithheldPercentCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceLineBuilderTest {

    private static final Ship SHIP = new Ship(
            "APP-1", LocalDate.of(2026, 1, 2), "DOY", "SHIP-1");
    private static final IncomeClassification INCOME = new IncomeClassification(
            IncomeClassificationType.E3_561_001,
            IncomeClassificationCategory.CATEGORY_1_1, BigDecimal.TEN, 1);
    private static final ExpenseClassification EXPENSE = new ExpenseClassification(
            ExpenseClassificationType.E3_102_001,
            ExpenseClassificationCategory.CATEGORY_2_1, BigDecimal.ONE,
            BigDecimal.ZERO, VatCategory.STANDARD_24,
            VatExemptionCategory.ARTICLE_2_3, 2);
    private static final InvoiceDetails LINE = new InvoiceDetails(
            1, RecType.FEE_LINE_WITH_VAT, "TARIC", "ITEM", "Item description",
            FuelCode.BENZINE_95, BigDecimal.ONE, UnitMeasurement.PIECES,
            InvoiceDetailType.THIRD_PARTY_SALES_SETTLEMENT,
            new BigDecimal("10.00"), VatCategory.STANDARD_24,
            new BigDecimal("2.40"), VatExemptionCategory.ARTICLE_2_3, SHIP, true,
            new BigDecimal("0.50"), WithheldPercentCategory.INTEREST_15,
            new BigDecimal("0.10"), StampDutyPercentCategory.ONE_POINT_TWO_PERCENT,
            new BigDecimal("0.20"), FeesPercentCategory.MONTHLY_BILL_UP_TO_50_12,
            OtherTaxesPercentCategory.FIRE_INSURANCE_A1_20,
            new BigDecimal("0.30"), new BigDecimal("0.40"), "Line comment",
            List.of(INCOME), List.of(EXPENSE), new BigDecimal("0.15"), 3,
            "Box", true, MovePurpose.SALE, "Other line move");
    private static final InvoiceSummary SUMMARY = new InvoiceSummary(
            new BigDecimal("10.00"), new BigDecimal("2.40"),
            new BigDecimal("0.50"), new BigDecimal("0.20"),
            new BigDecimal("0.10"), new BigDecimal("0.30"),
            new BigDecimal("0.40"), new BigDecimal("12.90"),
            List.of(INCOME), List.of(EXPENSE));
    private static final TaxTotals TAX = new TaxTotals(
            TaxType.FEE, 1, BigDecimal.ONE, new BigDecimal("0.20"), 1);

    private static InvoiceDetails.Builder fullDetailsBuilder() {
        return InvoiceDetails.builder()
                .lineNumber(1)
                .recType(RecType.FEE_LINE_WITH_VAT)
                .taricNo("TARIC")
                .itemCode("ITEM")
                .itemDescr("Item description")
                .fuelCode(FuelCode.BENZINE_95)
                .quantity(BigDecimal.ONE)
                .measurementUnit(UnitMeasurement.PIECES)
                .invoiceDetailType(InvoiceDetailType.THIRD_PARTY_SALES_SETTLEMENT)
                .netValue(new BigDecimal("10.00"))
                .vatCategory(VatCategory.STANDARD_24)
                .vatAmount(new BigDecimal("2.40"))
                .vatExemptionCategory(VatExemptionCategory.ARTICLE_2_3)
                .dienergia(SHIP)
                .discountOption(true)
                .withheldAmount(new BigDecimal("0.50"))
                .withheldPercentCategory(WithheldPercentCategory.INTEREST_15)
                .stampDutyAmount(new BigDecimal("0.10"))
                .stampDutyPercentCategory(StampDutyPercentCategory.ONE_POINT_TWO_PERCENT)
                .feesAmount(new BigDecimal("0.20"))
                .feesPercentCategory(FeesPercentCategory.MONTHLY_BILL_UP_TO_50_12)
                .otherTaxesPercentCategory(OtherTaxesPercentCategory.FIRE_INSURANCE_A1_20)
                .otherTaxesAmount(new BigDecimal("0.30"))
                .deductionsAmount(new BigDecimal("0.40"))
                .lineComments("Line comment")
                .addIncomeClassification(INCOME)
                .addExpenseClassification(EXPENSE)
                .quantity15(new BigDecimal("0.15"))
                .otherMeasurementUnitQuantity(3)
                .otherMeasurementUnitTitle("Box")
                .notVat195(true)
                .movePurposeLine(MovePurpose.SALE)
                .otherMovePurposeLineTitle("Other line move");
    }

    private static InvoiceSummary.Builder fullSummaryBuilder() {
        return InvoiceSummary.builder()
                .totalNetValue(new BigDecimal("10.00"))
                .totalVatAmount(new BigDecimal("2.40"))
                .totalWithheldAmount(new BigDecimal("0.50"))
                .totalFeesAmount(new BigDecimal("0.20"))
                .totalStampDutyAmount(new BigDecimal("0.10"))
                .totalOtherTaxesAmount(new BigDecimal("0.30"))
                .totalDeductionsAmount(new BigDecimal("0.40"))
                .totalGrossValue(new BigDecimal("12.90"))
                .addIncomeClassification(INCOME)
                .addExpenseClassification(EXPENSE);
    }

    private static TaxTotals.Builder fullTaxTotalBuilder() {
        return TaxTotals.builder()
                .taxType(TaxType.FEE)
                .taxCategory(1)
                .underlyingValue(BigDecimal.ONE)
                .taxAmount(new BigDecimal("0.20"))
                .id(1);
    }

    private static IncomeClassification.Builder fullIncomeBuilder() {
        return IncomeClassification.builder()
                .classificationType(IncomeClassificationType.E3_561_001)
                .classificationCategory(IncomeClassificationCategory.CATEGORY_1_1)
                .amount(BigDecimal.TEN)
                .id(1);
    }

    private static ExpenseClassification.Builder fullExpenseBuilder() {
        return ExpenseClassification.builder()
                .classificationType(ExpenseClassificationType.E3_102_001)
                .classificationCategory(ExpenseClassificationCategory.CATEGORY_2_1)
                .amount(BigDecimal.ONE)
                .vatAmount(BigDecimal.ZERO)
                .vatCategory(VatCategory.STANDARD_24)
                .vatExemptionCategory(VatExemptionCategory.ARTICLE_2_3)
                .id(2);
    }

    @Test
    void invoiceDetailsMapsAllComponents() {
        assertEquals(LINE, fullDetailsBuilder().build());
    }

    @Test
    void invoiceDetailsUsesLowerCamelForXsdNames() {
        InvoiceDetails built = InvoiceDetails.builder()
                .taricNo("T1")
                .notVat195(true)
                .build();

        assertEquals("T1", built.TaricNo());
        assertEquals(true, built.notVAT195());
    }

    @Test
    void invoiceDetailsCopiesClassificationLists() {
        var income = new ArrayList<>(List.of(INCOME));
        var expenses = new ArrayList<>(List.of(EXPENSE));

        InvoiceDetails built = InvoiceDetails.builder()
                .incomeClassification(income)
                .expensesClassification(expenses)
                .build();

        income.clear();
        expenses.clear();

        assertEquals(List.of(INCOME), built.incomeClassification());
        assertEquals(List.of(EXPENSE), built.expensesClassification());
    }

    @Test
    void invoiceDetailsRejectsNullClassificationElements() {
        assertThrows(NullPointerException.class,
                () -> InvoiceDetails.builder().addIncomeClassification(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceDetails.builder().addExpenseClassification(null));
    }

    @Test
    void invoiceDetailsRejectsNullLists() {
        assertThrows(NullPointerException.class,
                () -> InvoiceDetails.builder().incomeClassification(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceDetails.builder().expensesClassification(null));
    }

    @Test
    void invoiceDetailsOmittedListsStayNull() {
        InvoiceDetails built = InvoiceDetails.builder().lineNumber(1).build();

        assertNull(built.incomeClassification());
        assertNull(built.expensesClassification());
    }

    @Test
    void invoiceSummaryMapsAllComponents() {
        assertEquals(SUMMARY, fullSummaryBuilder().build());
    }

    @Test
    void invoiceSummaryCopiesClassificationLists() {
        var income = new ArrayList<>(List.of(INCOME));
        var expenses = new ArrayList<>(List.of(EXPENSE));

        InvoiceSummary built = InvoiceSummary.builder()
                .incomeClassification(income)
                .expensesClassification(expenses)
                .build();

        income.clear();
        expenses.clear();

        assertEquals(List.of(INCOME), built.incomeClassification());
        assertEquals(List.of(EXPENSE), built.expensesClassification());
    }

    @Test
    void invoiceSummaryRejectsNullLists() {
        assertThrows(NullPointerException.class,
                () -> InvoiceSummary.builder().incomeClassification(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceSummary.builder().expensesClassification(null));
    }

    @Test
    void taxesTotalsAndTaxTotalsMapAllComponents() {
        TaxesTotals taxes = TaxesTotals.builder().addTax(TAX).build();

        assertEquals(new TaxesTotals(List.of(TAX)), taxes);
        assertEquals(TAX, fullTaxTotalBuilder().build());
    }

    @Test
    void taxesTotalsCopiesTaxList() {
        var source = new ArrayList<>(List.of(TAX));

        TaxesTotals built = TaxesTotals.builder().taxes(source).build();
        source.clear();

        assertEquals(List.of(TAX), built.taxes());
    }

    @Test
    void taxesTotalsRejectsNullTaxes() {
        assertThrows(NullPointerException.class,
                () -> TaxesTotals.builder().addTax(null));
        assertThrows(NullPointerException.class,
                () -> TaxesTotals.builder().taxes(null));
    }

    @Test
    void classificationRowsMapAllComponents() {
        assertEquals(INCOME, fullIncomeBuilder().build());
        assertEquals(EXPENSE, fullExpenseBuilder().build());
    }

    @Test
    void emptyBuildersLeaveAllComponentsNull() {
        InvoiceDetails emptyDetails = new InvoiceDetails(
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null,
                null, null, null);
        InvoiceSummary emptySummary = new InvoiceSummary(
                null, null, null, null, null, null, null, null, null, null);
        TaxTotals emptyTax = new TaxTotals(null, null, null, null, null);
        IncomeClassification emptyIncome = new IncomeClassification(
                null, null, null, null);
        ExpenseClassification emptyExpense = new ExpenseClassification(
                null, null, null, null, null, null, null);

        assertEquals(emptyDetails, InvoiceDetails.builder().build());
        assertEquals(emptySummary, InvoiceSummary.builder().build());
        assertEquals(new TaxesTotals(null), TaxesTotals.builder().build());
        assertEquals(emptyTax, TaxTotals.builder().build());
        assertEquals(emptyIncome, IncomeClassification.builder().build());
        assertEquals(emptyExpense, ExpenseClassification.builder().build());
    }

    @Test
    void buildTwiceProducesEqualRecords() {
        var details = fullDetailsBuilder();
        assertEquals(details.build(), details.build());

        var summary = fullSummaryBuilder();
        assertEquals(summary.build(), summary.build());

        var taxes = TaxesTotals.builder().addTax(TAX);
        assertEquals(taxes.build(), taxes.build());

        var tax = fullTaxTotalBuilder();
        assertEquals(tax.build(), tax.build());

        var income = fullIncomeBuilder();
        assertEquals(income.build(), income.build());

        var expense = fullExpenseBuilder();
        assertEquals(expense.build(), expense.build());
    }

    @Test
    void lineBuildersCanBeReusedWithoutChangingEarlierResults() {
        var details = fullDetailsBuilder();
        InvoiceDetails firstDetails = details.build();
        details.itemDescr("Other");
        assertEquals(LINE, firstDetails);

        var summary = fullSummaryBuilder();
        InvoiceSummary firstSummary = summary.build();
        summary.totalNetValue(BigDecimal.ZERO);
        assertEquals(SUMMARY, firstSummary);

        var taxes = TaxesTotals.builder().addTax(TAX);
        TaxesTotals firstTaxes = taxes.build();
        taxes.addTax(TAX);
        assertEquals(new TaxesTotals(List.of(TAX)), firstTaxes);

        var tax = fullTaxTotalBuilder();
        TaxTotals firstTax = tax.build();
        tax.id(2);
        assertEquals(TAX, firstTax);

        var income = fullIncomeBuilder();
        IncomeClassification firstIncome = income.build();
        income.id(2);
        assertEquals(INCOME, firstIncome);

        var expense = fullExpenseBuilder();
        ExpenseClassification firstExpense = expense.build();
        expense.id(3);
        assertEquals(EXPENSE, firstExpense);
    }
}
