package io.github.marinosagap.aade.mydata.model.enums;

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
