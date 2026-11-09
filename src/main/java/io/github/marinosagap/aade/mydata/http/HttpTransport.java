package io.github.marinosagap.aade.mydata.http;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Package-private transport around {@link HttpClient}.
 *
 * <p>The transport owns no public API. It builds the target URI and headers,
 * delegates the exchange to the JDK client and maps transport failures to the
 * typed exceptions. HTTP statuses are never interpreted.</p>
 */
final class HttpTransport implements AutoCloseable {

    private final MydataConfig config;
    private final HttpClient httpClient;
    private final boolean ownsClient;
    private final AtomicBoolean closed = new AtomicBoolean();

    HttpTransport(MydataConfig config, HttpClient httpClient, boolean ownsClient) {
        this.config = Objects.requireNonNull(config, "config");
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient");
        this.ownsClient = ownsClient;
    }

    MydataResponse send(MydataRequest request) {
        Objects.requireNonNull(request, "request");
        if (closed.get()) {
            throw new IllegalStateException("client is closed");
        }

        URI uri = RequestUri.resolve(
                config.baseUri(), request.path(), request.query());
        byte[] body = request.body();
        Map<String, String> headers = RequestHeaders.build(
                config.credentials(), body, request.headers());

        HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                .timeout(config.requestTimeout());
        HttpRequest.BodyPublisher publisher = request.method() == HttpMethod.GET
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofByteArray(body);
        builder.method(request.method().name(), publisher);
        headers.forEach(builder::header);
        HttpRequest httpRequest = builder.build();

        try {
            HttpResponse<byte[]> response = httpClient.send(
                    httpRequest, HttpResponse.BodyHandlers.ofByteArray());
            return new MydataResponse(
                    response.statusCode(), response.headers().map(), response.body());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new MydataInterruptedException(
                    message(request, uri, "was interrupted"), exception);
        } catch (HttpTimeoutException exception) {
            throw new MydataTimeoutException(
                    message(request, uri, "timed out"), exception);
        } catch (IOException exception) {
            throw new MydataConnectionException(
                    message(request, uri, "failed"), exception);
        }
    }

    /**
     * Marks the transport closed and, when it owns the client, releases it.
     *
     * <p>{@code HttpClient} only became {@link AutoCloseable} in Java 21. On
     * Java 17 there is nothing to release explicitly: the owned client shuts
     * down once it is no longer referenced.</p>
     */
    @Override
    public void close() {
        if (closed.compareAndSet(false, true) && ownsClient
                && httpClient instanceof AutoCloseable closeable) {
            try {
                closeable.close();
            } catch (Exception exception) {
                // HttpClient.close() declares no checked exceptions; nothing
                // actionable remains if releasing the client fails.
            }
        }
    }

    private static String message(
            MydataRequest request, URI uri, String detail) {
        return "HTTP " + request.method() + " " + uri + " " + detail;
    }
}
