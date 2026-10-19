package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA VAT exemption categories ({@code VatExemptionCategory} in the XSD).
 *
 * <p>{@link #code()} returns the numeric AADE code. Most constants correspond
 * to an article of the Greek VAT code (ν. 2859/2000).</p>
 */
public enum VatExemptionCategory {

    /** Άρθρο 2 &amp; 3 - Εξαιρέσεις από το πεδίο εφαρμογής. */
    ARTICLE_2_3(1),
    /** Άρθρο 5 - Παράδοση αγαθών. */
    ARTICLE_5(2),
    /** Άρθρο 17 - Εξαιρέσεις. */
    ARTICLE_17(3),
    /** Άρθρο 18 - Εξαιρέσεις. */
    ARTICLE_18(4),
    /** Άρθρο 21 - Εξαιρέσεις. */
    ARTICLE_21(5),
    /** Άρθρο 24 - Εξαιρέσεις. */
    ARTICLE_24(6),
    /** Άρθρο 27 - Εξαιρέσεις. */
    ARTICLE_27(7),
    /** Άρθρο 29 - Εξαιρέσεις. */
    ARTICLE_29(8),
    /** Άρθρο 30 - Εξαιρέσεις. */
    ARTICLE_30(9),
    /** Άρθρο 31 - Εξαιρέσεις. */
    ARTICLE_31(10),
    /** Άρθρο 32 - Εξαιρέσεις. */
    ARTICLE_32(11),
    /** Άρθρο 32 - Εξαίρεση για πλοία. */
    ARTICLE_32_SEA_VESSELS(12),
    /** Άρθρο 32.1.γ - Εξαίρεση για πλοία. */
    ARTICLE_32_1_C_SEA_VESSELS(13),
    /** Άρθρο 33 - Εξαιρέσεις. */
    ARTICLE_33(14),
    /** Άρθρο 44 - Εξαιρέσεις. */
    ARTICLE_44(15),
    /** Άρθρο 45 - Εξαιρέσεις. */
    ARTICLE_45(16),
    /** Άρθρο 47 - Εξαιρέσεις. */
    ARTICLE_47(17),
    /** Άρθρο 48 - Εξαιρέσεις. */
    ARTICLE_48(18),
    /** Άρθρο 54 - Εξαιρέσεις. */
    ARTICLE_54(19),
    /** ΦΠΑ περιλαμβανόμενος - Άρθρο 50. */
    VAT_INCLUDED_ARTICLE_50(20),
    /** ΦΠΑ περιλαμβανόμενος - Άρθρο 51. */
    VAT_INCLUDED_ARTICLE_51(21),
    /** ΦΠΑ περιλαμβανόμενος - Άρθρο 52. */
    VAT_INCLUDED_ARTICLE_52(22),
    /** ΦΠΑ περιλαμβανόμενος - Άρθρο 53. */
    VAT_INCLUDED_ARTICLE_53(23),
    /** Άρθρο 8 - Εξαιρέσεις. */
    ARTICLE_8(24),
    /** ΠΟΛ 1029/1995. */
    POL_1029_1995(25),
    /** ΠΟΛ 1167/2015. */
    POL_1167_2015(26),
    /** Λοιπές εξαιρέσεις. */
    OTHER_EXEMPTIONS(27),
    /** Άρθρο 29Β - Απαλλαγή φόρου. */
    ARTICLE_29B_TAX_FREE(28),
    /** Άρθρο 56 - Ειδικό καθεστώς OSS (μη ΕΕ). */
    ARTICLE_56_OSS_NON_EU(29),
    /** Άρθρο 57 - Ειδικό καθεστώς OSS (ΕΕ). */
    ARTICLE_57_OSS_EU(30),
    /** Άρθρο 58 - Ειδικό καθεστώς IOSS. */
    ARTICLE_58_IOSS(31);

    private final int code;

    VatExemptionCategory(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE VAT exemption code.
     *
     * @return the wire value (1–31)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a VAT exemption category by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static VatExemptionCategory fromCode(int code) {
        for (VatExemptionCategory category : values()) {
            if (category.code == code) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown VAT exemption code: " + code);
    }
}
