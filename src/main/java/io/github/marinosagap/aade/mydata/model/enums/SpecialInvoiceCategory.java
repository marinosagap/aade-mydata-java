package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA special invoice categories ({@code specialInvoiceCategory}, codes 1–13).
 */
public enum SpecialInvoiceCategory {

    /** Επιδοτήσεις – Επιχορηγήσεις. */ SUBSIDIES_GRANTS(1),
    /** Έσοδα Λιανικής Ξενοδοχείων. */ HOTEL_RETAIL_REVENUE(2),
    /** Λογιστική Εγγραφή. */ ACCOUNTING_ENTRY(3),
    /** Tax Free. */ TAX_FREE(4),
    /** Σύνθετες συναλλαγές ημεδαπής – αλλοδαπής. */ COMPLEX_DOMESTIC_FOREIGN_TRANSACTIONS(5),
    /** Δικαιούχοι άρθρου 3 της 139818 ΕΞ2022/28.09.2022 (Β’5083) ΚΥΑ. */ BENEFICIARIES_ARTICLE_3_139818_2022(6),
    /** Αγορά αγροτικών αγαθών/υπηρεσιών, άρθρο 41 Κώδικα ΦΠΑ. */ AGRICULTURAL_GOODS_SERVICES_ARTICLE_41(7),
    /** Έσοδα Λιανικών ΦΗΜ ΑΑΔΕ_1 (μόνο ανάγνωση). */ RETAIL_REVENUE_FIM_AADE_1(8),
    /** Έσοδα Λιανικών ΦΗΜ ΑΑΔΕ_2 (μόνο ανάγνωση). */ RETAIL_REVENUE_FIM_AADE_2(9),
    /** Έσοδα Λιανικών ΦΗΜ Επιχείρησης Απόκλιση. */ RETAIL_REVENUE_FIM_BUSINESS_DEVIATION(10),
    /** Επίδομα Θέρμανσης. */ HEATING_ALLOWANCE(11),
    /** Συναλλαγές εστίασης. */ CATERING_TRANSACTIONS(12),
    /** Ένδειξη Δυσχέρεια Συσχέτισης (τύποι 11.4 και 14.30). */ DIFFICULTY_OF_CORRELATION(13);

    private final int code;

    SpecialInvoiceCategory(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE special invoice category code.
     *
     * @return the wire value (1–13)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a special invoice category by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static SpecialInvoiceCategory fromCode(int code) {
        for (SpecialInvoiceCategory value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown special invoice category code: " + code);
    }
}
