package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA withheld tax categories ({@code WithheldPercentCategory}, codes 1–18).
 */
public enum WithheldPercentCategory {

    /** Περιπτ. β’ - Τόκοι - 15%. */ INTEREST_15(1),
    /** Περιπτ. γ’ - Δικαιώματα - 20%. */ ROYALTIES_20(2),
    /** Περιπτ. δ’ - Αμοιβές Συμβουλών Διοίκησης - 20%. */ MANAGEMENT_FEES_20(3),
    /** Περιπτ. δ’ - Τεχνικά Έργα - 3%. */ TECHNICAL_WORKS_3(4),
    /** Υγρά καύσιμα και προϊόντα καπνοβιομηχανίας 1%. */ LIQUID_FUEL_TOBACCO_1(5),
    /** Λοιπά Αγαθά 4%. */ OTHER_GOODS_4(6),
    /** Παροχή Υπηρεσιών 8%. */ SERVICES_8(7),
    /** Προκαταβλητέος Φόρος Αρχιτεκτόνων και Μηχανικών επί Συμβατικών Αμοιβών, για Εκπόνηση Μελετών και Σχεδίων 4%. */ ARCHITECT_ENGINEER_STUDIES_4(8),
    /** Προκαταβλητέος Φόρος Αρχιτεκτόνων και Μηχανικών επί Συμβατικών Αμοιβών, που αφορούν οποιασδήποτε άλλης φύσης έργα 10%. */ ARCHITECT_ENGINEER_OTHER_WORKS_10(9),
    /** Προκαταβλητέος Φόρος στις Αμοιβές Δικηγόρων 15%. */ LAWYER_FEES_15(10),
    /** Παρακράτηση Φόρου Μισθωτών Υπηρεσιών παρ. 1 αρ. 15 ν. 4172/2013. */ EMPLOYMENT_INCOME_PAR_1_ARTICLE_15(11),
    /** Παρακράτηση Φόρου Μισθωτών Υπηρεσιών παρ. 2 αρ. 15 ν. 4172/2013 - Αξιωματικών Εμπορικού Ναυτικού 15%. */ EMPLOYMENT_INCOME_MERCHANT_OFFICERS_15(12),
    /** Παρακράτηση Φόρου Μισθωτών Υπηρεσιών παρ. 2 αρ. 15 ν. 4172/2013 - Κατώτερο Πλήρωμα Εμπορικού Ναυτικού 10%. */ EMPLOYMENT_INCOME_MERCHANT_CREW_10(13),
    /** Παρακράτηση Ειδικής Εισφοράς Αλληλεγγύης. */ SPECIAL_SOLIDARITY_CONTRIBUTION(14),
    /** Παρακράτηση Φόρου Αποζημίωσης λόγω Διακοπής Σχέσης Εργασίας παρ. 3 αρ. 15 ν. 4172/2013. */ TERMINATION_COMPENSATION_15(15),
    /** Παρακρατήσεις συναλλαγών αλλοδαπής βάσει συμβάσεων αποφυγής διπλής φορολογίας (Σ.Α.Δ.Φ.). */ FOREIGN_TRANSACTIONS_DOUBLE_TAX_TREATY(16),
    /** Λοιπές Παρακρατήσεις Φόρου. */ OTHER_WITHHOLDINGS(17),
    /** Παρακράτηση Φόρου Μερίσματα 5% [περ.α παρ. 1 αρ. 64 ν. 4172/2013]. */ DIVIDENDS_5(18);

    private final int code;

    WithheldPercentCategory(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE withheld tax category code.
     *
     * @return the wire value (1–18)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a withheld tax category by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static WithheldPercentCategory fromCode(int code) {
        for (WithheldPercentCategory value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown withheld tax category code: " + code);
    }
}
