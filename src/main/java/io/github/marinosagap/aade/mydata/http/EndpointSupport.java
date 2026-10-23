package io.github.marinosagap.aade.mydata.http;

import io.github.marinosagap.aade.mydata.model.response.AadeResponse;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseErrors;
import io.github.marinosagap.aade.mydata.model.response.ResponseStatusCode;
import io.github.marinosagap.aade.mydata.xml.MydataXml;
import io.github.marinosagap.aade.mydata.xml.MydataXmlException;
import java.util.Objects;

/**
 * Maps a raw {@link MydataResponse} to a typed result.
 *
 * <p>This class is package-private implementation detail shared by the typed
 * endpoint methods. It enforces the Phase 6 success and failure contract:</p>
 *
 * <ul>
 *   <li>a 2xx response of the expected type is a success;</li>
 *   <li>a 2xx {@code ResponseDoc} is always a success, even with per-item
 *       errors;</li>
 *   <li>a non-2xx {@code ResponseDoc} is an API failure;</li>
 *   <li>a 2xx unexpected {@code ResponseDoc} with errors is an API failure;</li>
 *   <li>a malformed expected document is a protocol failure;</li>
 *   <li>any other non-2xx response is an HTTP failure.</li>
 * </ul>
 */
final class EndpointSupport {

    private static final int REASON_LIMIT = 500;

    private EndpointSupport() {
    }

    /**
     * Parses and classifies one response.
     *
     * @param response     the raw response
     * @param expectedType the expected root document type
     * @param <T>          the expected root document type
     * @return a success or a typed failure
     * @throws NullPointerException if an argument is {@code null}
     */
    static <T> MydataResult<T> read(MydataResponse response, Class<T> expectedType) {
        Objects.requireNonNull(response, "response");
        Objects.requireNonNull(expectedType, "expectedType");

        if (response.isSuccessful()) {
            try {
                T document = MydataXml.fromResponse(expectedType, response.body());
                return MydataResult.success(document);
            } catch (MydataXmlException exception) {
                if (expectedType != ResponseDoc.class) {
                    ResponseDoc errorDocument = tryReadResponseDoc(response);
                    if (errorDocument != null && hasErrors(errorDocument)) {
                        return MydataResult.failure(
                                new MydataApiFailure(response, errorDocument));
                    }
                }
                String message = exception.getMessage() == null
                        ? exception.getClass().getSimpleName()
                        : exception.getMessage();
                return MydataResult.failure(
                        new MydataProtocolFailure(response, message, exception));
            }
        }

        ResponseDoc errorDocument = tryReadResponseDoc(response);
        if (errorDocument != null) {
            return MydataResult.failure(
                    new MydataApiFailure(response, errorDocument));
        }
        return MydataResult.failure(
                new MydataHttpFailure(response, reason(response)));
    }

    private static ResponseDoc tryReadResponseDoc(MydataResponse response) {
        try {
            return MydataXml.fromResponse(ResponseDoc.class, response.body());
        } catch (MydataXmlException | IllegalArgumentException exception) {
            return null;
        }
    }

    private static boolean hasErrors(ResponseDoc document) {
        if (document.response() == null) {
            return false;
        }
        for (AadeResponse item : document.response()) {
            if (item.statusCode() != null
                    && item.statusCode() != ResponseStatusCode.SUCCESS) {
                return true;
            }
            ResponseErrors errors = item.errors();
            if (errors != null && errors.error() != null
                    && !errors.error().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static String reason(MydataResponse response) {
        String body = response.bodyAsUtf8().strip();
        if (body.isEmpty() || body.startsWith("<")) {
            return null;
        }
        return body.length() <= REASON_LIMIT
                ? body
                : body.substring(0, REASON_LIMIT) + "...";
    }
}
