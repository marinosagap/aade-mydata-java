package io.github.marinosagap.aade.mydata.http;

import io.github.marinosagap.aade.mydata.model.response.AadeResponse;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseError;
import io.github.marinosagap.aade.mydata.model.response.ResponseErrors;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A response that carries an AADE {@code ResponseDoc} error.
 *
 * <p>A non-2xx response with a valid {@code ResponseDoc} is an API failure. A
 * 2xx response that was expected to be another document but contains a
 * {@code ResponseDoc} with per-item errors is also an API failure. The complete
 * document is preserved so callers can inspect every item.</p>
 *
 * @param response the original HTTP response
 * @param document the AADE response document
 */
public record MydataApiFailure(MydataResponse response, ResponseDoc document)
        implements MydataFailure {

    /**
     * Validates the response and document.
     *
     * @throws NullPointerException if either argument is {@code null}
     */
    public MydataApiFailure {
        Objects.requireNonNull(response, "response");
        Objects.requireNonNull(document, "document");
    }

    /**
     * Returns every per-item error in response order.
     *
     * @return an immutable flattened error list, empty when there are no errors
     */
    public List<ResponseError> errors() {
        if (document.response() == null) {
            return List.of();
        }
        List<ResponseError> flattened = new ArrayList<>();
        for (AadeResponse item : document.response()) {
            ResponseErrors errors = item.errors();
            if (errors != null && errors.error() != null) {
                flattened.addAll(errors.error());
            }
        }
        return List.copyOf(flattened);
    }

    @Override
    public String message() {
        List<ResponseError> errors = errors();
        if (errors.isEmpty()) {
            return "HTTP " + response.statusCode();
        }
        List<String> lines = new ArrayList<>(errors.size());
        for (ResponseError error : errors) {
            String code = error.code();
            String text = error.message();
            if (code == null || code.isBlank()) {
                lines.add(text == null ? "" : text);
            } else if (text == null || text.isBlank()) {
                lines.add(code);
            } else {
                lines.add(code + ": " + text);
            }
        }
        return String.join("\n", lines);
    }
}
