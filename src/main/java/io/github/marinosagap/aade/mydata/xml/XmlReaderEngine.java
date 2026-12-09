package io.github.marinosagap.aade.mydata.xml;

import javax.xml.XMLConstants;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.FilterInputStream;
import java.io.FilterReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The StAX reader that turns myDATA XML back into model records.
 *
 * <p>The reader walks the document reflectively, like the writer does in the
 * other direction: the elements of a record are matched to its components by
 * local name, and the values are converted to the declared type of the
 * component. Elements that no component claims are skipped together with
 * their complete subtree, so a document that carries fields a later AADE
 * release added can still be read.</p>
 *
 * <p>The reader is namespace-aware: the root element must carry the name and
 * the namespace of the requested document type, while the nested elements are
 * matched by local name alone, because the AADE schemas reuse the same
 * element names in several namespaces.</p>
 *
 * <p>The reader never resolves a DTD and never follows an external entity, so
 * a document cannot make the client read a local file or reach the network.
 * The stream of the caller is never closed either.</p>
 */
final class XmlReaderEngine {

    private XmlReaderEngine() {
    }

    /**
     * Reads a root document from a stream.
     *
     * @param type the root document type
     * @param in   the stream to read; it is never closed
     * @param <T>  the root document type
     * @return the document
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the type is not a supported root
     * @throws XmlDeserializationException if the document cannot be read
     */
    static <T> T read(Class<T> type, InputStream in) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(in, "in");
        DocumentDescriptor descriptor = DocumentRegistry.descriptorFor(type);
        XMLStreamReader reader = createReader(descriptor, new NonClosingInputStream(in));
        try {
            return type.cast(new Deserializer(reader, descriptor).readRoot(type));
        } catch (XMLStreamException e) {
            throw new XmlDeserializationException(descriptor.elementName()
                    + ": cannot read the document: " + e.getMessage(), e);
        } finally {
            closeQuietly(reader);
        }
    }

    /**
     * Reads a root document from a character reader.
     *
     * @param type   the root document type
     * @param source the reader to read; it is never closed
     * @param <T>    the root document type
     * @return the document
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the type is not a supported root
     * @throws XmlDeserializationException if the document cannot be read
     */
    static <T> T read(Class<T> type, Reader source) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(source, "source");
        DocumentDescriptor descriptor = DocumentRegistry.descriptorFor(type);
        XMLStreamReader reader = createReader(descriptor, new NonClosingReader(source));
        try {
            return type.cast(new Deserializer(reader, descriptor).readRoot(type));
        } catch (XMLStreamException e) {
            throw new XmlDeserializationException(descriptor.elementName()
                    + ": cannot read the document: " + e.getMessage(), e);
        } finally {
            closeQuietly(reader);
        }
    }

    /**
     * Reads a response document from a stream.
     *
     * <p>Response decoding differs from submission decoding in two ways:
     * an outer WCF string wrapper is removed, and the root element is matched
     * by local name rather than by namespace. The stream is never closed.</p>
     *
     * @param type the response root document type
     * @param in   the stream to read
     * @param <T>  the response root document type
     * @return the document
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the type is not a supported root
     * @throws XmlDeserializationException if the document cannot be read
     */
    static <T> T readResponse(Class<T> type, InputStream in) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(in, "in");
        DocumentDescriptor descriptor = DocumentRegistry.descriptorFor(type);
        XMLStreamReader reader = createReader(descriptor, new NonClosingInputStream(in));
        try {
            return type.cast(new Deserializer(reader, descriptor, false).readRoot(type));
        } catch (XMLStreamException e) {
            throw new XmlDeserializationException(descriptor.elementName()
                    + ": cannot read the response document: " + e.getMessage(), e);
        } finally {
            closeQuietly(reader);
        }
    }

    /**
     * Reads a response document from a character reader.
     *
     * <p>The reader is never closed. See
     * {@link #readResponse(Class, InputStream)} for the response decoding
     * rules.</p>
     *
     * @param type   the response root document type
     * @param source the reader to read
     * @param <T>    the response root document type
     * @return the document
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the type is not a supported root
     * @throws XmlDeserializationException if the document cannot be read
     */
    static <T> T readResponse(Class<T> type, Reader source) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(source, "source");
        DocumentDescriptor descriptor = DocumentRegistry.descriptorFor(type);
        XMLStreamReader reader = createReader(descriptor, new NonClosingReader(source));
        try {
            return type.cast(new Deserializer(reader, descriptor, false).readRoot(type));
        } catch (XMLStreamException e) {
            throw new XmlDeserializationException(descriptor.elementName()
                    + ": cannot read the response document: " + e.getMessage(), e);
        } finally {
            closeQuietly(reader);
        }
    }

    /**
     * Upper bound for the JDK's entity size limits, in characters.
     *
     * <p>The JDK counts every character a predefined entity reference
     * ({@code &lt;}, {@code &gt;}, {@code &amp;}, ...) produces against
     * {@code jdk.xml.maxGeneralEntitySizeLimit} and
     * {@code jdk.xml.totalEntitySizeLimit}. JDK 24 and later ship both at
     * 100,000, while a myDATA response carries its document as escaped text
     * inside a WCF {@code <string>}: two references per tag, so a book of a
     * few thousand invoices passes the default. With DTDs disabled there are
     * no user-defined entities and nothing can expand, so the limit only
     * needs to cover a large response.</p>
     */
    static final int ENTITY_SIZE_LIMIT = 64 * 1024 * 1024;

    private static final String MAX_GENERAL_ENTITY_SIZE = "jdk.xml.maxGeneralEntitySizeLimit";
    private static final String TOTAL_ENTITY_SIZE = "jdk.xml.totalEntitySizeLimit";

    /**
     * Creates the StAX reader of a document.
     *
     * <p>DTD support and external entities are disabled, and the optional
     * external DTD property is emptied when the implementation accepts it.
     * The JDK's entity size limits are raised to {@link #ENTITY_SIZE_LIMIT}
     * when the implementation knows them.</p>
     */
    static XMLInputFactory newFactory() {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.IS_NAMESPACE_AWARE, Boolean.TRUE);
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, Boolean.FALSE);
        setIfSupported(factory, XMLConstants.ACCESS_EXTERNAL_DTD, "");
        setIfSupported(factory, MAX_GENERAL_ENTITY_SIZE, String.valueOf(ENTITY_SIZE_LIMIT));
        setIfSupported(factory, TOTAL_ENTITY_SIZE, String.valueOf(ENTITY_SIZE_LIMIT));
        return factory;
    }

    /** Sets an implementation-specific property; another StAX implementation may not know it. */
    private static void setIfSupported(XMLInputFactory factory, String name, Object value) {
        try {
            factory.setProperty(name, value);
        } catch (IllegalArgumentException e) {
            // Optional: DTD support is already disabled, and an implementation
            // without these properties has no such limits to lift.
        }
    }

    /**
     * Creates the StAX reader of a document read from a stream.
     */
    private static XMLStreamReader createReader(DocumentDescriptor descriptor, InputStream in) {
        try {
            return newFactory().createXMLStreamReader(in);
        } catch (XMLStreamException e) {
            throw new XmlDeserializationException(
                    descriptor.elementName() + ": cannot read the document: " + e.getMessage(), e);
        }
    }

    /**
     * Creates the StAX reader of a document read from a character reader.
     */
    private static XMLStreamReader createReader(DocumentDescriptor descriptor, Reader source) {
        try {
            return newFactory().createXMLStreamReader(source);
        } catch (XMLStreamException e) {
            throw new XmlDeserializationException(
                    descriptor.elementName() + ": cannot read the document: " + e.getMessage(), e);
        }
    }

    private static void closeQuietly(XMLStreamReader reader) {
        try {
            reader.close();
        } catch (XMLStreamException e) {
            // Nothing can be done about a failure while closing the reader.
        }
    }

    /**
     * The state of one deserialization: the reader, the root descriptor and
     * the path of the element that is currently being read.
     */
    private static final class Deserializer {

        /** The StAX reader. */
        private final XMLStreamReader reader;

        /** The descriptor of the root document. */
        private final DocumentDescriptor descriptor;

        /** Whether the root namespace must match the descriptor exactly. */
        private final boolean strictRootNamespace;

        /** The names of the elements on the path to the element being read. */
        private final Deque<String> path = new ArrayDeque<>();

        Deserializer(XMLStreamReader reader, DocumentDescriptor descriptor) {
            this(reader, descriptor, true);
        }

        Deserializer(XMLStreamReader reader, DocumentDescriptor descriptor,
                     boolean strictRootNamespace) {
            this.reader = reader;
            this.descriptor = descriptor;
            this.strictRootNamespace = strictRootNamespace;
        }

        /**
         * Reads the root element and the record it holds.
         *
         * @param type the root document type
         * @return the document
         * @throws XMLStreamException if the document is not well formed
         */
        Object readRoot(Class<?> type) throws XMLStreamException {
            path.addLast(descriptor.elementName());
            int event = nextTag();
            if (event != XMLStreamConstants.START_ELEMENT) {
                throw failure("no root element found");
            }
            String localName = reader.getLocalName();
            String namespace = namespace();
            boolean wrongName = !descriptor.elementName().equals(localName);
            boolean wrongNamespace = strictRootNamespace
                    && !descriptor.namespace().equals(namespace);
            if (wrongName || wrongNamespace) {
                throw failure("unexpected root element, expected " + descriptor.elementName()
                        + " in namespace '" + descriptor.namespace() + "' but found " + localName
                        + " in namespace '" + namespace + "'");
            }
            Object document = readRecord(type);
            event = nextTag();
            if (event != XMLStreamConstants.END_DOCUMENT) {
                throw failure("unexpected content after the root element");
            }
            return document;
        }

        /**
         * Reads a record: the elements of the current element are matched to
         * the components of the record and the record is rebuilt from them.
         *
         * @param type the record type
         * @return the record
         */
        Object readRecord(Class<?> type) {
            try {
                return readRecordContent(type);
            } catch (XMLStreamException e) {
                throw failure("cannot read the element: " + e.getMessage(), e);
            }
        }

        /**
         * Reads the components of the element the reader is on.
         *
         * @param type the record type
         * @return the record
         * @throws XMLStreamException if the document is not well formed
         */
        private Object readRecordContent(Class<?> type) throws XMLStreamException {
            RecordModel model = ModelIntrospector.model(type);
            List<ComponentModel> components = model.components();
            Object[] args = new Object[components.size()];
            boolean[] seen = new boolean[components.size()];
            List<List<Object>> items = new ArrayList<>(
                    Collections.nCopies(components.size(), (List<Object>) null));
            // The lists are collected separately and handed to the constructor
            // at the end, so that an absent list stays null.
            Map<String, Integer> indexByName = new HashMap<>();
            for (int index = 0; index < components.size(); index++) {
                indexByName.put(components.get(index).name(), index);
            }
            int event = nextTag();
            while (event == XMLStreamConstants.START_ELEMENT) {
                String name = ModelIntrospector.canonicalComponentName(
                        type, reader.getLocalName());
                Integer index = indexByName.get(name);
                if (index == null) {
                    skipElement();
                    event = nextTag();
                    continue;
                }
                ComponentModel component = components.get(index);
                path.addLast(name);
                try {
                    if (component.list()) {
                        Object value = readValue(component);
                        if (value == null) {
                            throw failure("an empty element cannot fill a list item");
                        }
                        List<Object> list = items.get(index);
                        if (list == null) {
                            list = new ArrayList<>();
                            items.set(index, list);
                        }
                        list.add(value);
                    } else {
                        if (seen[index]) {
                            throw failure("duplicate element");
                        }
                        args[index] = readValue(component);
                        seen[index] = true;
                    }
                } finally {
                    path.removeLast();
                }
                event = nextTag();
            }
            if (event == XMLStreamConstants.END_DOCUMENT) {
                throw failure("the document ends inside the element");
            }
            if (event != XMLStreamConstants.END_ELEMENT) {
                throw failure("unexpected content inside the element");
            }
            for (int index = 0; index < components.size(); index++) {
                if (components.get(index).list()) {
                    args[index] = items.get(index);
                }
            }
            return construct(model, args);
        }

        /**
         * Reads the value of a component: a nested record or a scalar.
         *
         * @param component the component to read
         * @return the value
         */
        Object readValue(ComponentModel component) {
            Class<?> target = component.list() ? component.elementType() : component.rawType();
            try {
                if (component.kind() == ValueKind.RECORD) {
                    return readRecord(target);
                }
                if (component.kind() == ValueKind.PARTY) {
                    return readRecord(ModelIntrospector.partyImplementation(component.name()));
                }
                return parseScalar(target, reader.getElementText());
            } catch (XMLStreamException e) {
                throw failure("cannot read the element: " + e.getMessage(), e);
            }
        }

        /**
         * Converts the text of a scalar element.
         *
         * <p>The text of a string is kept as it was written; the text of every
         * other scalar is trimmed, and an empty text reads as {@code null}.</p>
         */
        Object parseScalar(Class<?> target, String text) {
            if (String.class.equals(target)) {
                return text;
            }
            String trimmed = text.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            try {
                return ScalarCodec.parse(target, trimmed);
            } catch (RuntimeException e) {
                throw failure("cannot read '" + trimmed + "' as " + target.getSimpleName(), e);
            }
        }

        /**
         * Rebuilds a record from the values read for its components.
         */
        Object construct(RecordModel model, Object[] args) {
            try {
                return model.constructor().newInstance(args);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause() == null ? e : e.getCause();
                throw failure("cannot build " + model.type().getSimpleName() + ": "
                        + cause.getMessage(), cause);
            } catch (ReflectiveOperationException e) {
                throw failure("cannot build " + model.type().getSimpleName(), e);
            }
        }

        /**
         * Skips the element the reader is on, together with its whole subtree.
         */
        void skipElement() throws XMLStreamException {
            int depth = 1;
            while (depth > 0) {
                int event = reader.next();
                if (event == XMLStreamConstants.START_ELEMENT) {
                    depth++;
                } else if (event == XMLStreamConstants.END_ELEMENT) {
                    depth--;
                }
            }
        }

        /**
         * Moves to the next element, skipping the text, the comments and the
         * processing instructions between the elements.
         *
         * <p>A DTD declaration is rejected: the reader never resolves a
         * document type definition, so a document cannot smuggle an entity
         * that reads a local file or reaches the network.</p>
         */
        int nextTag() throws XMLStreamException {
            int event = reader.next();
            while (event == XMLStreamConstants.CHARACTERS
                    || event == XMLStreamConstants.SPACE
                    || event == XMLStreamConstants.COMMENT
                    || event == XMLStreamConstants.PROCESSING_INSTRUCTION) {
                event = reader.next();
            }
            if (event == XMLStreamConstants.DTD) {
                throw failure("a DTD declaration is not allowed");
            }
            return event;
        }

        /**
         * Returns the namespace of the element the reader is on, with the
         * absent namespace normalized to the empty string.
         */
        String namespace() {
            String namespace = reader.getNamespaceURI();
            return namespace == null ? "" : namespace;
        }

        /**
         * Returns the path of the element being read, for example
         * {@code InvoicesDoc/invoice/invoiceHeader}.
         */
        String currentPath() {
            return String.join("/", path);
        }

        XmlDeserializationException failure(String message) {
            return new XmlDeserializationException(currentPath() + ": " + message);
        }

        XmlDeserializationException failure(String message, Throwable cause) {
            return new XmlDeserializationException(currentPath() + ": " + message, cause);
        }
    }

    /**
     * An input stream that ignores a close request, so that closing the StAX
     * reader leaves the stream of the caller open.
     */
    private static final class NonClosingInputStream extends FilterInputStream {

        NonClosingInputStream(InputStream in) {
            super(in);
        }

        @Override
        public void close() throws IOException {
            // The stream of the caller stays open.
        }
    }

    /**
     * A character reader that ignores a close request, so that closing the
     * StAX reader leaves the reader of the caller open.
     */
    private static final class NonClosingReader extends FilterReader {

        NonClosingReader(Reader in) {
            super(in);
        }

        @Override
        public void close() throws IOException {
            // The reader of the caller stays open.
        }
    }
}
