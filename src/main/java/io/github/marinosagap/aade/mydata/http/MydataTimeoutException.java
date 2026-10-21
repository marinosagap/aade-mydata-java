package io.github.marinosagap.aade.mydata.http;

/**
 * Raised when the connection or the request times out.
 *
 * <p>The per-request timeout is configured by
 * {@link MydataConfig#requestTimeout()}. A library-owned client also applies
 * {@link MydataConfig#connectTimeout()}.</p>
 */
public final class MydataTimeoutException extends MydataTransportException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message the detail message
     */
    public MydataTimeoutException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and a cause.
     *
     * @param message the detail message
     * @param cause   the underlying timeout
     */
    public MydataTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
