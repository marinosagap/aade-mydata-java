package io.github.marinosagap.aade.mydata.http;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Builds the final request URI from the configured base URI, path and query.
 *
 * <p>This class is package-private implementation detail. Request paths are
 * validated by {@link MydataRequest}, and the base URI is validated by
 * {@link MydataConfig}.</p>
 */
final class RequestUri {

    private RequestUri() {
    }

    /**
     * Resolves the base URI and appends the path and encoded query.
     *
     * @param baseUri the configured base URI, ending with {@code /}
     * @param path    the validated relative path
     * @param query   the query parameters in insertion order
     * @return the request URI
     */
    static URI resolve(URI baseUri, String path, Map<String, List<String>> query) {
        Objects.requireNonNull(baseUri, "baseUri");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(query, "query");

        StringBuilder text = new StringBuilder(baseUri.toString()).append(path);
        if (!query.isEmpty()) {
            text.append('?');
            boolean first = true;
            for (Map.Entry<String, List<String>> entry : query.entrySet()) {
                String name = URLEncoder.encode(
                        entry.getKey(), StandardCharsets.UTF_8);
                for (String value : entry.getValue()) {
                    if (!first) {
                        text.append('&');
                    }
                    text.append(name)
                            .append('=')
                            .append(URLEncoder.encode(
                                    value, StandardCharsets.UTF_8));
                    first = false;
                }
            }
        }
        return URI.create(text.toString());
    }
}
