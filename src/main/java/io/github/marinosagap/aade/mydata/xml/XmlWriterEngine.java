package io.github.marinosagap.aade.mydata.xml;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The StAX writer that turns the model records into myDATA XML.
 *
 * <p>The writer walks the records reflectively: a record component is written
 * as an element named after the component, in declaration order, and a
 * {@code null} component is omitted. A nested record is written as a wrapper
 * element in the namespace of the record that declares it, followed by the
 * components of the nested record in the namespace of that record's own
 * schema type.</p>
 *
 * <p>The namespaces that are not the default namespace of the document are
 * written with the prefixes the root document declares. Every prefix the root
 * document supports is declared on the root element, whether the document
 * uses it or not, so that the prefix set of a document depends only on its
 * type.</p>
 */
final class XmlWriterEngine {

    private XmlWriterEngine() {
    }

    /**
     * Writes a root document as XML.
     *
     * @param document the document to write
     * @param out      the stream to write to; it is flushed but never closed
     * @throws NullPointerException     if an argument is {@code null}
     * @throws IllegalArgumentException if the document type is not a supported root
     * @throws XmlSerializationException if the document cannot be written
     */
    static void write(Object document, OutputStream out) {
        Objects.requireNonNull(document, "document");
        Objects.requireNonNull(out, "out");
        DocumentDescriptor descriptor = DocumentRegistry.descriptorFor(document.getClass());
        new Serializer(descriptor).writeDocument(document, out);
    }

    /**
     * The state of one serialization: the writer, the root descriptor and the
     * path of the element that is currently being written.
     */
    private static final class Serializer {

        /** The descriptor of the root document. */
        private final DocumentDescriptor descriptor;

        /** The namespace of the root element, which is also the default namespace. */
        private final String rootNamespace;

        /** The names of the elements on the path to the element being written. */
        private final Deque<String> path = new ArrayDeque<>();

        /** The StAX writer. */
        private XMLStreamWriter writer;

        Serializer(DocumentDescriptor descriptor) {
            this.descriptor = descriptor;
            this.rootNamespace = descriptor.namespace();
        }

        void writeDocument(Object document, OutputStream out) {
            String rootBodyNamespace = DocumentRegistry.contentNamespace(document.getClass());
            path.addLast(descriptor.elementName());
            try {
                XMLOutputFactory factory = XMLOutputFactory.newFactory();
                writer = factory.createXMLStreamWriter(out, "UTF-8");
                writer.writeStartDocument("UTF-8", "1.0");
                writeRootElement();
                declarePrefixes();
                writeBody(document, rootBodyNamespace);
                writer.writeEndElement();
                writer.writeEndDocument();
                writer.flush();
            } catch (XMLStreamException e) {
                throw failure(e);
            } finally {
                path.removeLast();
            }
        }

        private void writeRootElement() throws XMLStreamException {
            if (rootNamespace.isEmpty()) {
                writer.writeStartElement(descriptor.elementName());
                return;
            }
            writer.setDefaultNamespace(rootNamespace);
            writer.writeStartElement("", descriptor.elementName(), rootNamespace);
            writer.writeDefaultNamespace(rootNamespace);
        }

        /**
         * Declares every prefix the root document supports, whether the
         * document uses it or not. The prefixes are declared in a stable
         * order, so that the same document always produces the same bytes.
         */
        private void declarePrefixes() throws XMLStreamException {
            List<Map.Entry<String, String>> entries =
                    new ArrayList<>(descriptor.prefixByNamespace().entrySet());
            entries.sort(Map.Entry.comparingByValue());
            for (Map.Entry<String, String> entry : entries) {
                String namespace = entry.getKey();
                String prefix = entry.getValue();
                writer.setPrefix(prefix, namespace);
                writer.writeNamespace(prefix, namespace);
            }
        }

        private void writeBody(Object record, String bodyNamespace) {
            RecordModel model = ModelIntrospector.model(record.getClass());
            for (ComponentModel component : model.components()) {
                path.addLast(component.name());
                try {
                    Object value = read(component, record);
                    if (value == null) {
                        continue;
                    }
                    if (component.list()) {
                        for (Object item : (List<?>) value) {
                            if (item == null) {
                                throw failure(new NullPointerException("null list item"));
                            }
                            writeValue(component, item, model.type(), bodyNamespace);
                        }
                    } else {
                        writeValue(component, value, model.type(), bodyNamespace);
                    }
                } finally {
                    path.removeLast();
                }
            }
        }

        private void writeValue(ComponentModel component, Object value, Class<?> parentType,
                                String bodyNamespace) {
            String name = component.name();
            try {
                if (isNested(component)) {
                    startElement(name, bodyNamespace);
                    writeBody(value, childBodyNamespace(parentType, name, value.getClass()));
                    writer.writeEndElement();
                } else {
                    startElement(name, bodyNamespace);
                    writer.writeCharacters(ScalarCodec.format(value));
                    writer.writeEndElement();
                }
            } catch (XMLStreamException e) {
                throw failure(e);
            }
        }

        /**
         * Starts an element in the given namespace, using the prefix the root
         * document declares for it.
         */
        private void startElement(String localName, String namespace) throws XMLStreamException {
            if (namespace.equals(rootNamespace)) {
                writer.writeStartElement(localName);
                return;
            }
            String prefix = descriptor.prefixByNamespace().get(namespace);
            if (prefix == null) {
                throw new XmlSerializationException("No prefix declared for namespace "
                        + namespace + " in " + descriptor.elementName());
            }
            writer.writeStartElement(prefix, localName, namespace);
        }

        private Object read(ComponentModel component, Object record) {
            try {
                return component.component().getAccessor().invoke(record);
            } catch (IllegalAccessException e) {
                throw failure(e);
            } catch (InvocationTargetException e) {
                throw failure(e.getCause() == null ? e : e.getCause());
            }
        }

        /**
         * Returns the namespace of the body of a nested record: the namespace
         * of the record's own schema type, unless the parent record overrides
         * it.
         */
        private String childBodyNamespace(Class<?> parentType, String componentName,
                                          Class<?> childType) {
            String override = DocumentRegistry.bodyNamespaceOverride(parentType, componentName);
            return override != null ? override : DocumentRegistry.contentNamespace(childType);
        }

        private boolean isNested(ComponentModel component) {
            return component.kind() == ValueKind.RECORD || component.kind() == ValueKind.PARTY;
        }

        private XmlSerializationException failure(Throwable cause) {
            return new XmlSerializationException(
                    "Cannot serialize " + String.join("/", path) + ": " + cause.getMessage(), cause);
        }
    }
}
