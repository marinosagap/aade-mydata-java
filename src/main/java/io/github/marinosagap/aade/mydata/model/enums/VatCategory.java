package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA VAT rate categories ({@code VatType} in the XSD).
 *
 * <p>{@link #code()} returns the numeric AADE code.</p>
 */
public enum VatCategory {

    /** ΦΠΑ συντελεστής 24%. */
    STANDARD_24(1),
    /** ΦΠΑ συντελεστής 13%. */
    REDUCED_13(2),
    /** ΦΠΑ συντελεστής 6%. */
    REDUCED_6(3),
    /** ΦΠΑ συντελεστής 17%. */
    REDUCED_17(4),
    /** ΦΠΑ συντελεστής 9%. */
    REDUCED_9(5),
    /** ΦΠΑ συντελεστής 4%. */
    REDUCED_4(6),
    /** Άνευ ΦΠΑ (0%). */
    ZERO(7),
    /** Εγγραφές χωρίς ΦΠΑ (π.χ. μισθοδοσία, αποσβέσεις). */
    NO_VAT_ENTRIES(8),
    /** ΦΠΑ συντελεστής 3% (άρθρο 31, ν. 5057/2023). */
    REDUCED_3_ART_31(9),
    /** ΦΠΑ συντελεστής 4% (άρθρο 31, ν. 5057/2023). */
    REDUCED_4_ART_31(10);

    private final int code;

    VatCategory(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE VAT category code.
     *
     * @return the wire value (1–10)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a VAT category by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static VatCategory fromCode(int code) {
        for (VatCategory category : values()) {
            if (category.code == code) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown VAT category code: " + code);
    }
}
