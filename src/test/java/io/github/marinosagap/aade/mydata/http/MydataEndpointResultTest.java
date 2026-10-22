package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import io.github.marinosagap.aade.mydata.model.response.AadeResponse;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseStatusCode;
import io.github.marinosagap.aade.mydata.xml.MydataXmlException;
import java.net.URI;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;

class MydataEndpointResultTest {

    private static MydataConfig config(URI baseUri) {
        return MydataConfig.builder()
                .environment(MydataEnvironment.TEST)
                .credentials("user", "secret")
                .baseUri(baseUri)
                .requestTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Test
    void successfulResponseDocWithItemErrorsRemainsSuccess() throws Exception {
        try (HttpTestServer server = HttpTestServer.start(exchange ->
                EndpointTestDocuments.respond(
                        exchange, 200, EndpointTestDocuments.ERROR_XML))) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<ResponseDoc> result =
                        client.sendInvoices(EndpointTestDocuments.INVOICES);

                assertTrue(result.isSuccess());
                ResponseDoc document = assertInstanceOf(
                        ResponseDoc.class,
                        assertInstanceOf(MydataResult.Success.class, result)
                                .value());
                AadeResponse item = document.response().getFirst();
                assertEquals(ResponseStatusCode.VALIDATION_ERROR,
                        item.statusCode());
                assertEquals("Invalid invoice",
                        item.errors().error().getFirst().message());
            }
        }
    }

    @Test
    void non2xxResponseDocBecomesApiFailure() throws Exception {
        try (HttpTestServer server = HttpTestServer.start(exchange ->
                EndpointTestDocuments.respond(
                        exchange, 400, EndpointTestDocuments.ERROR_XML))) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataApiFailure failure = assertInstanceOf(
                        MydataApiFailure.class,
                        failure(client.sendInvoices(
                                EndpointTestDocuments.INVOICES)));

                assertEquals(400, failure.response().statusCode());
                assertEquals(1, failure.errors().size());
                assertTrue(failure.message().contains("201"));
                assertTrue(failure.message().contains("Invalid invoice"));
            }
        }
    }

    @Test
    void non2xxPlainTextBecomesHttpFailure() throws Exception {
        try (HttpTestServer server = HttpTestServer.start(exchange ->
                EndpointTestDocuments.respond(exchange, 500, "boom"))) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataHttpFailure failure = assertInstanceOf(
                        MydataHttpFailure.class,
                        failure(client.sendInvoices(
                                EndpointTestDocuments.INVOICES)));

                assertEquals("boom", failure.reason());
                assertEquals("HTTP 500: boom", failure.message());
            }
        }
    }

    @Test
    void non2xxEmptyBodyBecomesHttpFailure() throws Exception {
        try (HttpTestServer server = HttpTestServer.start(exchange ->
                EndpointTestDocuments.respond(exchange, 503, ""))) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataHttpFailure failure = assertInstanceOf(
                        MydataHttpFailure.class,
                        failure(client.sendInvoices(
                                EndpointTestDocuments.INVOICES)));

                assertNull(failure.reason());
                assertEquals("HTTP 503", failure.message());
            }
        }
    }

    @Test
    void successfulMalformedBodyBecomesProtocolFailure() throws Exception {
        try (HttpTestServer server = HttpTestServer.start(exchange ->
                EndpointTestDocuments.respond(exchange, 200, "<not-xml"))) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataProtocolFailure failure = assertInstanceOf(
                        MydataProtocolFailure.class,
                        failure(client.sendInvoices(
                                EndpointTestDocuments.INVOICES)));

                assertInstanceOf(MydataXmlException.class, failure.cause());
            }
        }
    }

    @Test
    void requestEndpointUnexpectedResponseDocWithoutErrorsBecomesProtocolFailure()
            throws Exception {
        RequestDocsCriteria criteria = RequestDocsCriteria.builder()
                .mark(1)
                .build();

        try (HttpTestServer server = HttpTestServer.start(exchange ->
                EndpointTestDocuments.respond(
                        exchange, 200, EndpointTestDocuments.SUCCESS_XML))) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<RequestedDoc> result =
                        client.requestDocs(criteria);

                assertInstanceOf(MydataProtocolFailure.class, failure(result));
            }
        }
    }

    @Test
    void requestEndpointResponseDocWithErrorsBecomesApiFailure() throws Exception {
        RequestDocsCriteria criteria = RequestDocsCriteria.builder()
                .mark(1)
                .build();

        try (HttpTestServer server = HttpTestServer.start(exchange ->
                EndpointTestDocuments.respond(
                        exchange, 200, EndpointTestDocuments.ERROR_XML))) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<RequestedDoc> result =
                        client.requestDocs(criteria);

                MydataApiFailure failure = assertInstanceOf(
                        MydataApiFailure.class, failure(result));
                assertEquals(1, failure.errors().size());
            }
        }
    }

    @Test
    void endpointDoesNotCatchClosedClientFailure() throws Exception {
        AtomicBoolean hit = new AtomicBoolean();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            hit.set(true);
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.SUCCESS_XML);
        })) {
            MydataClient client = MydataClient.create(config(server.baseUri()));
            client.close();

            assertThrows(IllegalStateException.class,
                    () -> client.sendInvoices(EndpointTestDocuments.INVOICES));
        }

        assertFalse(hit.get());
    }

    @Test
    void transportFailurePropagates() throws Exception {
        try (HttpTestServer server = HttpTestServer.start(exchange ->
                exchange.close())) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                assertThrows(MydataConnectionException.class,
                        () -> client.sendInvoices(
                                EndpointTestDocuments.INVOICES));
            }
        }
    }

    @Test
    void nullDocumentIsRejectedBeforeAnyRequest() throws Exception {
        AtomicBoolean hit = new AtomicBoolean();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            hit.set(true);
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.SUCCESS_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                assertThrows(NullPointerException.class,
                        () -> client.sendInvoices(null));
            }
        }

        assertFalse(hit.get());
    }

    private static MydataFailure failure(MydataResult<?> result) {
        return assertInstanceOf(MydataResult.Failure.class, result).failure();
    }
}
