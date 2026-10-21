package io.github.marinosagap.aade.mydata.xml;

/**
 * Thrown when a myDATA document cannot be written as XML.
 *
 * <p>The message names the element path that was being written, for example
 * {@code InvoicesDoc/invoice/invoiceHeader}, so a failure deep inside a
 * document can be located without reading the whole document again. The
 * cause holds the original reflection or StAX failure.</p>
 */
public final class XmlSerializationException extends MydataXmlException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a message.
     *
     * @param message the detail message
     */
    public XmlSerializationException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a message and a cause.
     *
     * @param message the detail message
     * @param cause   the underlying failure
     */
    public XmlSerializationException(String message, Throwable cause) {
        super(message, cause);
    }
}
