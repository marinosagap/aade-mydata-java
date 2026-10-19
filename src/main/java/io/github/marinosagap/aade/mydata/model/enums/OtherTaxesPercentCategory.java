package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA other-tax categories ({@code OtherTaxesPercentCategory}, codes 1–30).
 */
public enum OtherTaxesPercentCategory {

    /** α1) ασφάλιστρα κλάδου πυρός 20%. */ FIRE_INSURANCE_A1_20(1),
    /** α2) ασφάλιστρα κλάδου πυρός 20%. */ FIRE_INSURANCE_A2_20(2),
    /** β) ασφάλιστρα κλάδου ζωής 4%. */ LIFE_INSURANCE_4(3),
    /** γ) ασφάλιστρα λοιπών κλάδων 15%. */ OTHER_INSURANCE_BRANCHES_15(4),
    /** δ) απαλλασσόμενα φόρου ασφαλίστρων 0%. */ INSURANCE_TAX_EXEMPT_0(5),
    /** Ξενοδοχεία 1-2 αστέρων 0,50€. */ HOTEL_1_2_STARS_0_50(6),
    /** Ξενοδοχεία 3 αστέρων 1,50€. */ HOTEL_3_STARS_1_50(7),
    /** Ξενοδοχεία 4 αστέρων 3,00€. */ HOTEL_4_STARS_3_00(8),
    /** Ξενοδοχεία 4 αστέρων 4,00€. */ HOTEL_4_STARS_4_00(9),
    /** Ενοικιαζόμενα - επιπλωμένα δωμάτια - διαμερίσματα 0,50€. */ FURNISHED_ROOMS_0_50(10),
    /** Ειδικός Φόρος στις διαφημίσεις που προβάλλονται από την τηλεόραση (ΕΦΤΔ) 5%. */ TV_ADVERTISING_TAX_5(11),
    /** 3.1 Φόρος πολυτελείας 10% επί της φορολογητέας αξίας για τα ενδοκοινοτικώς αποκτούμενα και εισαγόμενα από τρίτες χώρες 10%. */ LUXURY_TAX_INTRA_COMMUNITY_IMPORT_10(12),
    /** 3.2 Φόρος πολυτελείας 10% επί της τιμής πώλησης προ Φ.Π.Α. για τα εγχωρίως παραγόμενα είδη 10%. */ LUXURY_TAX_DOMESTIC_10(13),
    /** Δικαίωμα του Δημοσίου στα εισιτήρια των καζίνο (80% επί του εισιτηρίου). */ CASINO_TICKET_PUBLIC_FEE(14),
    /** Ασφάλιστρα κλάδου πυρός 20%. */ FIRE_INSURANCE_20(15),
    /** Τελωνειακοί Δασμοί-Φόροι. */ CUSTOMS_DUTIES_TAXES(16),
    /** Λοιποί Φόροι. */ OTHER_TAXES(17),
    /** Επιβαρύνσεις Λοιπών Φόρων. */ OTHER_TAX_SURCHARGES(18),
    /** ΕΦΚ. */ EXCISE_DUTY(19),
    /** Ξενοδοχεία 1-2 αστέρων 1,50€ (ανά Δωμ./Διαμ.). */ HOTEL_1_2_STARS_1_50_PER_ROOM(20),
    /** Ξενοδοχεία 3 αστέρων 3,00€ (ανά Δωμ./Διαμ.). */ HOTEL_3_STARS_3_00_PER_ROOM(21),
    /** Ξενοδοχεία 4 αστέρων 7,00€ (ανά Δωμ./Διαμ.). */ HOTEL_4_STARS_7_00_PER_ROOM(22),
    /** Ξενοδοχεία 5 αστέρων 10,00€ (ανά Δωμ./Διαμ.). */ HOTEL_5_STARS_10_00_PER_ROOM(23),
    /** Ενοικιαζόμενα επιπλωμένα δωμάτια – διαμερίσματα 1,50€ (ανά Δωμ./Διαμ.). */ FURNISHED_ROOMS_1_50_PER_ROOM(24),
    /** Ακίνητα βραχυχρόνιας μίσθωσης 1,50€. */ SHORT_TERM_RENTAL_1_50(25),
    /** Ακίνητα βραχυχρόνιας μίσθωσης μονοκατοικίες άνω των 80 τ.μ. 10,00€. */ SHORT_TERM_RENTAL_DETACHED_OVER_80SQM_10_00(26),
    /** Αυτοεξυπηρετούμενα καταλύματα – τουριστικές επιπλωμένες επαύλεις (βίλες) 10,00€. */ SELF_SERVICE_VILLAS_10_00(27),
    /** Ακίνητα βραχυχρόνιας μίσθωσης 0,50€. */ SHORT_TERM_RENTAL_0_50(28),
    /** Ακίνητα βραχυχρόνιας μίσθωσης μονοκατοικίες άνω των 80 τ.μ. 4,00€. */ SHORT_TERM_RENTAL_DETACHED_OVER_80SQM_4_00(29),
    /** Αυτοεξυπηρετούμενα καταλύματα – τουριστικές επιπλωμένες επαύλεις (βίλες) 4,00€. */ SELF_SERVICE_VILLAS_4_00(30);

    private final int code;

    OtherTaxesPercentCategory(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE other-tax category code.
     *
     * @return the wire value (1–30)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up an other-tax category by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static OtherTaxesPercentCategory fromCode(int code) {
        for (OtherTaxesPercentCategory value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown other-tax category code: " + code);
    }
}
