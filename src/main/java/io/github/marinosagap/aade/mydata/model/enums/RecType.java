package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA invoice line types ({@code recType}, codes 1–7).
 */
public enum RecType {

    /** Ειδική Γραμμή Παρακρατούμενων Φόρων (ανενεργός - για μελλοντική χρήση). */ WITHHELD_TAX_SPECIAL_LINE_INACTIVE(1),
    /** Γραμμή Τέλους με Φ.Π.Α. */ FEE_LINE_WITH_VAT(2),
    /** Γραμμή Λοιπών Φόρων με Φ.Π.Α. */ OTHER_TAXES_LINE_WITH_VAT(3),
    /** Ειδική Γραμμή Ψηφιακού Τέλους Συναλλαγής (ανενεργός). */ DIGITAL_FEE_SPECIAL_LINE_INACTIVE(4),
    /** Ειδική Γραμμή Κρατήσεων (ανενεργός). */ DEDUCTIONS_SPECIAL_LINE_INACTIVE(5),
    /** Δωροεπιταγή. */ GIFT_VOUCHER(6),
    /** Αρνητικό πρόσημο αξιών (παραστατικά 17.3–17.6). */ NEGATIVE_VALUES(7);

    private final int code;

    RecType(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE line type code.
     *
     * @return the wire value (1–7)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a line type by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static RecType fromCode(int code) {
        for (RecType value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown line type code: " + code);
    }
}
