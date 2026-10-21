package io.github.marinosagap.aade.mydata.xml;

/**
 * Thrown when a myDATA document cannot be validated against its bundled AADE
 * schema.
 *
 * <p>The message names the schema file and, when the failure carries a
 * position, the line and the column, for example
 * {@code InvoicesDoc-v2.0.2.xsd:42:17: cvc-complex-type.2.4.a: ...}. The
 * location is also available from {@link #schemaFile()}, {@link #line()} and
 * {@link #column()} without parsing the message. For an invalid document the
 * position refers to the XML document; for a schema that cannot be compiled it
 * refers to the bundled XSD resource.</p>
 *
 * <p>The cause is the original {@code SAXParseException} when the validator
 * reported one, so a caller can inspect the schema diagnostics directly. When
 * the failure is not positional, for example a schema that cannot be compiled,
 * the line and the column are {@code -1} and the schema file may be
 * {@code null}.</p>
 */
public final class XmlValidationException extends MydataXmlException {

    private static final long serialVersionUID = 1L;

    /** The file name of the schema, or {@code null} when it is not known. */
    private final String schemaFile;

    /** The line of the failure, or {@code -1} when it is not known. */
    private final int line;

    /** The column of the failure, or {@code -1} when it is not known. */
    private final int column;

    /**
     * Creates an exception with a message and a cause but no position.
     *
     * <p>{@link #schemaFile()} is {@code null} and {@link #line()} and
     * {@link #column()} are {@code -1}.</p>
     *
     * @param message the detail message
     * @param cause   the underlying failure
     */
    public XmlValidationException(String message, Throwable cause) {
        this(message, null, -1, -1, cause);
    }

    /**
     * Creates an exception that names the schema file and the position of the
     * failure.
     *
     * @param message    the detail message
     * @param schemaFile the file name of the schema, or {@code null} when it is
     *                   not known
     * @param line       the line of the failure, or {@code -1} when it is not
     *                   known
     * @param column     the column of the failure, or {@code -1} when it is not
     *                   known
     * @param cause      the underlying failure
     */
    public XmlValidationException(
            String message, String schemaFile, int line, int column, Throwable cause) {
        super(message, cause);
        this.schemaFile = schemaFile;
        this.line = line;
        this.column = column;
    }

    /**
     * Returns the file name of the schema that rejected the document.
     *
     * <p>The name is the bare bundled file name, for example
     * {@code InvoicesDoc-v2.0.2.xsd}, not a path or a URL.</p>
     *
     * @return the schema file name, or {@code null} when it is not known
     */
    public String schemaFile() {
        return schemaFile;
    }

    /**
     * Returns the line at which validation failed.
     *
     * <p>For an invalid document the line belongs to the XML document; for a
     * schema that cannot be compiled it belongs to the bundled XSD resource.</p>
     *
     * @return the one-based line, or {@code -1} when the failure is not
     *         positional
     */
    public int line() {
        return line;
    }

    /**
     * Returns the column at which validation failed.
     *
     * <p>For an invalid document the column belongs to the XML document; for a
     * schema that cannot be compiled it belongs to the bundled XSD resource.</p>
     *
     * @return the one-based column, or {@code -1} when the failure is not
     *         positional
     */
    public int column() {
        return column;
    }
}
