package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class RequestDocsCriteriaTest {

    private static MydataRequest request(RequestDocsCriteria criteria) {
        return criteria.applyTo(MydataRequest.get("RequestDocs"));
    }

    @Test
    void builderDefaultsToNoOptionalValues() {
        RequestDocsCriteria criteria = RequestDocsCriteria.builder()
                .mark(0)
                .build();

        assertEquals(0, criteria.mark());
        assertNull(criteria.entityVatNumber());
        assertNull(criteria.dateFrom());
        assertNull(criteria.dateTo());
        assertNull(criteria.receiverVatNumber());
        assertNull(criteria.invoiceType());
        assertNull(criteria.maxMark());
        assertNull(criteria.continuationToken());
        assertEquals(List.of("mark"), List.copyOf(request(criteria).query().keySet()));
        assertEquals(List.of("0"), request(criteria).query().get("mark"));
    }

    @Test
    void appliesEveryQueryParameterInOrder() {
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

        MydataRequest request = request(criteria);

        assertEquals(
                List.of("mark", "entityVatNumber", "dateFrom", "dateTo",
                        "receiverVatNumber", "invType", "maxMark",
                        "nextPartitionKey", "nextRowKey"),
                List.copyOf(request.query().keySet()));
        assertEquals(List.of("42"), request.query().get("mark"));
        assertEquals(List.of("123456789"), request.query().get("entityVatNumber"));
        assertEquals(List.of("01/10/2026"), request.query().get("dateFrom"));
        assertEquals(List.of("02/10/2026"), request.query().get("dateTo"));
        assertEquals(List.of("987654321"), request.query().get("receiverVatNumber"));
        assertEquals(List.of("1.1"), request.query().get("invType"));
        assertEquals(List.of("100"), request.query().get("maxMark"));
        assertEquals(List.of("partition-1"), request.query().get("nextPartitionKey"));
        assertEquals(List.of("row-1"), request.query().get("nextRowKey"));
    }

    @Test
    void formatsDatesAsDayMonthYear() {
        RequestDocsCriteria criteria = RequestDocsCriteria.builder()
                .mark(1)
                .dateFrom(LocalDate.of(2026, 1, 2))
                .dateTo(LocalDate.of(2026, 12, 31))
                .build();

        assertEquals(List.of("02/01/2026"), request(criteria).query().get("dateFrom"));
        assertEquals(List.of("31/12/2026"), request(criteria).query().get("dateTo"));
    }

    @Test
    void allowsSingleDateBound() {
        RequestDocsCriteria fromOnly = RequestDocsCriteria.builder()
                .mark(1)
                .dateFrom(LocalDate.of(2026, 10, 1))
                .build();
        RequestDocsCriteria toOnly = RequestDocsCriteria.builder()
                .mark(1)
                .dateTo(LocalDate.of(2026, 10, 2))
                .build();

        assertEquals(List.of("01/10/2026"), request(fromOnly).query().get("dateFrom"));
        assertNull(request(fromOnly).query().get("dateTo"));
        assertNull(request(toOnly).query().get("dateFrom"));
        assertEquals(List.of("02/10/2026"), request(toOnly).query().get("dateTo"));
    }

    @Test
    void omitsTokenWhenAbsent() {
        RequestDocsCriteria criteria = RequestDocsCriteria.builder()
                .mark(1)
                .build();

        assertEquals(List.of("mark"), List.copyOf(request(criteria).query().keySet()));
    }

    @Test
    void rejectsNegativeMark() {
        assertThrows(IllegalArgumentException.class,
                () -> RequestDocsCriteria.builder().mark(-1).build());
    }

    @Test
    void rejectsNegativeMaxMark() {
        assertThrows(IllegalArgumentException.class,
                () -> RequestDocsCriteria.builder().mark(1).maxMark(-1L).build());
    }

    @Test
    void rejectsReversedDateRange() {
        assertThrows(IllegalArgumentException.class,
                () -> RequestDocsCriteria.builder()
                        .mark(1)
                        .dateFrom(LocalDate.of(2026, 10, 2))
                        .dateTo(LocalDate.of(2026, 10, 1))
                        .build());
    }

    @Test
    void rejectsBlankVatNumbers() {
        assertThrows(IllegalArgumentException.class,
                () -> RequestDocsCriteria.builder()
                        .mark(1)
                        .entityVatNumber("   ")
                        .build());
        assertThrows(IllegalArgumentException.class,
                () -> RequestDocsCriteria.builder()
                        .mark(1)
                        .receiverVatNumber(" ")
                        .build());
    }

    @Test
    void constructorValidatesDirectRecordConstruction() {
        assertThrows(IllegalArgumentException.class,
                () -> new RequestDocsCriteria(
                        -1, null, null, null, null, null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new RequestDocsCriteria(
                        1, null, null, null, null, null, -1L, null));
        assertThrows(IllegalArgumentException.class,
                () -> new RequestDocsCriteria(
                        1, " ", null, null, null, null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new RequestDocsCriteria(
                        1, null, LocalDate.of(2026, 10, 2),
                        LocalDate.of(2026, 10, 1), null, null, null, null));
    }

    @Test
    void builderRequiresMark() {
        assertThrows(IllegalArgumentException.class,
                () -> RequestDocsCriteria.builder().build());
    }
}
