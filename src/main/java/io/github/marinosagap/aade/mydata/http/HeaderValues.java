package io.github.marinosagap.aade.mydata.http;

/**
 * Validation shared by the values that become HTTP headers.
 *
 * <p>{@link java.net.http.HttpRequest.Builder#header} accepts only a subset of
 * Java strings. Rejecting anything outside printable ASCII at construction
 * keeps invalid values out of the transport and prevents the JDK from raising
 * an exception whose message contains a credential or another header value.</p>
 */
final class HeaderValues {

    private HeaderValues() {
    }

    /**
     * Requires a non-null header value made of printable ASCII.
     *
     * @param value the value
     * @param name  the field name used in the error message
     * @return the value
     * @throws IllegalArgumentException if the value is null or contains a
     *                                  character outside printable ASCII
     */
    static String requireValid(String value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            if (character < 0x20 || character > 0x7E) {
                throw new IllegalArgumentException(
                        name + " must contain printable ASCII only");
            }
        }
        return value;
    }

    /**
     * Requires a non-blank, printable-ASCII header value.
     *
     * @param value the value
     * @param name  the field name used in the error message
     * @return the value
     * @throws IllegalArgumentException if the value is blank or invalid
     */
    static String requireNonBlank(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return requireValid(value, name);
    }
}
