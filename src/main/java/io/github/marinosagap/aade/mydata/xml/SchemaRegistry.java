package io.github.marinosagap.aade.mydata.xml;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Validates serialized myDATA documents against the bundled AADE v2.0.2
 * schemas.
 *
 * <p>One compiled {@link Schema} is cached per root document type. Schema
 * compilation is expensive and the compiled schemas are immutable and
 * thread-safe, so the cache is filled lazily and shared. A {@link Validator}
 * is not thread-safe, so every call creates a new one.</p>
 *
 * <p>The schemas are compiled from the classpath only. The factory disables
 * external DTD and schema access and is given a {@link BundledSchemaResolver},
 * which serves only the eleven bundled files, so validation works offline and
 * cannot read a local file or reach the network. The caller's stream is never
 * closed.</p>
 */
final class SchemaRegistry {

    /** The classpath package that holds the bundled schemas. */
    private static final String SCHEMA_PACKAGE =
            "/io/github/marinosagap/aade/mydata/xsd/v2.0.2/";

    /** The compiled schema of every root document type that has been validated. */
    private static final ConcurrentHashMap<Class<?>, Schema> SCHEMA_CACHE =
            new ConcurrentHashMap<>();

    private SchemaRegistry() {
    }

    /**
     * Validates a serialized root document against its bundled schema.
     *
     * <p>The document type must be one of the nine supported roots. The
     * stream is read but never closed: the caller stays responsible for it.</p>
     *
     * @param documentType the root document type
     * @param xml          the document to validate
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported
     *                                  root
     * @throws XmlValidationException   if the document is not valid
     */
    static void validate(Class<?> documentType, InputStream xml) {
        Objects.requireNonNull(documentType, "documentType");
        Objects.requireNonNull(xml, "xml");
        DocumentDescriptor descriptor = DocumentRegistry.descriptorFor(documentType);
        Validator validator = newValidator(descriptor);
        try {
            validator.validate(new StreamSource(new NonClosingInputStream(xml)));
        } catch (SAXException e) {
            throw failure(descriptor, e);
        } catch (IOException e) {
            throw new XmlValidationException(
                    descriptor.schemaFile() + ": cannot read the document: " + e.getMessage(),
                    descriptor.schemaFile(), -1, -1, e);
        }
    }

    /**
     * Returns a new validator configured for the given root document.
     *
     * @param descriptor the descriptor of the root document
     * @return a validator for the cached schema
     * @throws XmlValidationException if the schema cannot be loaded or the
     *                                validator cannot be secured
     */
    private static Validator newValidator(DocumentDescriptor descriptor) {
        try {
            Validator validator = schemaFor(descriptor).newValidator();
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            validator.setErrorHandler(StrictErrorHandler.INSTANCE);
            return validator;
        } catch (SAXException e) {
            throw failure(descriptor, e);
        }
    }

    /**
     * Returns the compiled schema of a root document, compiling it on first
     * use.
     *
     * @param descriptor the descriptor of the root document
     * @return the cached schema
     * @throws XmlValidationException if the schema cannot be compiled
     */
    private static Schema schemaFor(DocumentDescriptor descriptor) {
        return SCHEMA_CACHE.computeIfAbsent(descriptor.type(), type -> load(descriptor));
    }

    /**
     * Compiles the bundled schema of a root document.
     *
     * @param descriptor the descriptor of the root document
     * @return the compiled schema
     * @throws XmlValidationException if the resource is missing or invalid
     */
    private static Schema load(DocumentDescriptor descriptor) {
        String resource = SCHEMA_PACKAGE + descriptor.schemaFile();
        URL url = SchemaRegistry.class.getResource(resource);
        if (url == null) {
            throw new XmlValidationException(
                    "Missing bundled schema: " + resource,
                    descriptor.schemaFile(), -1, -1, null);
        }
        try (InputStream in = url.openStream()) {
            SchemaFactory factory = SchemaFactory.newInstance(
                    XMLConstants.W3C_XML_SCHEMA_NS_URI);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            factory.setResourceResolver(new BundledSchemaResolver());
            StreamSource source = new StreamSource(in);
            source.setSystemId(url.toExternalForm());
            return factory.newSchema(source);
        } catch (IllegalStateException e) {
            throw new XmlValidationException(
                    descriptor.schemaFile() + ": cannot load the bundled schema: "
                            + e.getMessage(),
                    descriptor.schemaFile(), -1, -1, e);
        } catch (SAXException e) {
            throw failure(descriptor, e);
        } catch (IOException e) {
            throw new XmlValidationException(
                    descriptor.schemaFile() + ": cannot read the bundled schema: "
                            + e.getMessage(),
                    descriptor.schemaFile(), -1, -1, e);
        }
    }

    /**
     * Wraps a validation failure, adding the schema file and the position when
     * the cause chain carries a {@link SAXParseException}.
     *
     * @param descriptor the descriptor of the root document
     * @param cause      the failure reported by the schema compiler or validator
     * @return the typed exception to throw
     */
    private static XmlValidationException failure(DocumentDescriptor descriptor, SAXException cause) {
        SAXParseException parseFailure = findParseFailure(cause);
        if (parseFailure == null) {
            return new XmlValidationException(
                    "Validation against " + descriptor.schemaFile() + " failed: "
                            + cause.getMessage(),
                    descriptor.schemaFile(), -1, -1, cause);
        }
        int line = parseFailure.getLineNumber();
        int column = parseFailure.getColumnNumber();
        String message = descriptor.schemaFile() + ":" + line + ":" + column + ": "
                + parseFailure.getMessage();
        return new XmlValidationException(
                message, descriptor.schemaFile(), line, column, parseFailure);
    }

    /**
     * Finds the first {@link SAXParseException} in a cause chain.
     *
     * @param cause the failure to inspect
     * @return the parse failure, or {@code null} when there is none
     */
    private static SAXParseException findParseFailure(Throwable cause) {
        for (Throwable current = cause; current != null; current = current.getCause()) {
            if (current instanceof SAXParseException parseFailure) {
                return parseFailure;
            }
        }
        return null;
    }

    /**
     * An error handler that turns every schema error into a failure.
     *
     * <p>Without it the platform validator only reports errors to a handler
     * that does nothing, and an invalid document would pass silently.</p>
     */
    private static final class StrictErrorHandler implements ErrorHandler {

        /** The shared handler, which holds no state. */
        private static final StrictErrorHandler INSTANCE = new StrictErrorHandler();

        private StrictErrorHandler() {
        }

        @Override
        public void warning(SAXParseException exception) {
            // Warnings do not make a document invalid.
        }

        @Override
        public void error(SAXParseException exception) throws SAXException {
            throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            throw exception;
        }
    }

    /**
     * An input stream that ignores {@link #close()}.
     *
     * <p>It protects the stream of the caller from a validator implementation
     * that closes the source after reading it.</p>
     */
    private static final class NonClosingInputStream extends FilterInputStream {

        NonClosingInputStream(InputStream in) {
            super(in);
        }

        @Override
        public void close() {
            // The caller owns the stream.
        }
    }
}
