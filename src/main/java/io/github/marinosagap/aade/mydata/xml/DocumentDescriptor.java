package io.github.marinosagap.aade.mydata.xml;

import java.util.Map;
import java.util.Objects;

/**
 * Describes one supported root document: the Java type, the XML element it is
 * written as, the namespace of that element, the bundled XSD it validates
 * against and the namespace prefixes the document may use.
 *
 * @param type              the Java model type of the root document
 * @param elementName       the local name of the root XML element
 * @param namespace         the namespace of the root XML element
 * @param schemaFile        the file name of the bundled XSD, without any path
 * @param prefixByNamespace the prefixes declared on the root, keyed by namespace
 */
record DocumentDescriptor(
        Class<?> type,
        String elementName,
        String namespace,
        String schemaFile,
        Map<String, String> prefixByNamespace) {

    DocumentDescriptor {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(elementName, "elementName");
        Objects.requireNonNull(namespace, "namespace");
        Objects.requireNonNull(schemaFile, "schemaFile");
        Objects.requireNonNull(prefixByNamespace, "prefixByNamespace");
        prefixByNamespace = Map.copyOf(prefixByNamespace);
    }
}
