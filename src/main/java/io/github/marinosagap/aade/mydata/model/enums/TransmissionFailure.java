package io.github.marinosagap.aade.mydata.model.enums;

/**
 * AADE myDATA transmission failure reasons ({@code transmissionFailure}, codes 1–4).
 */
public enum TransmissionFailure {

    /** Στην περίπτωση αδυναμίας επικοινωνίας οντότητας με τον πάροχο κατά την έκδοση/διαβίβαση παραστατικού. */ ERP_CONNECTION_FAILURE(1),
    /** Στην περίπτωση αδυναμίας επικοινωνίας του παρόχου με το myDATA κατά την έκδοση/διαβίβαση παραστατικού. */ MYDATA_CONNECTION_FAILURE(2),
    /** Απώλεια διασύνδεσης. Είναι επιτρεπτή μόνο για περίπτωση αποστολής από ERP. */ CONNECTION_LOSS(3),
    /** Οντότητες της περ. γ’ της παρ. 2 του άρθρου 5 του ν. 1138/2020 (πάροχοι ενέργειας/αερίου, Ε.Υ.Δ.Α.Π. κ.λπ.). */ UTILITY_SUPPLIER_CONNECTION_FAILURE(4);

    private final int code;

    TransmissionFailure(int code) {
        this.code = code;
    }

    /**
     * Returns the numeric AADE transmission failure code.
     *
     * @return the wire value (1–4)
     */
    public int code() {
        return code;
    }

    /**
     * Looks up a transmission failure reason by its numeric code.
     *
     * @param code the AADE code
     * @return the matching constant
     * @throws IllegalArgumentException if the code is unknown
     */
    public static TransmissionFailure fromCode(int code) {
        for (TransmissionFailure value : values()) {
            if (value.code == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown transmission failure code: " + code);
    }
}
