package io.github.marinosagap.aade.mydata.model.enums;

import io.github.marinosagap.aade.mydata.testing.EnumAssertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class TaxAndFuelEnumsTest {

    @Test
    void withheldPercentCategoryCodes() {
        EnumAssertions.assertCodes(WithheldPercentCategory.class,
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18);
    }

    @Test
    void stampDutyPercentCategoryCodes() {
        EnumAssertions.assertCodes(StampDutyPercentCategory.class, 1, 2, 3, 4);
    }

    @Test
    void feesPercentCategoryCodes() {
        EnumAssertions.assertCodes(FeesPercentCategory.class,
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22);
    }

    @Test
    void otherTaxesPercentCategoryCodes() {
        EnumAssertions.assertCodes(OtherTaxesPercentCategory.class,
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30);
    }

    @Test
    void taxTypeCodes() {
        EnumAssertions.assertCodes(TaxType.class, 1, 2, 3, 4, 5);
    }

    @Test
    void fuelCodeCodesAreSparse() {
        EnumAssertions.assertCodes(FuelCode.class,
                10, 11, 12, 13, 14, 15, 20, 21, 30, 31, 32, 33, 34, 35, 36, 37, 38, 40, 41, 42, 43, 44, 50, 60, 61, 70, 71, 72, 999);
    }

    @Test
    void sparseFuelCodeRejectsGaps() {
        assertThrows(IllegalArgumentException.class, () -> FuelCode.fromCode(16));
        assertThrows(IllegalArgumentException.class, () -> FuelCode.fromCode(39));
    }
}
