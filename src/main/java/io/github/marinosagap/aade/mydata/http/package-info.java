/**
 * HTTP transport for the AADE myDATA ERP channel.
 *
 * <p>This package is a reusable library layer. It does not read application
 * configuration, log, write to the console or keep global state. The host
 * application creates one {@link io.github.marinosagap.aade.mydata.http.MydataClient}
 * per credential and base-URI pair and owns its lifecycle.</p>
 *
 * <p>The client adds the AADE authentication headers, returns every HTTP
 * status as a {@link io.github.marinosagap.aade.mydata.http.MydataResponse},
 * follows no redirects and retries nothing. It throws only when the exchange
 * cannot complete. Request and response bodies are raw UTF-8 XML bytes; the
 * {@code xml} package produces and consumes them.</p>
 *
 * <pre>{@code
 * MydataConfig config = MydataConfig.builder()
 *         .environment(MydataEnvironment.TEST)
 *         .credentials("aade-user-id", "subscription-key")
 *         .build();
 *
 * try (MydataClient client = MydataClient.create(config)) {
 *     byte[] xml = MydataXml.toBytes(document);
 *     MydataResponse response = client.send(
 *             MydataRequest.post("SendInvoices", xml));
 * }
 * }</pre>
 *
 * <p>Endpoint methods and typed API error mapping arrive in Phase 6. The
 * low-level {@code send} method remains the extension point for callers that
 * need a request the endpoint layer does not expose.</p>
 */
package io.github.marinosagap.aade.mydata.http;
