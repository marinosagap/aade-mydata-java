package io.github.marinosagap.aade.mydata.xml;

import org.w3c.dom.bootstrap.DOMImplementationRegistry;
import org.w3c.dom.ls.DOMImplementationLS;
import org.w3c.dom.ls.LSInput;
import org.w3c.dom.ls.LSResourceResolver;

import java.io.IOException;
import java.net.URL;
import java.util.Set;

/**
 * Resolves the schema locations of the bundled AADE v2.0.2 schemas.
 *
 * <p>The resolver serves exactly the eleven XSD files that ship in the runtime
 * jar. A schema location is reduced to its last path segment and looked up in
 * that fixed set, so an include or import can only ever read a bundled
 * resource: a location that names a local file, a remote URL or any other
 * resource is not opened.</p>
 *
 * <p>The resolver is stateless and therefore safe to share. The {@link LSInput}
 * it returns owns an open stream which the schema compiler closes when it has
 * consumed the resource.</p>
 */
final class BundledSchemaResolver implements LSResourceResolver {

    /** The classpath package that holds the bundled schemas. */
    private static final String SCHEMA_PACKAGE =
            "/io/github/marinosagap/aade/mydata/xsd/v2.0.2/";

    /** The only schema files the resolver may serve. */
    private static final Set<String> SCHEMA_FILES = Set.of(
            "InvoicesDoc-v2.0.2.xsd",
            "SimpleTypes-v2.0.2.xsd",
            "TransportTypes-v2.0.2.xsd",
            "incomeClassification-v2.0.2.xsd",
            "expensesClassification-v2.0.2.xsd",
            "paymentMethods-v2.0.2.xsd",
            "requestedInvoicesDoc-v2.0.2.xsd",
            "RequestVatInfoResponse-v2.0.2.xsd",
            "RequestE3InfoResponse-v2.0.2.xsd",
            "requestedBookInfo-v1.0.xsd",
            "response-v2.0.2.xsd");

    /**
     * Resolves a schema location to a bundled resource.
     *
     * <p>The system identifier is reduced to its last {@code /} segment. A
     * {@code null} identifier or a name that is not one of the eleven bundled
     * schemas resolves to {@code null}, which lets the schema compiler decide
     * whether the location is optional.</p>
     *
     * @param type         the type of the resource, unused
     * @param namespaceURI the namespace of the schema, unused
     * @param publicId     the public identifier, copied to the result
     * @param systemId     the schema location
     * @param baseURI      the base URI of the referring schema, unused
     * @return the bundled input, or {@code null} when the location is unknown
     * @throws IllegalStateException if a permitted schema is missing from the
     *                               classpath or cannot be opened
     */
    @Override
    public LSInput resolveResource(String type, String namespaceURI, String publicId,
                                   String systemId, String baseURI) {
        if (systemId == null) {
            return null;
        }
        String fileName = systemId.substring(systemId.lastIndexOf('/') + 1);
        if (!SCHEMA_FILES.contains(fileName)) {
            return null;
        }
        String resource = SCHEMA_PACKAGE + fileName;
        URL url = BundledSchemaResolver.class.getResource(resource);
        if (url == null) {
            throw new IllegalStateException("Missing bundled schema resource: " + resource);
        }
        LSInput input = newInput();
        input.setPublicId(publicId);
        input.setSystemId(url.toExternalForm());
        input.setBaseURI(url.toExternalForm());
        try {
            input.setByteStream(url.openStream());
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Cannot open bundled schema resource: " + resource, e);
        }
        return input;
    }

    /**
     * Creates an empty DOM level 3 input.
     *
     * @return a new input backed by the platform DOM implementation
     * @throws IllegalStateException if no DOM LS implementation is available
     */
    private static LSInput newInput() {
        try {
            DOMImplementationRegistry registry = DOMImplementationRegistry.newInstance();
            if (registry.getDOMImplementation("LS") instanceof DOMImplementationLS implementation) {
                return implementation.createLSInput();
            }
            throw new IllegalStateException("No DOM level 3 LS implementation is available");
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException e) {
            throw new IllegalStateException("Cannot create an LS input for the bundled schemas", e);
        }
    }
}
