package io.github.marinosagap.aade.mydata.xml;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.util.Objects;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

/**
 * Removes the outer WCF or SOAP envelope from an AADE response.
 *
 * <p>Some myDATA endpoints return the real document as escaped text inside a
 * WCF {@code <string>} element. Others may wrap that element in a SOAP
 * {@code Envelope/Body}. The unwrapper is bounded and uses the same secure
 * StAX factory as the reader, so DTDs and external entities stay disabled.</p>
 */
final class WcfUnwrapper {

    /** Guards against pathological or unexpectedly nested wrapping. */
    private static final int MAX_DEPTH = 3;

    private static final String WCF_STRING = "string";
    private static final String SOAP_ENVELOPE = "Envelope";
    private static final String SOAP_BODY = "Body";

    private WcfUnwrapper() {
    }

    /**
     * Returns the innermost document text when the input is wrapped.
     *
     * @param xml the response bytes
     * @return the unwrapped XML text, or {@code null} when the input is not
     *         wrapped
     * @throws NullPointerException if {@code xml} is {@code null}
     * @throws XmlDeserializationException if the wrapper cannot be read
     */
    static String unwrap(byte[] xml) {
        Objects.requireNonNull(xml, "xml");
        String current = unwrapOnce(xml);
        if (current == null) {
            return null;
        }
        for (int depth = 1; depth < MAX_DEPTH; depth++) {
            String next = unwrapOnce(current);
            if (next == null) {
                break;
            }
            current = next;
        }
        return current;
    }

    private static String unwrapOnce(byte[] xml) {
        XMLStreamReader reader = null;
        try {
            reader = XmlReaderEngine.newFactory()
                    .createXMLStreamReader(new ByteArrayInputStream(xml));
            return unwrapOnce(reader);
        } catch (XMLStreamException e) {
            throw new XmlDeserializationException(
                    "response: cannot read the WCF wrapper: " + e.getMessage(), e);
        } finally {
            closeQuietly(reader);
        }
    }

    private static String unwrapOnce(String xml) {
        XMLStreamReader reader = null;
        try {
            reader = XmlReaderEngine.newFactory()
                    .createXMLStreamReader(new StringReader(xml));
            return unwrapOnce(reader);
        } catch (XMLStreamException e) {
            throw new XmlDeserializationException(
                    "response: cannot read the nested WCF wrapper: " + e.getMessage(), e);
        } finally {
            closeQuietly(reader);
        }
    }

    private static void closeQuietly(XMLStreamReader reader) {
        if (reader == null) {
            return;
        }
        try {
            reader.close();
        } catch (XMLStreamException e) {
            // Nothing can be done about a failure while closing the reader.
        }
    }

    private static String unwrapOnce(XMLStreamReader reader) throws XMLStreamException {
        int event = nextTag(reader);
        if (event != XMLStreamConstants.START_ELEMENT) {
            return null;
        }
        String localName = reader.getLocalName();
        if (WCF_STRING.equals(localName)) {
            return reader.getElementText();
        }
        if (!SOAP_ENVELOPE.equals(localName)) {
            return null;
        }
        if (nextTag(reader) != XMLStreamConstants.START_ELEMENT
                || !SOAP_BODY.equals(reader.getLocalName())) {
            return null;
        }
        if (nextTag(reader) != XMLStreamConstants.START_ELEMENT
                || !WCF_STRING.equals(reader.getLocalName())) {
            return null;
        }
        return reader.getElementText();
    }

    private static int nextTag(XMLStreamReader reader) throws XMLStreamException {
        int event = reader.next();
        while (event != XMLStreamConstants.START_ELEMENT
                && event != XMLStreamConstants.END_ELEMENT
                && event != XMLStreamConstants.END_DOCUMENT) {
            event = reader.next();
        }
        return event;
    }
}
