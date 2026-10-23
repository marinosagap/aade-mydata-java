package io.github.marinosagap.aade.mydata.xml;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * The entry point of the myDATA XML codec.
 *
 * <p>The facade is thread-safe: every call creates its own writer, reader or
 * validator, and the reflection, registry and compiled-schema caches it shares
 * are immutable or thread-safe once published.</p>
 *
 * <p>The output is compact UTF-8 with an XML declaration; there is no
 * indentation option. A document is <em>not</em> validated against the AADE
 * schemas while it is written or read: validation is a separate, opt-in step
 * through {@link #validate(Object)}, {@link #validate(Class, byte[])},
 * {@link #validate(Class, InputStream)} or {@link #toValidatedBytes(Object)}.
 * Validation uses only the schemas bundled in the runtime jar, compiles the
 * schema of a root once and never reaches the network.</p>
 *
 * <p>Only the nine supported root documents can be written
 * and read. A type that is not a root, such as
 * {@code CancelledInvoicesDoc}, is rejected with an
 * {@link IllegalArgumentException}.</p>
 *
 * <p>The reader matches the elements of a document to the components of the
 * model by local name, and skips the elements that no component claims
 * together with their complete subtree, so a document that carries fields a
 * later AADE release added can still be read. It never resolves a DTD and
 * never follows an external entity.</p>
 */
public final class MydataXml {

    private MydataXml() {
    }

    /**
     * Writes a root document as an XML string.
     *
     * @param document the document to write
     * @return the XML text
     * @throws NullPointerException     if {@code document} is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported root
     * @throws XmlSerializationException if the document cannot be written
     */
    public static String toXml(Object document) {
        return new String(toBytes(document), StandardCharsets.UTF_8);
    }

    /**
     * Writes a root document as UTF-8 encoded XML.
     *
     * @param document the document to write
     * @return the XML bytes
     * @throws NullPointerException     if {@code document} is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported root
     * @throws XmlSerializationException if the document cannot be written
     */
    public static byte[] toBytes(Object document) {
        Objects.requireNonNull(document, "document");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        write(document, out);
        return out.toByteArray();
    }

    /**
     * Writes a root document as UTF-8 encoded XML into a stream.
     *
     * <p>The stream is flushed when the document is complete, but it is
     * <em>not</em> closed: the caller stays responsible for it.</p>
     *
     * @param document the document to write
     * @param out      the stream to write to
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported root
     * @throws XmlSerializationException if the document cannot be written
     */
    public static void write(Object document, OutputStream out) {
        Objects.requireNonNull(document, "document");
        Objects.requireNonNull(out, "out");
        XmlWriterEngine.write(document, out);
    }

    /**
     * Reads a root document from an XML string.
     *
     * <p>The root element must carry the name and the namespace of the
     * requested document type. Elements that the model does not know are
     * skipped together with their complete subtree, so a document that
     * carries fields a later AADE release added can still be read.</p>
     *
     * @param type the root document type
     * @param xml  the XML text
     * @param <T>  the root document type
     * @return the document
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported root
     * @throws XmlDeserializationException if the document cannot be read
     */
    public static <T> T fromXml(Class<T> type, String xml) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(xml, "xml");
        return XmlReaderEngine.read(type, new StringReader(xml));
    }

    /**
     * Reads a root document from XML bytes.
     *
     * <p>The encoding is the one the XML declaration of the document names,
     * and UTF-8 when it names none.</p>
     *
     * @param type the root document type
     * @param xml  the XML bytes
     * @param <T>  the root document type
     * @return the document
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported root
     * @throws XmlDeserializationException if the document cannot be read
     */
    public static <T> T fromBytes(Class<T> type, byte[] xml) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(xml, "xml");
        return XmlReaderEngine.read(type, new ByteArrayInputStream(xml));
    }

    /**
     * Reads a response root document from XML bytes.
     *
     * <p>AADE responses may be wrapped by the WCF serializer as an escaped
     * XML string, and the namespace of a response root is matched by local
     * name. This method applies both allowances. It is intended for response
     * documents; {@link #fromBytes(Class, byte[])} remains strict for
     * documents that a caller is about to submit.</p>
     *
     * @param type the response root document type
     * @param xml  the XML bytes
     * @param <T>  the response root document type
     * @return the document
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported root
     * @throws XmlDeserializationException if the document cannot be read
     */
    public static <T> T fromResponse(Class<T> type, byte[] xml) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(xml, "xml");
        String unwrapped = WcfUnwrapper.unwrap(xml);
        if (unwrapped != null) {
            return XmlReaderEngine.readResponse(type, new StringReader(unwrapped));
        }
        return XmlReaderEngine.readResponse(type, new ByteArrayInputStream(xml));
    }

    /**
     * Reads a root document from a stream.
     *
     * <p>The stream is never closed: the caller stays responsible for it.</p>
     *
     * @param type the root document type
     * @param in   the stream to read
     * @param <T>  the root document type
     * @return the document
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported root
     * @throws XmlDeserializationException if the document cannot be read
     */
    public static <T> T read(Class<T> type, InputStream in) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(in, "in");
        return XmlReaderEngine.read(type, in);
    }

    /**
     * Validates serialized XML against the bundled schema of a root document
     * type.
     *
     * <p>Validation is opt-in: writing and reading never validate. The schema
     * is compiled the first time a root type is validated and then cached, so
     * later calls only allocate a fresh validator. Only the AADE v2.0.2
     * schemas bundled in the runtime jar are used; the document cannot make the
     * validator read a local file or reach the network, and any
     * {@code xsi:schemaLocation} hint is ignored.</p>
     *
     * @param documentType the root document type
     * @param xml          the UTF-8 encoded document to validate
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported
     *                                  root
     * @throws XmlValidationException   if the document is not valid
     */
    public static void validate(Class<?> documentType, byte[] xml) {
        Objects.requireNonNull(documentType, "documentType");
        Objects.requireNonNull(xml, "xml");
        validate(documentType, new ByteArrayInputStream(xml));
    }

    /**
     * Validates a document read from a stream against the bundled schema of a
     * root document type.
     *
     * <p>The stream is read but never closed: the caller stays responsible for
     * it. See {@link #validate(Class, byte[])} for the validation cost and the
     * bundled-schema policy.</p>
     *
     * @param documentType the root document type
     * @param xml          the document to validate
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported
     *                                  root
     * @throws XmlValidationException   if the document is not valid
     */
    public static void validate(Class<?> documentType, InputStream xml) {
        Objects.requireNonNull(documentType, "documentType");
        Objects.requireNonNull(xml, "xml");
        SchemaRegistry.validate(documentType, xml);
    }

    /**
     * Serializes a root document and validates it against its bundled schema.
     *
     * <p>The document type is inferred from the runtime class of the
     * argument. This is a convenience for the common case of checking a
     * document that was just built; it does not change the opt-in policy of
     * {@link #toBytes(Object)} and {@link #write(Object, OutputStream)}.</p>
     *
     * @param document the document to serialize and validate
     * @throws NullPointerException     if {@code document} is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported
     *                                  root
     * @throws XmlSerializationException if the document cannot be written
     * @throws XmlValidationException   if the serialized document is not valid
     */
    public static void validate(Object document) {
        Objects.requireNonNull(document, "document");
        validate(document.getClass(), toBytes(document));
    }

    /**
     * Serializes a root document, validates it against its bundled schema and
     * returns the UTF-8 encoded XML.
     *
     * <p>The bytes are exactly the bytes {@link #toBytes(Object)} returns;
     * validation does not rewrite the document.</p>
     *
     * @param document the document to serialize and validate
     * @return the validated UTF-8 XML bytes
     * @throws NullPointerException     if {@code document} is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported
     *                                  root
     * @throws XmlSerializationException if the document cannot be written
     * @throws XmlValidationException   if the serialized document is not valid
     */
    public static byte[] toValidatedBytes(Object document) {
        Objects.requireNonNull(document, "document");
        byte[] bytes = toBytes(document);
        validate(document.getClass(), bytes);
        return bytes;
    }
}
