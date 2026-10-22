package io.github.marinosagap.aade.mydata.http;

import java.util.Objects;

/**
 * A non-2xx response that is not an AADE {@code ResponseDoc}.
 *
 * <p>This covers redirects, authentication and authorization failures, rate
 * limiting, server failures and non-XML error bodies. A short text preview is
 * kept as {@link #reason()}; the complete body remains available through
 * {@link #response()}.</p>
 *
 * @param response the original HTTP response
 * @param reason   a short body preview, or {@code null} for empty or markup
 *                 bodies
 */
public record MydataHttpFailure(MydataResponse response, String reason)
        implements MydataFailure {

    /**
     * Validates the response and normalises a blank reason to {@code null}.
     *
     * @throws NullPointerException if {@code response} is {@code null}
     */
    public MydataHttpFailure {
        Objects.requireNonNull(response, "response");
        reason = reason == null || reason.isBlank() ? null : reason;
    }

    @Override
    public String message() {
        return reason == null
                ? "HTTP " + response.statusCode()
                : "HTTP " + response.statusCode() + ": " + reason;
    }
}
