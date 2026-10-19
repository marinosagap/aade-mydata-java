package io.github.marinosagap.aade.mydata.model.response;

import java.util.List;

/**
 * Validation error container ({@code errors}).
 *
 * @param error the errors, or {@code null} when omitted
 */
public record ResponseErrors(List<ResponseError> error) {

    public ResponseErrors {
        error = error == null ? null : List.copyOf(error);
    }
}
