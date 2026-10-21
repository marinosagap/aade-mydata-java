package io.github.marinosagap.aade.mydata.http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A loopback HTTP server for transport tests.
 *
 * <p>The helper binds to {@code 127.0.0.1} on an ephemeral port and stops
 * immediately when closed. Tests never contact AADE or any non-loopback
 * host.</p>
 */
final class HttpTestServer implements AutoCloseable {

    private final HttpServer server;

    private HttpTestServer(HttpServer server) {
        this.server = server;
    }

    /**
     * Starts a server with one handler at {@code /}.
     *
     * @param handler the request handler
     * @return the started server
     * @throws IOException if the server cannot bind
     */
    static HttpTestServer start(HttpHandler handler) throws IOException {
        HttpServer server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", handler);
        server.start();
        return new HttpTestServer(server);
    }

    /**
     * Returns the base URI of this server, ending with {@code /}.
     *
     * @return the loopback base URI
     */
    URI baseUri() {
        return URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/");
    }

    /**
     * Reads and closes the request body.
     *
     * @param exchange the exchange
     * @return the body bytes
     * @throws IOException if the body cannot be read
     */
    static byte[] readBody(HttpExchange exchange) throws IOException {
        try (InputStream input = exchange.getRequestBody()) {
            return input.readAllBytes();
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }

    /**
     * A request captured by the test server.
     *
     * @param method  the HTTP method
     * @param uri     the request URI
     * @param headers the request headers, with lowercase names
     * @param body    the request body
     */
    record CapturedRequest(
            String method,
            URI uri,
            Map<String, List<String>> headers,
            byte[] body) {

        /**
         * Copies the request state before the exchange is closed.
         *
         * @param exchange the exchange
         * @return the captured request
         * @throws IOException if the body cannot be read
         */
        static CapturedRequest read(HttpExchange exchange) throws IOException {
            Map<String, List<String>> headers = new LinkedHashMap<>();
            exchange.getRequestHeaders().forEach((name, values) ->
                    headers.put(name.toLowerCase(Locale.ROOT),
                            List.copyOf(values)));
            return new CapturedRequest(
                    exchange.getRequestMethod(),
                    exchange.getRequestURI(),
                    Map.copyOf(headers),
                    readBody(exchange));
        }

        /**
         * Returns the first value of a header, case-insensitively.
         *
         * @param name the header name
         * @return the first value, or {@code null}
         */
        String header(String name) {
            List<String> values = headers.get(name.toLowerCase(Locale.ROOT));
            return values == null || values.isEmpty() ? null : values.getFirst();
        }

        /**
         * Returns a defensive copy of the body.
         *
         * @return the body bytes
         */
        @Override
        public byte[] body() {
            return body.clone();
        }
    }
}
