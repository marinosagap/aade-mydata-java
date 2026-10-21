package io.github.marinosagap.aade.mydata.http;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * An immutable HTTP response returned by {@link MydataClient}.
 *
 * <p>Every HTTP status is represented, including redirects and server errors.
 * The transport does not interpret the status or parse the body; Phase 6 adds
 * typed API error handling on top of this value.</p>
 *
 * <p>Header names are lowercase and repeated names are merged. The body is
 * copied in the canonical constructor and {@link #body()} returns a defensive
 * copy.</p>
 *
 * @param statusCode the HTTP status code, in the range 100–599
 * @param headers    the response headers
 * @param body       the response body, possibly empty
 */
public record MydataResponse(
        int statusCode,
        Map<String, List<String>> headers,
        byte[] body) {

    /**
     * Validates and copies the response.
     *
     * @throws IllegalArgumentException if the status is outside 100–599 or a
     *                                  header is invalid
     * @throws NullPointerException     if the headers or body are {@code null}
     */
    public MydataResponse {
        if (statusCode < 100 || statusCode > 599) {
            throw new IllegalArgumentException(
                    "statusCode must be between 100 and 599");
        }
        headers = copyHeaders(headers);
        body = Objects.requireNonNull(body, "body").clone();
    }

    /**
     * Returns whether the status is a 2xx success.
     *
     * @return {@code true} for 200–299
     */
    public boolean isSuccessful() {
        return statusCode >= 200 && statusCode <= 299;
    }

    /**
     * Returns the first value of a header, case-insensitively.
     *
     * @param name the header name
     * @return the first value, or empty when the header is absent
     */
    public Optional<String> firstHeader(String name) {
        if (name == null) {
            return Optional.empty();
        }
        List<String> values = headers.get(name.toLowerCase(Locale.ROOT));
        if (values == null || values.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(values.getFirst());
    }

    /**
     * Returns a defensive copy of the response body.
     *
     * @return the body bytes
     */
    @Override
    public byte[] body() {
        return body.clone();
    }

    /**
     * Decodes the body as UTF-8.
     *
     * @return the decoded body
     */
    public String bodyAsUtf8() {
        return new String(body, StandardCharsets.UTF_8);
    }

    /**
     * Compares responses by status, headers and body content.
     *
     * @param other the object to compare
     * @return {@code true} when all components and the body bytes are equal
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof MydataResponse that)) {
            return false;
        }
        return statusCode == that.statusCode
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
        int result = Objects.hash(statusCode, headers);
        return 31 * result + Arrays.hashCode(body);
    }

    /**
     * Returns a diagnostic representation without the body bytes or header
     * values.
     *
     * @return the representation
     */
    @Override
    public String toString() {
        return "MydataResponse[statusCode=" + statusCode
                + ", headerCount=" + headers.size()
                + ", bodyLength=" + body.length + "]";
    }

    private static Map<String, List<String>> copyHeaders(
            Map<String, List<String>> value) {
        Objects.requireNonNull(value, "headers");
        LinkedHashMap<String, List<String>> copy = new LinkedHashMap<>();
        for (Map.Entry<String, List<String>> entry : value.entrySet()) {
            String name = entry.getKey();
            List<String> values = entry.getValue();
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException(
                        "header name must not be blank");
            }
            if (values == null) {
                throw new IllegalArgumentException(
                        "header values must not be null");
            }
            List<String> copiedValues = new ArrayList<>(values.size());
            for (String item : values) {
                if (item == null) {
                    throw new IllegalArgumentException(
                            "header values must not contain null");
                }
                copiedValues.add(item);
            }
            String normalisedName = name.toLowerCase(Locale.ROOT);
            List<String> existing = copy.get(normalisedName);
            if (existing == null) {
                copy.put(normalisedName, List.copyOf(copiedValues));
            } else {
                List<String> merged = new ArrayList<>(existing);
                merged.addAll(copiedValues);
                copy.put(normalisedName, List.copyOf(merged));
            }
        }
        return Collections.unmodifiableMap(copy);
    }
}
