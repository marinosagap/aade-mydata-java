package io.github.marinosagap.aade.mydata.http;

import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Shared validation and query helpers for endpoint criteria.
 *
 * <p>This class is package-private implementation detail. It does not validate
 * against AADE business rules beyond the values the SDK can check locally.</p>
 */
final class CriteriaSupport {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu", Locale.ROOT);

    private CriteriaSupport() {
    }

    /**
     * Returns a non-blank optional text value.
     *
     * @param value the value, possibly {@code null}
     * @param name  the component name used in the exception
     * @return the value, or {@code null}
     * @throws IllegalArgumentException if the value is blank
     */
    static String optionalText(String value, String name) {
        if (value == null) {
            return null;
        }
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    /**
     * Formats a date in the AADE query format.
     *
     * @param date the date
     * @return the {@code dd/MM/yyyy} value
     */
    static String formatDate(LocalDate date) {
        return DATE.format(date);
    }

    /**
     * Appends both continuation-token values when present.
     *
     * @param request the request to extend
     * @param token   the token, or {@code null}
     * @return the extended request
     */
    static MydataRequest withContinuationToken(
            MydataRequest request, ContinuationToken token) {
        if (token == null) {
            return request;
        }
        MydataRequest result = request;
        if (token.nextPartitionKey() != null) {
            result = result.withQuery("nextPartitionKey", token.nextPartitionKey());
        }
        if (token.nextRowKey() != null) {
            result = result.withQuery("nextRowKey", token.nextRowKey());
        }
        return result;
    }
}
