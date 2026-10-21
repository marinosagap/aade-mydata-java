package io.github.marinosagap.aade.mydata.xml;

/**
 * Base class of the unchecked exceptions raised by the myDATA XML codec.
 *
 * <p>Every failure of the codec is reported with one of the subtypes of this
 * exception, so a caller can catch {@link MydataXmlException} to handle all
 * codec problems at once, or a more specific subtype to handle only
 * serialization, deserialization or validation problems.</p>
 */
public class MydataXmlException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message the detail message
     */
    public MydataXmlException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and a cause.
     *
     * @param message the detail message
     * @param cause   the underlying failure
     */
    public MydataXmlException(String message, Throwable cause) {
        super(message, cause);
    }
}
