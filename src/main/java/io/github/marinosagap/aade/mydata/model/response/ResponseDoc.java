package io.github.marinosagap.aade.mydata.model.response;

import java.util.List;

/**
 * Response wrapper ({@code ResponseDoc}).
 *
 * @param response the per-invoice responses, or {@code null} when omitted
 */
public record ResponseDoc(List<AadeResponse> response) {

    public ResponseDoc {
        response = response == null ? null : List.copyOf(response);
    }
}
