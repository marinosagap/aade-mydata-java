package io.github.marinosagap.aade.mydata.http;

import java.util.Objects;

/**
 * A successful HTTP response whose body is malformed or is not the expected
 * AADE document.
 *
 * <p>The original response and, when available, the XML exception that
 * rejected the body are retained for diagnosis. A successful
 * {@code ResponseDoc} without errors on an endpoint that expects another
 * document is also a protocol failure because it is not an error document.</p>
 *
 * @param response the original HTTP response
 * @param message  the parser or validation message
 * @param cause    the underlying XML failure, or {@code null}
 */
public record MydataProtocolFailure(
        MydataResponse response, String message, Throwable cause)
        implements MydataFailure {

    /**
     * Validates the response and message.
     *
     * @throws NullPointerException if {@code response} or {@code message} is
     *                              {@code null}
     */
    public MydataProtocolFailure {
        Objects.requireNonNull(response, "response");
        Objects.requireNonNull(message, "message");
    }
}
