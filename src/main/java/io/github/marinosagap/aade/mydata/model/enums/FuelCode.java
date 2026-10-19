package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA fuel codes ({@code FuelCodes}, sparse set, no contiguous range).
 *
 * <p>Codes are deliberately sparse: there is no 16, no 39 and no 45–49.
 * {@link #fromCode(int)} rejects every gap instead of mapping to a neighbour.</p>
 */
public enum FuelCode {

    /** Benzine 95RON. */ BENZINE_95(10),
    /** Benzine 95RON+. */ BENZINE_95_PLUS(11),
    /** Benzine 100RON. */ BENZINE_100(12),
    /** Benzine LRP. */ BENZINE_LRP(13),
    /** Βενζίνη αεροπλάνων. */ AIRCRAFT_BENZINE(14),
    /** Ειδικό καύσιμο αεριωθουμένων. */ JET_SPECIAL_FUEL(15),
    /** Diesel. */ DIESEL(20),
    /** Diesel premium. */ DIESEL_PREMIUM(21),
    /** Diesel Heating. */ DIESEL_HEATING(30),
    /** Diesel Heating premium. */ DIESEL_HEATING_PREMIUM(31),
    /** Diesel Light. */ DIESEL_LIGHT(32),
    /** Diesel άλλων χρήσεων. */ DIESEL_OTHER_USES(33),
    /** Diesel ναυτιλίας. */ DIESEL_MARITIME(34),
    /** Κηροζίνη JP1. */ KEROSENE_JP1(35),
    /** Κηροζίνη άλλων χρήσεων. */ KEROSENE_OTHER_USES(36),
    /** Μαζούτ. */ MAZUT(37),
    /** Μαζούτ ναυτιλίας. */ MAZUT_MARITIME(38),
    /** LPG (υγραέριο). */ LPG(40),
    /** Υγραέριο (LPG) και μεθάνιο βιομηχανικό/εμπορικό κινητήρων (χύδην). */ LPG_METHANE_ENGINES_BULK(41),
    /** Υγραέριο (LPG) και μεθάνιο θέρμανσης και λοιπών χρήσεων (χύδην). */ LPG_METHANE_HEATING_BULK(42),
    /** Υγραέριο (LPG) και μεθάνιο βιομηχανικό/εμπορικό κινητήρων (σε φιάλες). */ LPG_METHANE_ENGINES_BOTTLED(43),
    /** Υγραέριο (LPG) και μεθάνιο θέρμανσης και λοιπών χρήσεων (σε φιάλες). */ LPG_METHANE_HEATING_BOTTLED(44),
    /** CNG (πεπιεσμένο φυσικό αέριο). */ CNG(50),
    /** Αρωματικοί Υδρογονάνθρακες Δασμολογικής Κλάσης 2707. */ AROMATIC_HYDROCARBONS_2707(60),
    /** Κυκλικοί Υδρογονάνθρακες Δασμολογικής Κλάσης 2902. */ CYCLIC_HYDROCARBONS_2902(61),
    /** Ελαφρύ πετρέλαιο (WHITE SPIRIT). */ WHITE_SPIRIT(70),
    /** Ελαφριά λάδια. */ LIGHT_OILS(71),
    /** Βιοντίζελ. */ BIODIESEL(72),
    /** Λοιπές χρεώσεις υπηρεσιών. */ OTHER_SERVICE_CHARGES(999);

    private final int code;

    FuelCode(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE fuel code.
     *
     * @return the wire value (sparse set)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a fuel code by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown, including gaps in the set
     */
    public static FuelCode fromCode(int code) {
        for (FuelCode value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown fuel code: " + code);
    }
}
