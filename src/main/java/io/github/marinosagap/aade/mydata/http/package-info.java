/**
 * HTTP transport and typed ERP endpoints for the AADE myDATA channel.
 *
 * <p>This package is a reusable library layer. It does not read application
 * configuration, log, write to the console or keep global state. The host
 * application creates one {@link io.github.marinosagap.aade.mydata.http.MydataClient}
 * per credential and base-URI pair and owns its lifecycle.</p>
 *
 * <p>The typed endpoint methods serialize a model, send it through the
 * authenticated transport and return a
 * {@link io.github.marinosagap.aade.mydata.http.MydataResult}. A 2xx
 * {@code ResponseDoc} returned by a submission method is a business document
 * and stays a success even when individual items contain errors. Query methods
 * expect a requested-document type: an unexpected 2xx {@code ResponseDoc} with
 * errors is an API failure, and one without errors is a protocol failure.
 * Non-2xx AADE responses, HTTP failures and malformed bodies become typed
 * {@link io.github.marinosagap.aade.mydata.http.MydataFailure} values.</p>
 *
 * <p>Transport, request and serialization failures are thrown; they are never
 * hidden in a result. The low-level {@code send} method returns every HTTP
 * status as a {@link io.github.marinosagap.aade.mydata.http.MydataResponse},
 * follows no redirects and retries nothing. Request and response bodies are
 * raw UTF-8 XML bytes; the {@code xml} package produces and consumes them.</p>
 *
 * <pre>{@code
 * MydataConfig config = MydataConfig.builder()
 *         .environment(MydataEnvironment.TEST)
 *         .credentials("aade-user-id", "subscription-key")
 *         .build();
 *
 * try (MydataClient client = MydataClient.create(config)) {
 *     MydataResult<ResponseDoc> result = client.sendInvoices(document);
 *     if (result instanceof MydataResult.Success<ResponseDoc> success) {
 *         ResponseDoc response = success.value();
 *     } else if (result instanceof MydataResult.Failure<ResponseDoc> failure) {
 *         MydataFailure cause = failure.failure();
 *     }
 * }
 * }</pre>
 */
package io.github.marinosagap.aade.mydata.http;
