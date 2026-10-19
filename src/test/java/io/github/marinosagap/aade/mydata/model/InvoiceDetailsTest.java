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
import io.github.marinosagap.aade.mydata.model.enums.UnitMeasurement;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import io.github.marinosagap.aade.mydata.model.enums.VatExemptionCategory;
import io.github.marinosagap.aade.mydata.model.enums.WithheldPercentCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceDetailsTest {

    @Test
    void componentNamesMatchXsdOrder() {
        assertArrayEquals(new String[]{
                "lineNumber", "recType", "TaricNo", "itemCode", "itemDescr", "fuelCode",
                "quantity", "measurementUnit", "invoiceDetailType", "netValue", "vatCategory",
                "vatAmount", "vatExemptionCategory", "dienergia", "discountOption",
                "withheldAmount", "withheldPercentCategory", "stampDutyAmount",
                "stampDutyPercentCategory", "feesAmount", "feesPercentCategory",
                "otherTaxesPercentCategory", "otherTaxesAmount", "deductionsAmount",
                "lineComments", "incomeClassification", "expensesClassification", "quantity15",
                "otherMeasurementUnitQuantity", "otherMeasurementUnitTitle", "notVAT195",
                "movePurposeLine", "otherMovePurposeLineTitle"}, AddressTest.names(InvoiceDetails.class));
    }

    @Test
    void componentTypesMatchXsd() {
        assertArrayEquals(new Class<?>[]{
                Integer.class, RecType.class, String.class, String.class, String.class,
                FuelCode.class, BigDecimal.class, UnitMeasurement.class, InvoiceDetailType.class,
                BigDecimal.class, VatCategory.class, BigDecimal.class, VatExemptionCategory.class,
                Ship.class, Boolean.class, BigDecimal.class, WithheldPercentCategory.class,
                BigDecimal.class, StampDutyPercentCategory.class, BigDecimal.class,
                FeesPercentCategory.class, OtherTaxesPercentCategory.class, BigDecimal.class,
                BigDecimal.class, String.class, List.class, List.class, BigDecimal.class,
                Integer.class, String.class, Boolean.class, MovePurpose.class, String.class},
                AddressTest.types(InvoiceDetails.class));
    }

    @Test
    void preservesTaricNoCapitalisation() {
        assertEquals("TaricNo", InvoiceDetails.class.getRecordComponents()[2].getName());
    }

    @Test
    void defensivelyCopiesClassifications() {
        var income = new ArrayList<IncomeClassification>();
        income.add(new IncomeClassification(IncomeClassificationType.E3_561_001,
                IncomeClassificationCategory.CATEGORY_1_1, BigDecimal.ONE, null));
        var expenses = new ArrayList<ExpenseClassification>();
        expenses.add(new ExpenseClassification(ExpenseClassificationType.E3_101,
                ExpenseClassificationCategory.CATEGORY_2_1, BigDecimal.ONE, null, null, null, null));
        var line = new InvoiceDetails(1, null, null, null, null, null, null, null, null,
                BigDecimal.ONE, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, income, expenses, null, null, null, null, null, null);
        income.clear();
        expenses.clear();
        assertEquals(1, line.incomeClassification().size());
        assertEquals(1, line.expensesClassification().size());
        assertThrows(UnsupportedOperationException.class, () -> line.incomeClassification().clear());
        assertThrows(UnsupportedOperationException.class, () -> line.expensesClassification().clear());
    }

    @Test
    void permitsAllNulls() {
        var line = new InvoiceDetails(
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null, null);
        assertDoesNotThrow(line::hashCode);
        assertNull(line.incomeClassification());
        assertNull(line.expensesClassification());
    }
}
