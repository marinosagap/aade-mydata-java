package io.github.marinosagap.aade.mydata.http;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.xml.MydataXml;
import java.net.URI;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class MydataSubmissionEndpointTest {

    private static MydataConfig config(URI baseUri) {
        return MydataConfig.builder()
                .environment(MydataEnvironment.TEST)
                .credentials("user", "secret")
                .baseUri(baseUri)
                .requestTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Test
    void sendInvoicesPostsXmlAndParsesResponseDoc() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.SUCCESS_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<ResponseDoc> result =
                        client.sendInvoices(EndpointTestDocuments.INVOICES);

                assertTrue(result.isSuccess());
                assertEquals(EndpointTestDocuments.SUCCESS_RESPONSE,
                        assertInstanceOf(MydataResult.Success.class, result).value());
            }
        }

        HttpTestServer.CapturedRequest request = captured.get();
        assertEquals("POST", request.method());
        assertEquals("/SendInvoices", request.uri().getPath());
        assertTrue(request.header("content-type").startsWith("text/xml"));
        assertArrayEquals(MydataXml.toBytes(EndpointTestDocuments.INVOICES),
                request.body());
    }

    @Test
    void sendIncomeClassificationAddsPostPerInvoiceOnlyWhenRequested()
            throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> first =
                new AtomicReference<>();
        AtomicReference<HttpTestServer.CapturedRequest> second =
                new AtomicReference<>();
        AtomicInteger calls = new AtomicInteger();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            HttpTestServer.CapturedRequest request =
                    HttpTestServer.CapturedRequest.read(exchange);
            if (calls.getAndIncrement() == 0) {
                first.set(request);
            } else {
                second.set(request);
            }
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.SUCCESS_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                client.sendIncomeClassification(EndpointTestDocuments.INCOME);
                client.sendIncomeClassification(
                        EndpointTestDocuments.INCOME, true);
            }
        }

        assertEquals("/SendIncomeClassification", first.get().uri().getPath());
        assertNull(first.get().uri().getQuery());
        assertArrayEquals(MydataXml.toBytes(EndpointTestDocuments.INCOME),
                first.get().body());
        assertEquals("/SendIncomeClassification", second.get().uri().getPath());
        assertEquals("postPerInvoice=true", second.get().uri().getQuery());
        assertArrayEquals(MydataXml.toBytes(EndpointTestDocuments.INCOME),
                second.get().body());
    }

    @Test
    void sendExpensesClassificationAddsPostPerInvoiceOnlyWhenRequested()
            throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> first =
                new AtomicReference<>();
        AtomicReference<HttpTestServer.CapturedRequest> second =
                new AtomicReference<>();
        AtomicInteger calls = new AtomicInteger();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            HttpTestServer.CapturedRequest request =
                    HttpTestServer.CapturedRequest.read(exchange);
            if (calls.getAndIncrement() == 0) {
                first.set(request);
            } else {
                second.set(request);
            }
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.SUCCESS_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                client.sendExpensesClassification(EndpointTestDocuments.EXPENSES);
                client.sendExpensesClassification(
                        EndpointTestDocuments.EXPENSES, true);
            }
        }

        assertEquals("/SendExpensesClassification", first.get().uri().getPath());
        assertNull(first.get().uri().getQuery());
        assertEquals("/SendExpensesClassification", second.get().uri().getPath());
        assertEquals("postPerInvoice=true", second.get().uri().getQuery());
    }

    @Test
    void sendPaymentsMethodPostsXml() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.SUCCESS_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                client.sendPaymentsMethod(EndpointTestDocuments.PAYMENTS);
            }
        }

        assertEquals("POST", captured.get().method());
        assertEquals("/SendPaymentsMethod", captured.get().uri().getPath());
        assertArrayEquals(MydataXml.toBytes(EndpointTestDocuments.PAYMENTS),
                captured.get().body());
    }

    @Test
    void cancelInvoicePostsMarkAndEntityAsQuery() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.SUCCESS_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<ResponseDoc> result =
                        client.cancelInvoice(123L, "123456789");

                assertTrue(result.isSuccess());
            }
        }

        assertEquals("POST", captured.get().method());
        assertEquals("/CancelInvoice", captured.get().uri().getPath());
        assertEquals("mark=123&entityVatNumber=123456789",
                captured.get().uri().getQuery());
        assertEquals(0, captured.get().body().length);
    }

    @Test
    void cancelInvoiceWithoutEntityOmitsIt() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.SUCCESS_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                client.cancelInvoice(123L);
            }
        }

        assertEquals("mark=123", captured.get().uri().getQuery());
        assertEquals(0, captured.get().body().length);
    }
}
