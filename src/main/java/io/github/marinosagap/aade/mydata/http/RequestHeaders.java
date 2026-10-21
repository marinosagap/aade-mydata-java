package io.github.marinosagap.aade.mydata.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Assembles the HTTP headers of a myDATA request.
 *
 * <p>Authentication and protocol headers are supplied by the transport and
 * cannot be overridden. Custom request headers are lowercase and may not use a
 * reserved name.</p>
 */
final class RequestHeaders {

    private static final String USER_ID = "aade-user-id";
    private static final String SUBSCRIPTION_KEY = "ocp-apim-subscription-key";
    private static final String ACCEPT = "accept";
    private static final String CONTENT_TYPE = "content-type";
    private static final String USER_AGENT = "user-agent";
    private static final String XML = "text/xml";
    private static final String XML_WITH_CHARSET = "text/xml; charset=UTF-8";
    private static final String AGENT = "aade-mydata-java";

    private RequestHeaders() {
    }

    /**
     * Builds the complete header map for a request.
     *
     * @param credentials the validated credentials
     * @param body        the request body; content type is added only when it
     *                    is non-empty
     * @param custom      additional request headers
     * @return an unmodifiable header map with lowercase names
     * @throws IllegalArgumentException if a custom header is reserved or invalid
     */
    static Map<String, String> build(
            MydataCredentials credentials,
            byte[] body,
            Map<String, String> custom) {
        Objects.requireNonNull(credentials, "credentials");
        Objects.requireNonNull(body, "body");
        Objects.requireNonNull(custom, "custom");

        LinkedHashMap<String, String> headers = new LinkedHashMap<>();
        headers.put(USER_ID, credentials.userId());
        headers.put(SUBSCRIPTION_KEY, credentials.subscriptionKey());
        headers.put(ACCEPT, XML);
        headers.put(USER_AGENT, AGENT);
        if (body.length > 0) {
            headers.put(CONTENT_TYPE, XML_WITH_CHARSET);
        }

        for (Map.Entry<String, String> entry : custom.entrySet()) {
            String name = normaliseName(entry.getKey());
            if (MydataRequest.RESERVED_HEADERS.contains(name)) {
                throw new IllegalArgumentException(
                        "reserved header name: " + name);
            }
            headers.put(name, requireValue(entry.getValue()));
        }
        return Collections.unmodifiableMap(headers);
    }

    private static String normaliseName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("header name must not be blank");
        }
        return value.toLowerCase(Locale.ROOT);
    }

    private static String requireValue(String value) {
        return HeaderValues.requireValid(value, "header value");
    }
}
