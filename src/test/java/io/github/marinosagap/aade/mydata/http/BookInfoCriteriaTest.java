package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class BookInfoCriteriaTest {

    private static MydataRequest request(BookInfoCriteria criteria) {
        return criteria.applyTo(MydataRequest.get("RequestMyIncome"));
    }

    @Test
    void requiresBothDates() {
        assertThrows(NullPointerException.class,
                () -> BookInfoCriteria.builder()
                        .dateTo(LocalDate.of(2026, 10, 1))
                        .build());
        assertThrows(NullPointerException.class,
                () -> BookInfoCriteria.builder()
                        .dateFrom(LocalDate.of(2026, 10, 1))
                        .build());
    }

    @Test
    void appliesEveryQueryParameterInOrder() {
        BookInfoCriteria criteria = BookInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 31))
                .counterVatNumber("111111111")
                .entityVatNumber("222222222")
                .invoiceType(InvoiceType.SALE_INVOICE)
                .continuationToken(new ContinuationToken("partition-1", "row-1"))
                .build();

        MydataRequest request = request(criteria);

        assertEquals(
                List.of("dateFrom", "dateTo", "counterVatNumber", "entityVatNumber",
                        "invType", "nextPartitionKey", "nextRowKey"),
                List.copyOf(request.query().keySet()));
        assertEquals(List.of("01/10/2026"), request.query().get("dateFrom"));
        assertEquals(List.of("31/10/2026"), request.query().get("dateTo"));
        assertEquals(List.of("111111111"), request.query().get("counterVatNumber"));
        assertEquals(List.of("222222222"), request.query().get("entityVatNumber"));
        assertEquals(List.of("1.1"), request.query().get("invType"));
        assertEquals(List.of("partition-1"), request.query().get("nextPartitionKey"));
        assertEquals(List.of("row-1"), request.query().get("nextRowKey"));
    }

    @Test
    void omitsOptionalParametersWhenAbsent() {
        BookInfoCriteria criteria = BookInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 31))
                .build();

        assertEquals(
                List.of("dateFrom", "dateTo"),
                List.copyOf(request(criteria).query().keySet()));
    }

    @Test
    void rejectsReversedDateRange() {
        assertThrows(IllegalArgumentException.class,
                () -> BookInfoCriteria.builder()
                        .dateFrom(LocalDate.of(2026, 10, 2))
                        .dateTo(LocalDate.of(2026, 10, 1))
                        .build());
    }

    @Test
    void rejectsBlankVatNumbers() {
        assertThrows(IllegalArgumentException.class,
                () -> BookInfoCriteria.builder()
                        .dateFrom(LocalDate.of(2026, 10, 1))
                        .dateTo(LocalDate.of(2026, 10, 31))
                        .counterVatNumber(" ")
                        .build());
        assertThrows(IllegalArgumentException.class,
                () -> BookInfoCriteria.builder()
                        .dateFrom(LocalDate.of(2026, 10, 1))
                        .dateTo(LocalDate.of(2026, 10, 31))
                        .entityVatNumber(" ")
                        .build());
    }

    @Test
    void constructorValidatesDirectRecordConstruction() {
        LocalDate date = LocalDate.of(2026, 10, 1);
        assertThrows(NullPointerException.class,
                () -> new BookInfoCriteria(null, date, null, null, null, null));
        assertThrows(NullPointerException.class,
                () -> new BookInfoCriteria(date, null, null, null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new BookInfoCriteria(date, date.minusDays(1), null, null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new BookInfoCriteria(date, date, " ", null, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> new BookInfoCriteria(date, date, null, " ", null, null));
    }
}
