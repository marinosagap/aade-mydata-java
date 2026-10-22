package io.github.marinosagap.aade.mydata.model.classification;

import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.TransactionMode;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import io.github.marinosagap.aade.mydata.model.enums.VatExemptionCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClassificationBuilderTest {

    private static final IncomeClassification INCOME_ROW = new IncomeClassification(
            IncomeClassificationType.E3_561_001,
            IncomeClassificationCategory.CATEGORY_1_1, BigDecimal.TEN, 1);
    private static final ExpenseClassification EXPENSE_ROW = new ExpenseClassification(
            ExpenseClassificationType.E3_102_001,
            ExpenseClassificationCategory.CATEGORY_2_1, BigDecimal.ONE,
            BigDecimal.ZERO, VatCategory.STANDARD_24,
            VatExemptionCategory.ARTICLE_2_3, 2);
    private static final InvoiceIncomeClassificationDetail INCOME_DETAIL =
            new InvoiceIncomeClassificationDetail(1, List.of(INCOME_ROW));
    private static final InvoiceExpensesClassificationDetail EXPENSE_DETAIL =
            new InvoiceExpensesClassificationDetail(2, List.of(EXPENSE_ROW));
    private static final InvoiceIncomeClassification INCOME_CLASS =
            new InvoiceIncomeClassification(100L, 99L, "123456789",
                    TransactionMode.REJECTION_DISAGREEMENT, List.of(INCOME_DETAIL));
    private static final InvoiceExpensesClassification EXPENSE_CLASS =
            new InvoiceExpensesClassification(200L, 199L, "987654321",
                    TransactionMode.REJECTION_AMOUNT_DEVIATION,
                    List.of(EXPENSE_DETAIL), 3);
    private static final IncomeClassificationsDoc INCOME_DOC =
            new IncomeClassificationsDoc(List.of(INCOME_CLASS));
    private static final ExpensesClassificationsDoc EXPENSE_DOC =
            new ExpensesClassificationsDoc(List.of(EXPENSE_CLASS));

    private static InvoiceIncomeClassificationDetail.Builder fullIncomeDetailBuilder() {
        return InvoiceIncomeClassificationDetail.builder()
                .lineNumber(1)
                .addIncomeClassificationDetailData(INCOME_ROW);
    }

    private static InvoiceIncomeClassification.Builder fullIncomeClassBuilder() {
        return InvoiceIncomeClassification.builder()
                .invoiceMark(100L)
                .classificationMark(99L)
                .entityVatNumber("123456789")
                .transactionMode(TransactionMode.REJECTION_DISAGREEMENT)
                .addInvoicesIncomeClassificationDetail(INCOME_DETAIL);
    }

    private static InvoiceExpensesClassificationDetail.Builder fullExpenseDetailBuilder() {
        return InvoiceExpensesClassificationDetail.builder()
                .lineNumber(2)
                .addExpensesClassificationDetailData(EXPENSE_ROW);
    }

    private static InvoiceExpensesClassification.Builder fullExpenseClassBuilder() {
        return InvoiceExpensesClassification.builder()
                .invoiceMark(200L)
                .classificationMark(199L)
                .entityVatNumber("987654321")
                .transactionMode(TransactionMode.REJECTION_AMOUNT_DEVIATION)
                .addInvoicesExpensesClassificationDetail(EXPENSE_DETAIL)
                .classificationPostMode(3);
    }

    @Test
    void incomeDocumentMapsAllComponents() {
        IncomeClassificationsDoc built = IncomeClassificationsDoc.builder()
                .addIncomeInvoiceClassification(INCOME_CLASS)
                .build();

        assertEquals(INCOME_DOC, built);
    }

    @Test
    void invoiceIncomeClassificationMapsAllComponents() {
        assertEquals(INCOME_CLASS, fullIncomeClassBuilder().build());
    }

    @Test
    void incomeDetailMapsAllComponents() {
        assertEquals(INCOME_DETAIL, fullIncomeDetailBuilder().build());
    }

    @Test
    void expenseDocumentMapsAllComponents() {
        ExpensesClassificationsDoc built = ExpensesClassificationsDoc.builder()
                .addExpensesInvoiceClassification(EXPENSE_CLASS)
                .build();

        assertEquals(EXPENSE_DOC, built);
    }

    @Test
    void invoiceExpensesClassificationMapsAllComponents() {
        assertEquals(EXPENSE_CLASS, fullExpenseClassBuilder().build());
    }

    @Test
    void expenseDetailMapsAllComponents() {
        assertEquals(EXPENSE_DETAIL, fullExpenseDetailBuilder().build());
    }

    @Test
    void classificationListSettersCopyTheirInputs() {
        var incomeDocs = new ArrayList<>(List.of(INCOME_CLASS));
        var incomeClasses = new ArrayList<>(List.of(INCOME_DETAIL));
        var incomeRows = new ArrayList<>(List.of(INCOME_ROW));
        var expenseDocs = new ArrayList<>(List.of(EXPENSE_CLASS));
        var expenseClasses = new ArrayList<>(List.of(EXPENSE_DETAIL));
        var expenseRows = new ArrayList<>(List.of(EXPENSE_ROW));

        IncomeClassificationsDoc incomeDoc = IncomeClassificationsDoc.builder()
                .incomeInvoiceClassification(incomeDocs).build();
        InvoiceIncomeClassification incomeClass = InvoiceIncomeClassification.builder()
                .invoicesIncomeClassificationDetails(incomeClasses).build();
        InvoiceIncomeClassificationDetail incomeDetail =
                InvoiceIncomeClassificationDetail.builder()
                        .incomeClassificationDetailData(incomeRows).build();
        ExpensesClassificationsDoc expenseDoc = ExpensesClassificationsDoc.builder()
                .expensesInvoiceClassification(expenseDocs).build();
        InvoiceExpensesClassification expenseClass = InvoiceExpensesClassification.builder()
                .invoicesExpensesClassificationDetails(expenseClasses).build();
        InvoiceExpensesClassificationDetail expenseDetail =
                InvoiceExpensesClassificationDetail.builder()
                        .expensesClassificationDetailData(expenseRows).build();

        incomeDocs.clear();
        incomeClasses.clear();
        incomeRows.clear();
        expenseDocs.clear();
        expenseClasses.clear();
        expenseRows.clear();

        assertEquals(List.of(INCOME_CLASS), incomeDoc.incomeInvoiceClassification());
        assertEquals(List.of(INCOME_DETAIL),
                incomeClass.invoicesIncomeClassificationDetails());
        assertEquals(List.of(INCOME_ROW), incomeDetail.incomeClassificationDetailData());
        assertEquals(List.of(EXPENSE_CLASS), expenseDoc.expensesInvoiceClassification());
        assertEquals(List.of(EXPENSE_DETAIL),
                expenseClass.invoicesExpensesClassificationDetails());
        assertEquals(List.of(EXPENSE_ROW), expenseDetail.expensesClassificationDetailData());
    }

    @Test
    void classificationListSettersRejectNullLists() {
        assertThrows(NullPointerException.class,
                () -> IncomeClassificationsDoc.builder().incomeInvoiceClassification(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceIncomeClassification.builder()
                        .invoicesIncomeClassificationDetails(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceIncomeClassificationDetail.builder()
                        .incomeClassificationDetailData(null));
        assertThrows(NullPointerException.class,
                () -> ExpensesClassificationsDoc.builder()
                        .expensesInvoiceClassification(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceExpensesClassification.builder()
                        .invoicesExpensesClassificationDetails(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceExpensesClassificationDetail.builder()
                        .expensesClassificationDetailData(null));
    }

    @Test
    void classificationAddMethodsRejectNullElements() {
        assertThrows(NullPointerException.class,
                () -> IncomeClassificationsDoc.builder().addIncomeInvoiceClassification(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceIncomeClassification.builder()
                        .addInvoicesIncomeClassificationDetail(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceIncomeClassificationDetail.builder()
                        .addIncomeClassificationDetailData(null));
        assertThrows(NullPointerException.class,
                () -> ExpensesClassificationsDoc.builder()
                        .addExpensesInvoiceClassification(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceExpensesClassification.builder()
                        .addInvoicesExpensesClassificationDetail(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceExpensesClassificationDetail.builder()
                        .addExpensesClassificationDetailData(null));
    }

    @Test
    void emptyBuildersLeaveAllComponentsNull() {
        assertEquals(new IncomeClassificationsDoc(null),
                IncomeClassificationsDoc.builder().build());
        assertEquals(new InvoiceIncomeClassification(null, null, null, null, null),
                InvoiceIncomeClassification.builder().build());
        assertEquals(new InvoiceIncomeClassificationDetail(null, null),
                InvoiceIncomeClassificationDetail.builder().build());
        assertEquals(new ExpensesClassificationsDoc(null),
                ExpensesClassificationsDoc.builder().build());
        assertEquals(new InvoiceExpensesClassification(null, null, null, null, null, null),
                InvoiceExpensesClassification.builder().build());
        assertEquals(new InvoiceExpensesClassificationDetail(null, null),
                InvoiceExpensesClassificationDetail.builder().build());
    }

    @Test
    void buildTwiceProducesEqualRecords() {
        var incomeDoc = IncomeClassificationsDoc.builder()
                .addIncomeInvoiceClassification(INCOME_CLASS);
        assertEquals(incomeDoc.build(), incomeDoc.build());

        var incomeClass = fullIncomeClassBuilder();
        assertEquals(incomeClass.build(), incomeClass.build());

        var incomeDetail = fullIncomeDetailBuilder();
        assertEquals(incomeDetail.build(), incomeDetail.build());

        var expenseDoc = ExpensesClassificationsDoc.builder()
                .addExpensesInvoiceClassification(EXPENSE_CLASS);
        assertEquals(expenseDoc.build(), expenseDoc.build());

        var expenseClass = fullExpenseClassBuilder();
        assertEquals(expenseClass.build(), expenseClass.build());

        var expenseDetail = fullExpenseDetailBuilder();
        assertEquals(expenseDetail.build(), expenseDetail.build());
    }

    @Test
    void classificationBuildersCanBeReusedWithoutChangingEarlierResults() {
        var incomeDoc = IncomeClassificationsDoc.builder()
                .addIncomeInvoiceClassification(INCOME_CLASS);
        IncomeClassificationsDoc firstIncomeDoc = incomeDoc.build();
        incomeDoc.addIncomeInvoiceClassification(INCOME_CLASS);
        assertEquals(INCOME_DOC, firstIncomeDoc);

        var incomeClass = fullIncomeClassBuilder();
        InvoiceIncomeClassification firstIncomeClass = incomeClass.build();
        incomeClass.invoiceMark(101L);
        assertEquals(INCOME_CLASS, firstIncomeClass);

        var incomeDetail = fullIncomeDetailBuilder();
        InvoiceIncomeClassificationDetail firstIncomeDetail = incomeDetail.build();
        incomeDetail.lineNumber(2);
        assertEquals(INCOME_DETAIL, firstIncomeDetail);

        var expenseDoc = ExpensesClassificationsDoc.builder()
                .addExpensesInvoiceClassification(EXPENSE_CLASS);
        ExpensesClassificationsDoc firstExpenseDoc = expenseDoc.build();
        expenseDoc.addExpensesInvoiceClassification(EXPENSE_CLASS);
        assertEquals(EXPENSE_DOC, firstExpenseDoc);

        var expenseClass = fullExpenseClassBuilder();
        InvoiceExpensesClassification firstExpenseClass = expenseClass.build();
        expenseClass.invoiceMark(201L);
        assertEquals(EXPENSE_CLASS, firstExpenseClass);

        var expenseDetail = fullExpenseDetailBuilder();
        InvoiceExpensesClassificationDetail firstExpenseDetail = expenseDetail.build();
        expenseDetail.lineNumber(3);
        assertEquals(EXPENSE_DETAIL, firstExpenseDetail);
    }
}