package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA expense classification categories ({@code ExpensesClassificationCategoryType}).
 *
 * <p>Codes are the exact AADE string values. Type constants are named after their code;
 * category constants use the readable {@code CATEGORY_x} form.</p>
 */
public enum ExpenseClassificationCategory {

    /** Αγορές Εμπορευμάτων (-) / (+) */ CATEGORY_2_1("category2_1"),
    /** Αγορές Α'-Β' Υλών (-) / (+) */ CATEGORY_2_2("category2_2"),
    /** Λήψη Υπηρεσιών (-) / (+) */ CATEGORY_2_3("category2_3"),
    /** Γενικά Έξοδα με δικαίωμα έκπτωσης ΦΠΑ (-) / (+) */ CATEGORY_2_4("category2_4"),
    /** Γενικά Έξοδα χωρίς δικαίωμα έκπτωσης ΦΠΑ (-) / (+) */ CATEGORY_2_5("category2_5"),
    /** Αμοιβές και Παροχές προσωπικού (-) / (+) */ CATEGORY_2_6("category2_6"),
    /** Αγορές Παγίων (-) / (+) */ CATEGORY_2_7("category2_7"),
    /** Αποσβέσεις Παγίων (-) / (+) */ CATEGORY_2_8("category2_8"),
    /** Έξοδα για λ/σμο τρίτων (-) / (+) */ CATEGORY_2_9("category2_9"),
    /** Έξοδα προηγούμενων χρήσεων (-) / (+) */ CATEGORY_2_10("category2_10"),
    /** Έξοδα επομένων χρήσεων (-) / (+) */ CATEGORY_2_11("category2_11"),
    /** Λοιπές Εγγραφές Τακτοποίησης Εξόδων (-) / (+) */ CATEGORY_2_12("category2_12"),
    /** Αποθέματα Έναρξης Περιόδου (-) / (+) */ CATEGORY_2_13("category2_13"),
    /** Αποθέματα Λήξης Περιόδου (-) / (+) */ CATEGORY_2_14("category2_14"),
    /** Λοιπά Πληροφοριακά Στοιχεία Εξόδων (-) / (+) */ CATEGORY_2_95("category2_95");

    private final String code;

    ExpenseClassificationCategory(String code) {
        this.code = code;
    }

    /**
     * Returns the exact AADE classification code.
     *
     * @return the wire value, e.g. {@code category2_1}
     */
    public String code() {
        return code;
    }

    /**
     * Looks up a classification by its exact AADE code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static ExpenseClassificationCategory fromCode(String code) {
        for (ExpenseClassificationCategory value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown classification code: " + code);
    }
}
