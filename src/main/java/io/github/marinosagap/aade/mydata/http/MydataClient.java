package io.github.marinosagap.aade.mydata.http;

import java.net.http.HttpClient;
import java.util.Objects;

/**
 * A low-level, thread-safe HTTP client for the AADE myDATA ERP channel.
 *
 * <p>The client sends an immutable {@link MydataRequest} with the configured
 * credentials and returns every HTTP status as a {@link MydataResponse},
 * including 3xx, 4xx and 5xx. It does not retry requests, follow redirects or
 * interpret the response body. Endpoint methods and typed API errors are added
 * in Phase 6.</p>
 *
 * <p>A client can be shared by threads. {@link #close()} is idempotent and is
 * the only lifecycle operation. The client created by
 * {@link #create(MydataConfig)} owns its {@link HttpClient} and closes it;
 * a client created with an injected {@link HttpClient} never closes it.</p>
 *
 * <p>There is no static state: an application can create one client per tenant
 * or credential set in the same JVM.</p>
 */
public final class MydataClient implements AutoCloseable {

    private final MydataConfig config;
    private final HttpTransport transport;

    private MydataClient(MydataConfig config, HttpTransport transport) {
        this.config = config;
        this.transport = transport;
    }

    /**
     * Creates a client that owns and closes its {@link HttpClient}.
     *
     * <p>The default client uses the configured connect timeout and never
     * follows redirects, so authentication headers cannot be forwarded to
     * another origin.</p>
     *
     * @param config the immutable configuration
     * @return a new client
     * @throws NullPointerException if {@code config} is {@code null}
     */
    public static MydataClient create(MydataConfig config) {
        Objects.requireNonNull(config, "config");
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(config.connectTimeout())
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
        return new MydataClient(
                config, new HttpTransport(config, httpClient, true));
    }

    /**
     * Creates a client that borrows an existing {@link HttpClient}.
     *
     * <p>The supplied client is never closed by this library. The config's
     * connect timeout is not applied; the caller is responsible for its
     * connect timeout, redirect policy, proxy and TLS configuration.</p>
     *
     * @param config     the immutable configuration
     * @param httpClient the client to borrow
     * @return a new client
     * @throws NullPointerException if either argument is {@code null}
     */
    public static MydataClient create(
            MydataConfig config, HttpClient httpClient) {
        Objects.requireNonNull(config, "config");
        Objects.requireNonNull(httpClient, "httpClient");
        return new MydataClient(
                config, new HttpTransport(config, httpClient, false));
    }

    /**
     * Returns the immutable configuration of this client.
     *
     * @return the configuration
     */
    public MydataConfig config() {
        return config;
    }

    /**
     * Sends one request and returns the response.
     *
     * <p>The call blocks until the response headers and body have been read or
     * a transport failure occurs. Any HTTP status is returned normally.</p>
     *
     * @param request the request to send
     * @return the response, including non-2xx statuses
     * @throws NullPointerException       if {@code request} is {@code null}
     * @throws IllegalStateException      if the client has been closed
     * @throws MydataConnectionException  if DNS, TCP, TLS or other I/O fails
     * @throws MydataTimeoutException     if the request times out
     * @throws MydataInterruptedException if the sending thread is interrupted;
     *                                    the interrupt flag is restored
     */
    public MydataResponse send(MydataRequest request) {
        return transport.send(request);
    }

    /**
     * Closes this client.
     *
     * <p>Closing is idempotent. A library-owned {@link HttpClient} is closed; an
     * injected client is left usable. A send after close throws
     * {@link IllegalStateException}.</p>
     */
    @Override
    public void close() {
        transport.close();
    }
}
