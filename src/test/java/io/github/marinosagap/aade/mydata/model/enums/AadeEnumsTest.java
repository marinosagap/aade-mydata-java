package io.github.marinosagap.aade.mydata.model.enums;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Map.entry;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AadeEnumsTest {

    @Test
    void invoiceTypeCodesAreExact() {
        var expected = Map.ofEntries(
                entry("SALE_INVOICE", "1.1"),
                entry("SALE_INTRA_EU", "1.2"),
                entry("SALE_THIRD_COUNTRY", "1.3"),
                entry("SALE_ON_BEHALF_OF_THIRD_PARTY", "1.4"),
                entry("SALE_THIRD_PARTY_SETTLEMENT", "1.5"),
                entry("SALE_SUPPLEMENTARY", "1.6"),
                entry("SERVICE_INVOICE", "2.1"),
                entry("SERVICE_INTRA_EU", "2.2"),
                entry("SERVICE_THIRD_COUNTRY", "2.3"),
                entry("SERVICE_SUPPLEMENTARY", "2.4"),
                entry("TITLE_OF_ACQUISITION", "3.1"),
                entry("TITLE_OF_ACQUISITION_REFUSED", "3.2"),
                entry("CODE_4", "4"),
                entry("CREDIT_NOTE_LINKED", "5.1"),
                entry("CREDIT_NOTE_UNLINKED", "5.2"),
                entry("SELF_DELIVERY", "6.1"),
                entry("SELF_USE", "6.2"),
                entry("CONTRACT_INCOME", "7.1"),
                entry("RENT_INCOME", "8.1"),
                entry("CLIMATE_RESILIENCE_FEE", "8.2"),
                entry("POS_RECEIPT", "8.4"),
                entry("POS_REFUND_RECEIPT", "8.5"),
                entry("RESTAURANT_ORDER", "8.6"),
                entry("DELIVERY_NOTE_LINKED", "9.1"),
                entry("DELIVERY_NOTE_CONSOLIDATED", "9.2"),
                entry("DELIVERY_NOTE_UNLINKED", "9.3"),
                entry("QUANTITY_RECEIPT_LINKED", "10.1"),
                entry("QUANTITY_RECEIPT_UNLINKED", "10.2"),
                entry("RETAIL_RECEIPT", "11.1"),
                entry("RETAIL_SERVICE_RECEIPT", "11.2"),
                entry("SIMPLIFIED_INVOICE", "11.3"),
                entry("RETAIL_CREDIT_NOTE", "11.4"),
                entry("RETAIL_ON_BEHALF_OF_THIRD_PARTY", "11.5"),
                entry("CODE_12", "12"),
                entry("EXPENSE_RETAIL_PURCHASES", "13.1"),
                entry("EXPENSE_RETAIL_SERVICES", "13.2"),
                entry("EXPENSE_COMMON_CHARGES", "13.3"),
                entry("EXPENSE_SUBSCRIPTIONS", "13.4"),
                entry("EXPENSE_SELF_ISSUED_DYNAMIC", "13.30"),
                entry("EXPENSE_RETAIL_CREDIT_NOTE", "13.31"),
                entry("EXPENSE_INTRA_EU_ACQUISITION", "14.1"),
                entry("EXPENSE_THIRD_COUNTRY_ACQUISITION", "14.2"),
                entry("EXPENSE_INTRA_EU_SERVICES", "14.3"),
                entry("EXPENSE_THIRD_COUNTRY_SERVICES", "14.4"),
                entry("EXPENSE_SOCIAL_SECURITY", "14.5"),
                entry("EXPENSE_SELF_ISSUED_DYNAMIC_FOREIGN", "14.30"),
                entry("EXPENSE_CREDIT_NOTE", "14.31"),
                entry("CONTRACT_EXPENSE", "15.1"),
                entry("RENT_EXPENSE", "16.1"),
                entry("PAYROLL", "17.1"),
                entry("DEPRECIATION", "17.2"),
                entry("INCOME_ADJUSTMENT_ACCOUNTING", "17.3"),
                entry("INCOME_ADJUSTMENT_TAX", "17.4"),
                entry("EXPENSE_ADJUSTMENT_ACCOUNTING", "17.5"),
                entry("EXPENSE_ADJUSTMENT_TAX", "17.6"));

        assertEquals(55, expected.size());
        assertEquals(expected, codeMap(InvoiceType.values(), InvoiceType::code));
        assertEquals(55, distinctCodes(InvoiceType.values(), InvoiceType::code));
    }

    @Test
    void vatCategoryCodesAreExact() {
        var expected = Map.ofEntries(
                entry("STANDARD_24", "1"),
                entry("REDUCED_13", "2"),
                entry("REDUCED_6", "3"),
                entry("REDUCED_17", "4"),
                entry("REDUCED_9", "5"),
                entry("REDUCED_4", "6"),
                entry("ZERO", "7"),
                entry("NO_VAT_ENTRIES", "8"),
                entry("REDUCED_3_ART_31", "9"),
                entry("REDUCED_4_ART_31", "10"));

        assertEquals(10, expected.size());
        assertEquals(expected, codeMap(VatCategory.values(), e -> Integer.toString(e.code())));
        assertEquals(10, distinctCodes(VatCategory.values(), e -> Integer.toString(e.code())));
    }

    @Test
    void paymentMethodCodesAreExact() {
        var expected = Map.ofEntries(
                entry("DOMESTIC_BANK_ACCOUNT", "1"),
                entry("FOREIGN_BANK_ACCOUNT", "2"),
                entry("CASH", "3"),
                entry("CHEQUE", "4"),
                entry("ON_CREDIT", "5"),
                entry("WEB_BANKING", "6"),
                entry("POS", "7"),
                entry("IRIS", "8"));

        assertEquals(8, expected.size());
        assertEquals(expected, codeMap(PaymentMethodType.values(), e -> Integer.toString(e.code())));
        assertEquals(8, distinctCodes(PaymentMethodType.values(), e -> Integer.toString(e.code())));
    }

    @Test
    void vatExemptionCodesAreExact() {
        var expected = Map.ofEntries(
                entry("ARTICLE_2_3", "1"),
                entry("ARTICLE_5", "2"),
                entry("ARTICLE_17", "3"),
                entry("ARTICLE_18", "4"),
                entry("ARTICLE_21", "5"),
                entry("ARTICLE_24", "6"),
                entry("ARTICLE_27", "7"),
                entry("ARTICLE_29", "8"),
                entry("ARTICLE_30", "9"),
                entry("ARTICLE_31", "10"),
                entry("ARTICLE_32", "11"),
                entry("ARTICLE_32_SEA_VESSELS", "12"),
                entry("ARTICLE_32_1_C_SEA_VESSELS", "13"),
                entry("ARTICLE_33", "14"),
                entry("ARTICLE_44", "15"),
                entry("ARTICLE_45", "16"),
                entry("ARTICLE_47", "17"),
                entry("ARTICLE_48", "18"),
                entry("ARTICLE_54", "19"),
                entry("VAT_INCLUDED_ARTICLE_50", "20"),
                entry("VAT_INCLUDED_ARTICLE_51", "21"),
                entry("VAT_INCLUDED_ARTICLE_52", "22"),
                entry("VAT_INCLUDED_ARTICLE_53", "23"),
                entry("ARTICLE_8", "24"),
                entry("POL_1029_1995", "25"),
                entry("POL_1167_2015", "26"),
                entry("OTHER_EXEMPTIONS", "27"),
                entry("ARTICLE_29B_TAX_FREE", "28"),
                entry("ARTICLE_56_OSS_NON_EU", "29"),
                entry("ARTICLE_57_OSS_EU", "30"),
                entry("ARTICLE_58_IOSS", "31"));

        assertEquals(31, expected.size());
        assertEquals(expected, codeMap(VatExemptionCategory.values(), e -> Integer.toString(e.code())));
        assertEquals(31, distinctCodes(VatExemptionCategory.values(), e -> Integer.toString(e.code())));
    }

    @Test
    void fromCodeRoundTripsAndRejectsUnknown() {
        assertSame(InvoiceType.SALE_INVOICE, InvoiceType.fromCode("1.1"));
        assertSame(VatCategory.STANDARD_24, VatCategory.fromCode(1));
        assertSame(PaymentMethodType.CASH, PaymentMethodType.fromCode(3));
        assertSame(VatExemptionCategory.ARTICLE_2_3, VatExemptionCategory.fromCode(1));
        assertThrows(IllegalArgumentException.class, () -> InvoiceType.fromCode("99.9"));
        assertThrows(IllegalArgumentException.class, () -> VatCategory.fromCode(99));
        assertThrows(IllegalArgumentException.class, () -> PaymentMethodType.fromCode(99));
        assertThrows(IllegalArgumentException.class, () -> VatExemptionCategory.fromCode(99));
    }

    private static <E extends Enum<E>> Map<String, String> codeMap(
            E[] values, Function<E, String> code) {
        return Arrays.stream(values)
                .collect(Collectors.toMap(Enum::name, code));
    }

    private static <E> long distinctCodes(E[] values, Function<E, String> code) {
        return Arrays.stream(values).map(code).distinct().count();
    }
}
