package io.github.marinosagap.aade.mydata.model.response;

/**
 * myDATA response status ({@code statusCode}).
 *
 * <p>AADE documents these four values; the schema itself types
 * {@code statusCode} as an unrestricted {@code xs:string}. {@code SystemError}
 * is not a documented value.</p>
 */
public enum ResponseStatusCode {

    /** Επιτυχής επεξεργασία. */ SUCCESS("Success"),
    /** Σφάλμα επικύρωσης. */ VALIDATION_ERROR("ValidationError"),
    /** Τεχνικό σφάλμα. */ TECHNICAL_ERROR("TechnicalError"),
    /** Συντακτικό σφάλμα XML. */ XML_SYNTAX_ERROR("XMLSyntaxError");

    private final String code;

    ResponseStatusCode(String code) {
        this.code = code;
    }

    /**
     * Returns the exact AADE status value.
     *
     * @return the wire value
     */
    public String code() {
        return code;
    }

    /**
     * Looks up a response status by its exact AADE value.
     *
     * @param code the AADE value
     * @return the matching constant
     * @throws IllegalArgumentException if the value is unknown
     */
    public static ResponseStatusCode fromCode(String code) {
        for (ResponseStatusCode value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown response status code: " + code);
    }
}
