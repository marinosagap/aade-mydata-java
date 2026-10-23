package io.github.marinosagap.aade.mydata.http;

import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import io.github.marinosagap.aade.mydata.model.PaymentMethodsDoc;
import io.github.marinosagap.aade.mydata.model.classification.ExpensesClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.request.RequestedBookInfo;
import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import io.github.marinosagap.aade.mydata.model.request.RequestedE3Info;
import io.github.marinosagap.aade.mydata.model.request.RequestedVatInfo;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.xml.MydataXml;
import java.net.http.HttpClient;
import java.util.Objects;

/**
 * A low-level, thread-safe HTTP client for the AADE myDATA ERP channel.
 *
 * <p>The client offers typed ERP endpoint methods for invoices, income and
 * expense classifications, payment methods, cancellation and requested
 * documents. Each method serializes a model, sends it through the same
 * authenticated transport and returns a {@link MydataResult}; HTTP statuses
 * and AADE business errors are values, not exceptions. The low-level
 * {@link #send(MydataRequest)} method remains the extension point for requests
 * the endpoint layer does not expose.</p>
 *
 * <p>Typed methods throw only when a request cannot be serialized, a transport
 * failure occurs or the caller violates an argument contract. A 2xx
 * {@link ResponseDoc} returned by a submission method is always a success,
 * even when its individual items contain validation errors. Query methods
 * expect a requested-document type; an unexpected 2xx {@link ResponseDoc} with
 * errors is an API failure, and one without errors is a protocol failure.</p>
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
     * Submits one or more invoices to AADE.
     *
     * <p>A 2xx {@link ResponseDoc} is returned as a success, including a
     * document whose individual invoice responses contain validation errors.
     * The caller inspects each {@code AadeResponse} to decide what succeeded.</p>
     *
     * @param document the invoices to send
     * @return the typed result
     * @throws NullPointerException if {@code document} is {@code null}
     * @throws RuntimeException     if serialization fails or the transport
     *                              cannot complete the exchange
     */
    public MydataResult<ResponseDoc> sendInvoices(InvoicesDoc document) {
        Objects.requireNonNull(document, "document");
        return execute(
                MydataRequest.post("SendInvoices", MydataXml.toBytes(document)),
                ResponseDoc.class);
    }

    /**
     * Submits income classifications without per-invoice posting.
     *
     * @param document the classifications to send
     * @return the typed result
     * @throws NullPointerException if {@code document} is {@code null}
     * @throws RuntimeException     if serialization fails or the transport
     *                              cannot complete the exchange
     */
    public MydataResult<ResponseDoc> sendIncomeClassification(
            IncomeClassificationsDoc document) {
        return sendIncomeClassification(document, false);
    }

    /**
     * Submits income classifications to AADE.
     *
     * @param document       the classifications to send
     * @param postPerInvoice whether to add {@code postPerInvoice=true}
     * @return the typed result
     * @throws NullPointerException if {@code document} is {@code null}
     * @throws RuntimeException     if serialization fails or the transport
     *                              cannot complete the exchange
     */
    public MydataResult<ResponseDoc> sendIncomeClassification(
            IncomeClassificationsDoc document, boolean postPerInvoice) {
        Objects.requireNonNull(document, "document");
        MydataRequest request = MydataRequest.post(
                "SendIncomeClassification", MydataXml.toBytes(document));
        if (postPerInvoice) {
            request = request.withQuery("postPerInvoice", "true");
        }
        return execute(request, ResponseDoc.class);
    }

    /**
     * Submits expense classifications without per-invoice posting.
     *
     * @param document the classifications to send
     * @return the typed result
     * @throws NullPointerException if {@code document} is {@code null}
     * @throws RuntimeException     if serialization fails or the transport
     *                              cannot complete the exchange
     */
    public MydataResult<ResponseDoc> sendExpensesClassification(
            ExpensesClassificationsDoc document) {
        return sendExpensesClassification(document, false);
    }

    /**
     * Submits expense classifications to AADE.
     *
     * @param document       the classifications to send
     * @param postPerInvoice whether to add {@code postPerInvoice=true}
     * @return the typed result
     * @throws NullPointerException if {@code document} is {@code null}
     * @throws RuntimeException     if serialization fails or the transport
     *                              cannot complete the exchange
     */
    public MydataResult<ResponseDoc> sendExpensesClassification(
            ExpensesClassificationsDoc document, boolean postPerInvoice) {
        Objects.requireNonNull(document, "document");
        MydataRequest request = MydataRequest.post(
                "SendExpensesClassification", MydataXml.toBytes(document));
        if (postPerInvoice) {
            request = request.withQuery("postPerInvoice", "true");
        }
        return execute(request, ResponseDoc.class);
    }

    /**
     * Submits payment methods to AADE.
     *
     * @param document the payment methods to send
     * @return the typed result
     * @throws NullPointerException if {@code document} is {@code null}
     * @throws RuntimeException     if serialization fails or the transport
     *                              cannot complete the exchange
     */
    public MydataResult<ResponseDoc> sendPaymentsMethod(
            PaymentMethodsDoc document) {
        Objects.requireNonNull(document, "document");
        return execute(
                MydataRequest.post(
                        "SendPaymentsMethod", MydataXml.toBytes(document)),
                ResponseDoc.class);
    }

    /**
     * Cancels one invoice without an entity VAT number.
     *
     * @param mark the invoice mark
     * @return the typed result
     * @throws IllegalArgumentException if {@code mark} is negative
     * @throws RuntimeException         if the transport cannot complete the
     *                                  exchange
     */
    public MydataResult<ResponseDoc> cancelInvoice(long mark) {
        return cancelInvoice(mark, null);
    }

    /**
     * Cancels one invoice.
     *
     * @param mark            the invoice mark, sent as a query parameter
     * @param entityVatNumber the entity VAT number, or {@code null} to omit it
     * @return the typed result
     * @throws IllegalArgumentException if {@code mark} is negative or
     *                                  {@code entityVatNumber} is blank
     * @throws RuntimeException         if the transport cannot complete the
     *                                  exchange
     */
    public MydataResult<ResponseDoc> cancelInvoice(
            long mark, String entityVatNumber) {
        if (mark < 0) {
            throw new IllegalArgumentException("mark must not be negative");
        }
        if (entityVatNumber != null && entityVatNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "entityVatNumber must not be blank");
        }
        MydataRequest request = MydataRequest.post(
                        "CancelInvoice", new byte[0])
                .withQuery("mark", Long.toString(mark));
        if (entityVatNumber != null) {
            request = request.withQuery("entityVatNumber", entityVatNumber);
        }
        return execute(request, ResponseDoc.class);
    }

    /**
     * Requests received invoices issued by the entity.
     *
     * @param criteria the query criteria
     * @return the requested documents wrapped in a typed result
     * @throws NullPointerException if {@code criteria} is {@code null}
     * @throws RuntimeException     if the transport cannot complete the
     *                              exchange
     */
    public MydataResult<RequestedDoc> requestDocs(
            RequestDocsCriteria criteria) {
        Objects.requireNonNull(criteria, "criteria");
        return execute(
                criteria.applyTo(MydataRequest.get("RequestDocs")),
                RequestedDoc.class);
    }

    /**
     * Requests transmitted invoices, including those issued by related
     * entities.
     *
     * @param criteria the query criteria
     * @return the requested documents wrapped in a typed result
     * @throws NullPointerException if {@code criteria} is {@code null}
     * @throws RuntimeException     if the transport cannot complete the
     *                              exchange
     */
    public MydataResult<RequestedDoc> requestTransmittedDocs(
            RequestDocsCriteria criteria) {
        Objects.requireNonNull(criteria, "criteria");
        return execute(
                criteria.applyTo(MydataRequest.get("RequestTransmittedDocs")),
                RequestedDoc.class);
    }

    /**
     * Requests VAT information for a date range.
     *
     * @param criteria the query criteria
     * @return the requested VAT information wrapped in a typed result
     * @throws NullPointerException if {@code criteria} is {@code null}
     * @throws RuntimeException     if the transport cannot complete the
     *                              exchange
     */
    public MydataResult<RequestedVatInfo> requestVatInfo(
            PeriodInfoCriteria criteria) {
        Objects.requireNonNull(criteria, "criteria");
        return execute(
                criteria.applyTo(MydataRequest.get("RequestVatInfo")),
                RequestedVatInfo.class);
    }

    /**
     * Requests E3 information for a date range.
     *
     * @param criteria the query criteria
     * @return the requested E3 information wrapped in a typed result
     * @throws NullPointerException if {@code criteria} is {@code null}
     * @throws RuntimeException     if the transport cannot complete the
     *                              exchange
     */
    public MydataResult<RequestedE3Info> requestE3Info(
            PeriodInfoCriteria criteria) {
        Objects.requireNonNull(criteria, "criteria");
        return execute(
                criteria.applyTo(MydataRequest.get("RequestE3Info")),
                RequestedE3Info.class);
    }

    /**
     * Requests the income summary book for a date range.
     *
     * @param criteria the query criteria
     * @return the summary rows wrapped in a typed result
     * @throws NullPointerException if {@code criteria} is {@code null}
     * @throws RuntimeException     if the transport cannot complete the
     *                              exchange
     */
    public MydataResult<RequestedBookInfo> requestMyIncome(
            BookInfoCriteria criteria) {
        Objects.requireNonNull(criteria, "criteria");
        return execute(
                criteria.applyTo(MydataRequest.get("RequestMyIncome")),
                RequestedBookInfo.class);
    }

    /**
     * Requests the expense summary book for a date range.
     *
     * @param criteria the query criteria
     * @return the summary rows wrapped in a typed result
     * @throws NullPointerException if {@code criteria} is {@code null}
     * @throws RuntimeException     if the transport cannot complete the
     *                              exchange
     */
    public MydataResult<RequestedBookInfo> requestMyExpenses(
            BookInfoCriteria criteria) {
        Objects.requireNonNull(criteria, "criteria");
        return execute(
                criteria.applyTo(MydataRequest.get("RequestMyExpenses")),
                RequestedBookInfo.class);
    }

    private <T> MydataResult<T> execute(
            MydataRequest request, Class<T> expectedType) {
        return EndpointSupport.read(send(request), expectedType);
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
