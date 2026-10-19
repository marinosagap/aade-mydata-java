package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA fee categories ({@code FeesPercentCategory}, codes 1–22).
 */
public enum FeesPercentCategory {

    /** Για μηνιαίο λογαριασμό μέχρι και 50 ευρώ 12%. */ MONTHLY_BILL_UP_TO_50_12(1),
    /** Για μηνιαίο λογαριασμό από 50,01 μέχρι και 100 ευρώ 15%. */ MONTHLY_BILL_50_01_TO_100_15(2),
    /** Για μηνιαίο λογαριασμό από 100,01 μέχρι και 150 ευρώ 18%. */ MONTHLY_BILL_100_01_TO_150_18(3),
    /** Για μηνιαίο λογαριασμό από 150,01 ευρώ και άνω 20%. */ MONTHLY_BILL_OVER_150_20(4),
    /** Τέλος καρτοκινητής επί της αξίας του χρόνου ομιλίας (12%). */ CARD_MOBILE_TALK_TIME_12(5),
    /** Τέλος στη συνδρομητική τηλεόραση 10%. */ SUBSCRIPTION_TV_10(6),
    /** Τέλος συνδρομητών σταθερής τηλεφωνίας 5%. */ FIXED_TELEPHONY_SUBSCRIBERS_5(7),
    /** Περιβαλλοντικό Τέλος &amp; πλαστικής σακούλας ν. 2339/2001 αρ. 6α 0,07 ευρώ ανά τεμάχιο. */ PLASTIC_BAG_ENVIRONMENTAL_FEE(8),
    /** Εισφορά δακοκτονίας 2%. */ OLIVE_FLY_CONTRIBUTION_2(9),
    /** Λοιπά τέλη. */ OTHER_FEES(10),
    /** Τέλη Λοιπών Φόρων. */ OTHER_TAXES_FEES(11),
    /** Εισφορά δακοκτονίας. */ OLIVE_FLY_CONTRIBUTION(12),
    /** Για μηνιαίο λογαριασμό κάθε σύνδεσης 10%. */ MONTHLY_BILL_PER_CONNECTION_10(13),
    /** Τέλος καρτοκινητής επί της αξίας του χρόνου ομιλίας (10%). */ CARD_MOBILE_TALK_TIME_10(14),
    /** Τέλος κινητής και καρτοκινητής για φυσικά πρόσωπα ηλικίας 15 έως και 29 ετών 0%. */ MOBILE_AGES_15_TO_29_0(15),
    /** Εισφορά προστασίας περιβάλλοντος πλαστικών προϊόντων 0,04 λεπτά ανά τεμάχιο [άρθρο 4 ν. 4736/2020]. */ PLASTIC_PRODUCTS_ENVIRONMENTAL_CONTRIBUTION(16),
    /** Τέλος ανακύκλωσης 0,08 λεπτά ανά τεμάχιο [άρθρο 80 ν. 4819/2021]. */ RECYCLING_FEE(17),
    /** Τέλος διαμονής παρεπιδημούντων. */ ACCOMMODATION_TAX(18),
    /** Τέλος επί των ακαθάριστων εσόδων των εστιατορίων και συναφών καταστημάτων. */ RESTAURANT_TURNOVER_FEE(19),
    /** Τέλος επί των ακαθάριστων εσόδων των κέντρων διασκέδασης. */ NIGHTCLUB_TURNOVER_FEE(20),
    /** Τέλος επί των ακαθάριστων εσόδων των καζίνο. */ CASINO_TURNOVER_FEE(21),
    /** Λοιπά τέλη επί των ακαθάριστων εσόδων. */ OTHER_TURNOVER_FEES(22);

    private final int code;

    FeesPercentCategory(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE fee category code.
     *
     * @return the wire value (1–22)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a fee category by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static FeesPercentCategory fromCode(int code) {
        for (FeesPercentCategory value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown fee category code: " + code);
    }
}
