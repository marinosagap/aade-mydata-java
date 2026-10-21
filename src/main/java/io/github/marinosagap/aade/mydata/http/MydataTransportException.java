package io.github.marinosagap.aade.mydata.http;

/**
 * Base class of the unchecked failures raised by the myDATA HTTP transport.
 *
 * <p>The transport throws only for failures that prevent an HTTP exchange from
 * completing. Every HTTP status, including 3xx, 4xx and 5xx, is returned as a
 * {@link MydataResponse}. A caller may catch this base type to handle all
 * transport failures at once, or a subtype for a specific cause.</p>
 */
public class MydataTransportException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message the detail message
     */
    public MydataTransportException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and a cause.
     *
     * @param message the detail message
     * @param cause   the underlying failure
     */
    public MydataTransportException(String message, Throwable cause) {
        super(message, cause);
    }
}
