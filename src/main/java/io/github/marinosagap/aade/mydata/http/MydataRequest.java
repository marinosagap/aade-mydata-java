package io.github.marinosagap.aade.mydata.http;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * An immutable HTTP request to the myDATA ERP channel.
 *
 * <p>The path is relative to the configured base URI and is deliberately
 * restricted to a small ASCII alphabet. It cannot contain a scheme, authority,
 * query, fragment or {@code .}/{@code ..} segment, so a request cannot escape
 * the base URI or redirect credentials to another origin.</p>
 *
 * <p>Query names and values and custom header names and values are validated.
 * Header names are normalised to lowercase. The authentication, accept,
 * content-type, user-agent and HTTP framing headers are reserved and cannot be
 * overridden by a request.</p>
 *
 * <p>The request is immutable: the maps and lists are copied in the canonical
 * constructor, and {@link #body()} returns a defensive copy.</p>
 *
 * @param method  the HTTP method
 * @param path    the safe path relative to the configured base URI
 * @param query   the query parameters in insertion order
 * @param headers the custom headers with lowercase names
 * @param body    the request body bytes
 */
public record MydataRequest(
        HttpMethod method,
        String path,
        Map<String, List<String>> query,
        Map<String, String> headers,
        byte[] body) {

    static final Set<String> RESERVED_HEADERS = Set.of(
            "aade-user-id",
            "ocp-apim-subscription-key",
            "accept",
            "content-type",
            "user-agent",
            "host",
            "content-length",
            "connection",
            "expect",
            "upgrade",
            "transfer-encoding");

    private static final Pattern PATH_PATTERN =
            Pattern.compile("[A-Za-z0-9._~-]+(?:/[A-Za-z0-9._~-]+)*");
    private static final Pattern HEADER_NAME_PATTERN =
            Pattern.compile("[!#$%&'*+.^_`|~0-9A-Za-z-]+");
    private static final byte[] EMPTY_BODY = new byte[0];

    /**
     * Validates and copies the request.
     *
     * @param method  the HTTP method
     * @param path    the safe path relative to the configured base URI
     * @param query   the query parameters in insertion order
     * @param headers the custom headers with lowercase names
     * @param body    the request body bytes
     * @throws NullPointerException     if {@code method}, {@code query},
     *                                  {@code headers} or {@code body} is
     *                                  {@code null}
     * @throws IllegalArgumentException if the path is {@code null}, blank or
     *                                  unsafe, a query or header value is
     *                                  invalid, or a GET request has a body
     */
    public MydataRequest {
        method = Objects.requireNonNull(method, "method");
        path = requirePath(path);
        query = copyQuery(query);
        headers = copyHeaders(headers);
        body = Objects.requireNonNull(body, "body").clone();
        if (method == HttpMethod.GET && body.length > 0) {
            throw new IllegalArgumentException("GET requests must have an empty body");
        }
    }

    /**
     * Creates a {@code GET} request with no body.
     *
     * @param path the path relative to the base URI
     * @return the request
     * @throws IllegalArgumentException if the path is invalid
     */
    public static MydataRequest get(String path) {
        return new MydataRequest(
                HttpMethod.GET, path, Map.of(), Map.of(), EMPTY_BODY);
    }

    /**
     * Creates a {@code POST} request.
     *
     * @param path the path relative to the base URI
     * @param body the request body, copied defensively; may be empty
     * @return the request
     * @throws IllegalArgumentException if the path is invalid
     */
    public static MydataRequest post(String path, byte[] body) {
        return new MydataRequest(
                HttpMethod.POST, path, Map.of(), Map.of(),
                Objects.requireNonNull(body, "body"));
    }

    /**
     * Appends one query value.
     *
     * @param name  the query name
     * @param value the query value
     * @return a new request with the value appended
     * @throws IllegalArgumentException if the name or value is invalid
     */
    public MydataRequest withQuery(String name, String value) {
        return withQuery(name, List.of(Objects.requireNonNull(value, "value")));
    }

    /**
     * Appends query values in list order.
     *
     * @param name   the query name
     * @param values the values to append
     * @return a new request with the values appended
     * @throws IllegalArgumentException if the name or a value is invalid
     */
    public MydataRequest withQuery(String name, List<String> values) {
        Objects.requireNonNull(values, "values");
        LinkedHashMap<String, List<String>> updated = new LinkedHashMap<>(query);
        List<String> combined = new ArrayList<>(
                updated.getOrDefault(name, List.of()));
        combined.addAll(values);
        updated.put(name, combined);
        return new MydataRequest(method, path, updated, headers, body);
    }

    /**
     * Adds or replaces a custom header, case-insensitively.
     *
     * <p>Reserved request headers are rejected.</p>
     *
     * @param name  the header name
     * @param value the header value
     * @return a new request with the header
     * @throws IllegalArgumentException if the name is reserved or either value
     *                                  is invalid
     */
    public MydataRequest withHeader(String name, String value) {
        String normalisedName = normaliseHeaderName(name);
        String validValue = requireHeaderValue(value);
        LinkedHashMap<String, String> updated = new LinkedHashMap<>(headers);
        updated.put(normalisedName, validValue);
        return new MydataRequest(method, path, query, updated, body);
    }

    /**
     * Returns a defensive copy of the request body.
     *
     * @return the body bytes
     */
    @Override
    public byte[] body() {
        return body.clone();
    }

    /**
     * Compares requests by method, path, query, headers and body content.
     *
     * @param other the object to compare
     * @return {@code true} when all components and the body bytes are equal
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MydataRequest that)) {
            return false;
        }
        return method == that.method
                && path.equals(that.path)
                && query.equals(that.query)
                && headers.equals(that.headers)
                && Arrays.equals(body, that.body);
    }

    /**
     * Returns a hash consistent with {@link #equals(Object)}.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        int result = Objects.hash(method, path, query, headers);
        return 31 * result + Arrays.hashCode(body);
    }

    /**
     * Returns a diagnostic representation without the body bytes.
     *
     * <p>The representation includes the method, path, query and custom header
     * values, and prints only the body length. It never contains the
     * authentication headers, which are reserved.</p>
     *
     * @return the representation
     */
    @Override
    public String toString() {
        return "MydataRequest[method=" + method
                + ", path=" + path
                + ", query=" + query
                + ", headers=" + headers
                + ", bodyLength=" + body.length + "]";
    }

    private static String requirePath(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("path must not be blank");
        }
        if (!PATH_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException("path is not a safe relative path");
        }
        for (String segment : value.split("/")) {
            if (".".equals(segment) || "..".equals(segment)) {
                throw new IllegalArgumentException(
                        "path must not contain '.' or '..' segments");
            }
        }
        return value;
    }

    private static Map<String, List<String>> copyQuery(
            Map<String, List<String>> value) {
        Objects.requireNonNull(value, "query");
        LinkedHashMap<String, List<String>> copy = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : value.entrySet()) {
            String name = entry.getKey();
            List<String> values = entry.getValue();
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("query name must not be blank");
            }
            if (values == null || values.isEmpty()) {
                throw new IllegalArgumentException(
                        "query values must not be empty");
            }
            List<String> copiedValues = new ArrayList<>(values.size());
            for (String item : values) {
                if (item == null) {
                    throw new IllegalArgumentException(
                            "query values must not be null");
                }
                copiedValues.add(item);
            }
            copy.put(name, List.copyOf(copiedValues));
        }
        return Collections.unmodifiableMap(copy);
    }

    private static Map<String, String> copyHeaders(Map<String, String> value) {
        Objects.requireNonNull(value, "headers");
        LinkedHashMap<String, String> copy = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : value.entrySet()) {
            copy.put(normaliseHeaderName(entry.getKey()),
                    requireHeaderValue(entry.getValue()));
        }
        return Collections.unmodifiableMap(copy);
    }

    private static String normaliseHeaderName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("header name must not be blank");
        }
        String normalised = value.toLowerCase(Locale.ROOT);
        if (!HEADER_NAME_PATTERN.matcher(normalised).matches()) {
            throw new IllegalArgumentException("invalid header name: " + value);
        }
        if (RESERVED_HEADERS.contains(normalised)) {
            throw new IllegalArgumentException(
                    "reserved header name: " + normalised);
        }
        return normalised;
    }

    private static String requireHeaderValue(String value) {
        return HeaderValues.requireValid(value, "header value");
    }
}
