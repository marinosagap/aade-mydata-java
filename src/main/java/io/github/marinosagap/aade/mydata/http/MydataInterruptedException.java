package io.github.marinosagap.aade.mydata.http;

/**
 * Raised when the sending thread is interrupted.
 *
 * <p>{@link java.net.http.HttpClient#send} clears the interrupt status when it
 * throws {@link InterruptedException}. The transport restores the flag before
 * throwing this exception, so the caller can propagate the interruption
 * correctly.</p>
 */
public final class MydataInterruptedException extends MydataTransportException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message the detail message
     */
    public MydataInterruptedException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and a cause.
     *
     * @param message the detail message
     * @param cause   the underlying interruption
     */
    public MydataInterruptedException(String message, Throwable cause) {
        super(message, cause);
    }
}
