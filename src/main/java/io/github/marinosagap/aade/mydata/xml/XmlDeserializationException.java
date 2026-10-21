package io.github.marinosagap.aade.mydata.xml;

/**
 * Thrown when a myDATA document cannot be read.
 *
 * <p>The message names the element path that was being read, for example
 * {@code InvoicesDoc/invoice/invoiceHeader/invoiceType}, so a failure deep
 * inside a document can be located without reading the whole document again.
 * For a value that cannot be converted the message also names the target Java
 * type and the raw text, so an unknown enum code reports the enum type and
 * the code that was rejected. The cause holds the original reflection or StAX
 * failure.</p>
 */
public final class XmlDeserializationException extends MydataXmlException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message the detail message
     */
    public XmlDeserializationException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and a cause.
     *
     * @param message the detail message
     * @param cause   the underlying failure
     */
    public XmlDeserializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
