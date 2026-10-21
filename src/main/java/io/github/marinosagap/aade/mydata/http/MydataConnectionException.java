package io.github.marinosagap.aade.mydata.http;

/**
 * Raised when a DNS, TCP, TLS or other I/O failure prevents the request from
 * completing.
 *
 * <p>The original {@link java.io.IOException} is preserved as the cause.</p>
 */
public final class MydataConnectionException extends MydataTransportException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message the detail message
     */
    public MydataConnectionException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and a cause.
     *
     * @param message the detail message
     * @param cause   the underlying I/O failure
     */
    public MydataConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
