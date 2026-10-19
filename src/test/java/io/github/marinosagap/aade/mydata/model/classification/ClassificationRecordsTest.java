package io.github.marinosagap.aade.mydata.model.classification;

import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.TransactionMode;
import io.github.marinosagap.aade.mydata.testing.RecordComponents;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClassificationRecordsTest {

    @Test
    void componentOrderMatchesXsd() {
        RecordComponents.assertNames(IncomeClassificationsDoc.class, "incomeInvoiceClassification");
        RecordComponents.assertNames(InvoiceIncomeClassification.class,
                "invoiceMark", "classificationMark", "entityVatNumber", "transactionMode",
                "invoicesIncomeClassificationDetails");
        RecordComponents.assertNames(InvoiceIncomeClassificationDetail.class,
                "lineNumber", "incomeClassificationDetailData");
        RecordComponents.assertNames(IncomeClassification.class,
                "classificationType", "classificationCategory", "amount", "id");

        RecordComponents.assertNames(ExpensesClassificationsDoc.class, "expensesInvoiceClassification");
        RecordComponents.assertNames(InvoiceExpensesClassification.class,
                "invoiceMark", "classificationMark", "entityVatNumber", "transactionMode",
                "invoicesExpensesClassificationDetails", "classificationPostMode");
        RecordComponents.assertNames(InvoiceExpensesClassificationDetail.class,
                "lineNumber", "expensesClassificationDetailData");
        RecordComponents.assertNames(ExpenseClassification.class,
                "classificationType", "classificationCategory", "amount", "vatAmount",
                "vatCategory", "vatExemptionCategory", "id");
    }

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
        assertNull(new ExpensesClassificationsDoc(null).expensesInvoiceClassification());
        assertNull(new InvoiceIncomeClassificationDetail(null, null).incomeClassificationDetailData());
        assertNull(new InvoiceExpensesClassificationDetail(null, null).expensesClassificationDetailData());
        assertThrows(NullPointerException.class, () ->
                new IncomeClassificationsDoc(Arrays.asList((InvoiceIncomeClassification) null)));

        var src = new ArrayList<>(List.of(
                new IncomeClassification(IncomeClassificationType.E3_561_001,
                        IncomeClassificationCategory.CATEGORY_1_1, BigDecimal.ONE, null)));
        var doc = new IncomeClassificationsDoc(new ArrayList<>(List.of(
                new InvoiceIncomeClassification(1L, null, null, null,
                        new ArrayList<>(List.of(new InvoiceIncomeClassificationDetail(1, src)))))));
        src.clear();
        assertEquals(1, doc.incomeInvoiceClassification().getFirst()
                .invoicesIncomeClassificationDetails().getFirst()
                .incomeClassificationDetailData().size());
        assertThrows(UnsupportedOperationException.class,
                () -> doc.incomeInvoiceClassification().clear());
    }

    @Test
    void expenseClassificationKeepsOptionalVatFields() {
        var e = new ExpenseClassification(ExpenseClassificationType.E3_101,
                ExpenseClassificationCategory.CATEGORY_2_1, new BigDecimal("50.00"),
                new BigDecimal("12.00"), null, null, 7);
        assertEquals(7, e.id());
        assertNull(e.vatCategory());
    }
}
