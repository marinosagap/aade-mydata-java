package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA invoice type codes ({@code InvoiceType} in the XSD).
 *
 * <p>The constant names are descriptive; {@link #code()} returns the original
 * AADE code such as {@code "1.1"}.</p>
 */
public enum InvoiceType {

    /** Τιμολόγιο Πώλησης / Sale invoice. */
    SALE_INVOICE("1.1"),
    /** Τιμολόγιο Πώλησης / Ενδοκοινοτικές Παραδόσεις. */
    SALE_INTRA_EU("1.2"),
    /** Τιμολόγιο Πώλησης / Παραδόσεις Τρίτων Χωρών. */
    SALE_THIRD_COUNTRY("1.3"),
    /** Τιμολόγιο Πώλησης / Πώληση για Λογαριασμό Τρίτων. */
    SALE_ON_BEHALF_OF_THIRD_PARTY("1.4"),
    /** Τιμολόγιο Πώλησης / Εκκαθάριση Πωλήσεων Τρίτων - Αμοιβή από Πωλήσεις Τρίτων. */
    SALE_THIRD_PARTY_SETTLEMENT("1.5"),
    /** Τιμολόγιο Πώλησης / Συμπληρωματικό Παραστατικό. */
    SALE_SUPPLEMENTARY("1.6"),

    /** Τιμολόγιο Παροχής / Service invoice. */
    SERVICE_INVOICE("2.1"),
    /** Τιμολόγιο Παροχής / Ενδοκοινοτική Παροχή Υπηρεσιών. */
    SERVICE_INTRA_EU("2.2"),
    /** Τιμολόγιο Παροχής / Παροχή Υπηρεσιών σε λήπτη Τρίτης Χώρας. */
    SERVICE_THIRD_COUNTRY("2.3"),
    /** Τιμολόγιο Παροχής / Συμπληρωματικό Παραστατικό. */
    SERVICE_SUPPLEMENTARY("2.4"),

    /** Τίτλος Κτήσης (μη υπόχρεος Εκδότης). */
    TITLE_OF_ACQUISITION("3.1"),
    /** Τίτλος Κτήσης (άρνηση έκδοσης από υπόχρεο Εκδότη). */
    TITLE_OF_ACQUISITION_REFUSED("3.2"),

    /** Reserved code {@code 4}; not documented in AADE's current published list. */
    CODE_4("4"),

    /** Πιστωτικό Τιμολόγιο / Συσχετιζόμενο. */
    CREDIT_NOTE_LINKED("5.1"),
    /** Πιστωτικό Τιμολόγιο / Μη Συσχετιζόμενο. */
    CREDIT_NOTE_UNLINKED("5.2"),

    /** Στοιχείο Αυτοπαράδοσης. */
    SELF_DELIVERY("6.1"),
    /** Στοιχείο Ιδιοχρησιμοποίησης. */
    SELF_USE("6.2"),

    /** Συμβόλαιο - Έσοδο. */
    CONTRACT_INCOME("7.1"),

    /** Ενοίκια - Έσοδο. */
    RENT_INCOME("8.1"),
    /** Τέλος ανθεκτικότητας κλιματικής κρίσης. */
    CLIMATE_RESILIENCE_FEE("8.2"),
    /** Απόδειξη Είσπραξης POS. */
    POS_RECEIPT("8.4"),
    /** Απόδειξη Επιστροφής POS. */
    POS_REFUND_RECEIPT("8.5"),
    /** Δελτίο Παραγγελίας Εστίασης. */
    RESTAURANT_ORDER("8.6"),

    /** Δελτίο Αποστολής Συσχετιζόμενο. */
    DELIVERY_NOTE_LINKED("9.1"),
    /** Συγκεντρωτικό Δελτίο Αποστολής. */
    DELIVERY_NOTE_CONSOLIDATED("9.2"),
    /** Παραστατικό Διακίνησης Μη Συσχετιζόμενο. */
    DELIVERY_NOTE_UNLINKED("9.3"),

    /** Δελτίο Ποσοτικής Παραλαβής Συσχετιζόμενο. */
    QUANTITY_RECEIPT_LINKED("10.1"),
    /** Δελτίο Ποσοτικής Παραλαβής Μη Συσχετιζόμενο. */
    QUANTITY_RECEIPT_UNLINKED("10.2"),

    /** ΑΛΠ (Απόδειξη Λιανικής Πώλησης). */
    RETAIL_RECEIPT("11.1"),
    /** ΑΠΥ (Απόδειξη Παροχής Υπηρεσιών). */
    RETAIL_SERVICE_RECEIPT("11.2"),
    /** Απλοποιημένο Τιμολόγιο. */
    SIMPLIFIED_INVOICE("11.3"),
    /** Πιστωτικό Στοιχείο Λιανικής. */
    RETAIL_CREDIT_NOTE("11.4"),
    /** Απόδειξη Λιανικής Πώλησης για Λογαριασμό Τρίτων. */
    RETAIL_ON_BEHALF_OF_THIRD_PARTY("11.5"),

    /** Reserved code {@code 12}; not documented in AADE's current published list. */
    CODE_12("12"),

    /** Έξοδα - Αγορές Λιανικών Συναλλαγών ημεδαπής / αλλοδαπής. */
    EXPENSE_RETAIL_PURCHASES("13.1"),
    /** Παροχή Λιανικών Συναλλαγών ημεδαπής / αλλοδαπής. */
    EXPENSE_RETAIL_SERVICES("13.2"),
    /** Κοινόχρηστα. */
    EXPENSE_COMMON_CHARGES("13.3"),
    /** Συνδρομές. */
    EXPENSE_SUBSCRIPTIONS("13.4"),
    /** Παραστατικά Οντότητας ως Αναγράφονται από την ίδια (Δυναμικό). */
    EXPENSE_SELF_ISSUED_DYNAMIC("13.30"),
    /** Πιστωτικό Στοιχείο Λιανικής ημεδαπής / αλλοδαπής. */
    EXPENSE_RETAIL_CREDIT_NOTE("13.31"),

    /** Τιμολόγιο / Ενδοκοινοτικές Αποκτήσεις. */
    EXPENSE_INTRA_EU_ACQUISITION("14.1"),
    /** Τιμολόγιο / Αποκτήσεις Τρίτων Χωρών / αλλοδαπής. */
    EXPENSE_THIRD_COUNTRY_ACQUISITION("14.2"),
    /** Τιμολόγιο / Ενδοκοινοτική Λήψη Υπηρεσιών. */
    EXPENSE_INTRA_EU_SERVICES("14.3"),
    /** Τιμολόγιο / Λήψη Υπηρεσιών Τρίτων Χωρών. */
    EXPENSE_THIRD_COUNTRY_SERVICES("14.4"),
    /** ΕΦΚΑ και λοιποί Ασφαλιστικοί Οργανισμοί (Δυναμικό). */
    EXPENSE_SOCIAL_SECURITY("14.5"),
    /** Παραστατικά Οντότητας ως Αναγράφονται από την ίδια (Δυναμικό) / αλλοδαπής. */
    EXPENSE_SELF_ISSUED_DYNAMIC_FOREIGN("14.30"),
    /** Πιστωτικό ημεδαπής / αλλοδαπής. */
    EXPENSE_CREDIT_NOTE("14.31"),

    /** Συμβόλαιο - Έξοδο. */
    CONTRACT_EXPENSE("15.1"),

    /** Ενοίκιο Έξοδο. */
    RENT_EXPENSE("16.1"),

    /** Μισθοδοσία. */
    PAYROLL("17.1"),
    /** Αποσβέσεις. */
    DEPRECIATION("17.2"),
    /** Λοιπές Εγγραφές Τακτοποίησης Εσόδων - Λογιστική Βάση. */
    INCOME_ADJUSTMENT_ACCOUNTING("17.3"),
    /** Λοιπές Εγγραφές Τακτοποίησης Εσόδων - Φορολογική Βάση. */
    INCOME_ADJUSTMENT_TAX("17.4"),
    /** Λοιπές Εγγραφές Τακτοποίησης Εξόδων - Λογιστική Βάση. */
    EXPENSE_ADJUSTMENT_ACCOUNTING("17.5"),
    /** Λοιπές Εγγραφές Τακτοποίησης Εξόδων - Φορολογική Βάση. */
    EXPENSE_ADJUSTMENT_TAX("17.6");

    private final String code;

    InvoiceType(String code) {
        this.code = code;
    }

    /**
     * Returns the AADE invoice type code.
     *
     * @return the wire value, e.g. {@code "1.1"}
     */
    public String code() {
        return code;
    }

    /**
     * Looks up an invoice type by its AADE code.
     *
     * @param code the AADE code, e.g. {@code "1.1"}
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown or {@code null}
     */
    public static InvoiceType fromCode(String code) {
        for (InvoiceType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown invoice type code: " + code);
    }
}
