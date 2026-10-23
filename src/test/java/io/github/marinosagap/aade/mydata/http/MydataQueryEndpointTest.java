package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import io.github.marinosagap.aade.mydata.model.request.RequestedBookInfo;
import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import java.net.URI;
import java.time.Duration;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class MydataQueryEndpointTest {

    private static MydataConfig config(URI baseUri) {
        return MydataConfig.builder()
                .environment(MydataEnvironment.TEST)
                .credentials("user", "secret")
                .baseUri(baseUri)
                .requestTimeout(Duration.ofSeconds(5))
                .build();
    }

    @Test
    void requestDocsSendsEveryCriteriaParameter() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();
        RequestDocsCriteria criteria = RequestDocsCriteria.builder()
                .mark(42)
                .entityVatNumber("123456789")
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 2))
                .receiverVatNumber("987654321")
                .invoiceType(InvoiceType.SALE_INVOICE)
                .maxMark(100L)
                .continuationToken(new ContinuationToken("partition-1", "row-1"))
                .build();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.REQUESTED_DOC_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<RequestedDoc> result = client.requestDocs(criteria);

                assertTrue(result.isSuccess());
                assertEquals(EndpointTestDocuments.REQUESTED_DOC,
                        assertInstanceOf(MydataResult.Success.class, result).value());
            }
        }

        assertEquals("GET", captured.get().method());
        assertEquals("/RequestDocs", captured.get().uri().getPath());
        assertEquals(
                "mark=42&entityVatNumber=123456789&dateFrom=01%2F10%2F2026"
                        + "&dateTo=02%2F10%2F2026&receiverVatNumber=987654321"
                        + "&invType=1.1&maxMark=100"
                        + "&nextPartitionKey=partition-1&nextRowKey=row-1",
                captured.get().uri().getRawQuery());
    }

    @Test
    void requestTransmittedDocsUsesItsOwnPath() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();
        RequestDocsCriteria criteria = RequestDocsCriteria.builder()
                .mark(7)
                .build();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.REQUESTED_DOC_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<RequestedDoc> result =
                        client.requestTransmittedDocs(criteria);

                assertTrue(result.isSuccess());
                assertEquals(EndpointTestDocuments.REQUESTED_DOC,
                        assertInstanceOf(MydataResult.Success.class, result).value());
            }
        }

        assertEquals("GET", captured.get().method());
        assertEquals("/RequestTransmittedDocs", captured.get().uri().getPath());
        assertEquals("mark=7", captured.get().uri().getRawQuery());
    }

    @Test
    void requestTransmittedDocsReadsAWcfWrappedResponse() throws Exception {
        RequestDocsCriteria criteria = RequestDocsCriteria.builder()
                .mark(7)
                .build();

        try (HttpTestServer server = HttpTestServer.start(exchange ->
                EndpointTestDocuments.respond(exchange, 200,
                        EndpointTestDocuments.wcfString(
                                EndpointTestDocuments.REQUESTED_DOC_XML)))) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<RequestedDoc> result =
                        client.requestTransmittedDocs(criteria);

                assertTrue(result.isSuccess());
                assertEquals(EndpointTestDocuments.REQUESTED_DOC,
                        assertInstanceOf(MydataResult.Success.class, result).value());
            }
        }
    }

    @Test
    void requestMyIncomeSendsEveryCriterion() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();
        BookInfoCriteria criteria = BookInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 31))
                .counterVatNumber("111111111")
                .entityVatNumber("222222222")
                .invoiceType(InvoiceType.SALE_INVOICE)
                .continuationToken(new ContinuationToken("partition-1", "row-1"))
                .build();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.BOOK_INFO_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<RequestedBookInfo> result =
                        client.requestMyIncome(criteria);

                assertTrue(result.isSuccess());
                assertEquals(EndpointTestDocuments.BOOK_INFO_DOCUMENT,
                        assertInstanceOf(MydataResult.Success.class, result).value());
            }
        }

        assertEquals("GET", captured.get().method());
        assertEquals("/RequestMyIncome", captured.get().uri().getPath());
        assertEquals(
                "dateFrom=01%2F10%2F2026&dateTo=31%2F10%2F2026"
                        + "&counterVatNumber=111111111&entityVatNumber=222222222"
                        + "&invType=1.1&nextPartitionKey=partition-1&nextRowKey=row-1",
                captured.get().uri().getRawQuery());
    }

    @Test
    void requestMyExpensesUsesItsOwnPathAndReadsWcf() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();
        BookInfoCriteria criteria = BookInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 31))
                .build();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(exchange, 200,
                    EndpointTestDocuments.wcfString(
                            EndpointTestDocuments.BOOK_INFO_XML));
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<RequestedBookInfo> result =
                        client.requestMyExpenses(criteria);

                assertTrue(result.isSuccess());
                assertEquals(EndpointTestDocuments.BOOK_INFO_DOCUMENT,
                        assertInstanceOf(MydataResult.Success.class, result).value());
            }
        }

        assertEquals("GET", captured.get().method());
        assertEquals("/RequestMyExpenses", captured.get().uri().getPath());
        assertEquals(
                "dateFrom=01%2F10%2F2026&dateTo=31%2F10%2F2026",
                captured.get().uri().getRawQuery());
    }

    @Test
    void requestVatInfoSendsGroupedPerDayFalse() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();
        PeriodInfoCriteria criteria = PeriodInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 2))
                .entityVatNumber("123456789")
                .groupedPerDay(false)
                .build();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.VAT_INFO_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<?> result = client.requestVatInfo(criteria);

                assertTrue(result.isSuccess());
                assertEquals(EndpointTestDocuments.VAT_INFO,
                        assertInstanceOf(MydataResult.Success.class, result).value());
            }
        }

        assertEquals("GET", captured.get().method());
        assertEquals("/RequestVatInfo", captured.get().uri().getPath());
        assertEquals(
                "dateFrom=01%2F10%2F2026&dateTo=02%2F10%2F2026"
                        + "&entityVatNumber=123456789&GroupedPerDay=false",
                captured.get().uri().getRawQuery());
    }

    @Test
    void requestE3InfoSendsGroupedPerDayTrue() throws Exception {
        AtomicReference<HttpTestServer.CapturedRequest> captured =
                new AtomicReference<>();
        PeriodInfoCriteria criteria = PeriodInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 2))
                .entityVatNumber("123456789")
                .groupedPerDay(true)
                .build();

        try (HttpTestServer server = HttpTestServer.start(exchange -> {
            captured.set(HttpTestServer.CapturedRequest.read(exchange));
            EndpointTestDocuments.respond(
                    exchange, 200, EndpointTestDocuments.E3_INFO_XML);
        })) {
            try (MydataClient client = MydataClient.create(config(server.baseUri()))) {
                MydataResult<?> result = client.requestE3Info(criteria);

                assertTrue(result.isSuccess());
                assertEquals(EndpointTestDocuments.E3_INFO,
                        assertInstanceOf(MydataResult.Success.class, result).value());
            }
        }

        assertEquals("GET", captured.get().method());
        assertEquals("/RequestE3Info", captured.get().uri().getPath());
        assertEquals(
                "dateFrom=01%2F10%2F2026&dateTo=02%2F10%2F2026"
                        + "&entityVatNumber=123456789&GroupedPerDay=true",
                captured.get().uri().getRawQuery());
    }
}
