package io.github.marinosagap.aade.mydata.http;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class PeriodInfoCriteriaTest {

    private static MydataRequest request(PeriodInfoCriteria criteria) {
        return criteria.applyTo(MydataRequest.get("RequestVatInfo"));
    }

    @Test
    void requiresBothDates() {
        assertThrows(NullPointerException.class,
                () -> PeriodInfoCriteria.builder()
                        .dateTo(LocalDate.of(2026, 10, 1))
                        .build());
        assertThrows(NullPointerException.class,
                () -> PeriodInfoCriteria.builder()
                        .dateFrom(LocalDate.of(2026, 10, 1))
                        .build());
    }

    @Test
    void appliesEveryQueryParameterInOrder() {
        PeriodInfoCriteria criteria = PeriodInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 2))
                .entityVatNumber("123456789")
                .groupedPerDay(false)
                .continuationToken(new ContinuationToken("partition-1", "row-1"))
                .build();

        MydataRequest request = request(criteria);

        assertEquals(
                List.of("dateFrom", "dateTo", "entityVatNumber",
                        "GroupedPerDay", "nextPartitionKey", "nextRowKey"),
                List.copyOf(request.query().keySet()));
        assertEquals(List.of("01/10/2026"), request.query().get("dateFrom"));
        assertEquals(List.of("02/10/2026"), request.query().get("dateTo"));
        assertEquals(List.of("123456789"), request.query().get("entityVatNumber"));
        assertEquals(List.of("false"), request.query().get("GroupedPerDay"));
        assertEquals(List.of("partition-1"), request.query().get("nextPartitionKey"));
        assertEquals(List.of("row-1"), request.query().get("nextRowKey"));
    }

    @Test
    void sendsGroupedPerDayInExactCase() {
        PeriodInfoCriteria criteria = PeriodInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 2))
                .groupedPerDay(true)
                .build();

        MydataRequest request = request(criteria);

        assertEquals(List.of("true"), request.query().get("GroupedPerDay"));
        assertFalse(request.query().containsKey("groupedPerDay"));
    }

    @Test
    void omitsTokenWhenAbsent() {
        PeriodInfoCriteria criteria = PeriodInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 2))
                .build();

        assertEquals(
                List.of("dateFrom", "dateTo", "GroupedPerDay"),
                List.copyOf(request(criteria).query().keySet()));
    }

    @Test
    void rejectsReversedDateRange() {
        assertThrows(IllegalArgumentException.class,
                () -> PeriodInfoCriteria.builder()
                        .dateFrom(LocalDate.of(2026, 10, 2))
                        .dateTo(LocalDate.of(2026, 10, 1))
                        .build());
    }

    @Test
    void rejectsBlankVatNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> PeriodInfoCriteria.builder()
                        .dateFrom(LocalDate.of(2026, 10, 1))
                        .dateTo(LocalDate.of(2026, 10, 2))
                        .entityVatNumber("  ")
                        .build());
    }

    @Test
    void rejectsTokenWhenGroupedPerDayIsTrue() {
        assertThrows(IllegalArgumentException.class,
                () -> PeriodInfoCriteria.builder()
                        .dateFrom(LocalDate.of(2026, 10, 1))
                        .dateTo(LocalDate.of(2026, 10, 2))
                        .groupedPerDay(true)
                        .continuationToken(new ContinuationToken("p", "r"))
                        .build());
    }

    @Test
    void constructorValidatesDirectRecordConstruction() {
        LocalDate date = LocalDate.of(2026, 10, 1);
        assertThrows(NullPointerException.class,
                () -> new PeriodInfoCriteria(null, date, null, false, null));
        assertThrows(NullPointerException.class,
                () -> new PeriodInfoCriteria(date, null, null, false, null));
        assertThrows(IllegalArgumentException.class,
                () -> new PeriodInfoCriteria(date, date.minusDays(1), null, false, null));
        assertThrows(IllegalArgumentException.class,
                () -> new PeriodInfoCriteria(date, date, " ", false, null));
        assertThrows(IllegalArgumentException.class,
                () -> new PeriodInfoCriteria(date, date, null, true,
                        new ContinuationToken("p", "r")));
    }

    @Test
    void defaultsToUngrouped() {
        PeriodInfoCriteria criteria = PeriodInfoCriteria.builder()
                .dateFrom(LocalDate.of(2026, 10, 1))
                .dateTo(LocalDate.of(2026, 10, 2))
                .build();

        assertFalse(criteria.groupedPerDay());
        assertNull(criteria.continuationToken());
    }
}
