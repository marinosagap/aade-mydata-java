package io.github.marinosagap.aade.mydata.xml;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.marinosagap.aade.mydata.model.request.BookInfo;
import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import io.github.marinosagap.aade.mydata.model.request.RequestedBookInfo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class RequestedBookInfoCodecTest {

    private static final String NAMESPACE =
            "https://www.aade.gr/myDATA/requestedBookInfo/v1.0";

    @Test
    void parsesALowercaseSelfpricingRow() {
        RequestedBookInfo document = MydataXml.fromResponse(
                RequestedBookInfo.class, bookXml("selfpricing").getBytes(UTF_8));

        assertEquals(expectedDocument(), document);
    }

    @Test
    void parsesACapitalisedSelfPricingRow() {
        RequestedBookInfo document = MydataXml.fromResponse(
                RequestedBookInfo.class, bookXml("selfPricing").getBytes(UTF_8));

        assertEquals(expectedDocument(), document);
    }

    @Test
    void roundTripsARequestedBookInfoDocument() {
        String xml = MydataXml.toXml(expectedDocument());

        assertTrue(xml.contains("xmlns=\"" + NAMESPACE + "\""), xml);
        assertTrue(xml.contains("<bookInfo>"), xml);
        assertTrue(xml.contains("<selfPricing>true</selfPricing>"), xml);
        assertEquals(expectedDocument(),
                MydataXml.fromResponse(RequestedBookInfo.class, xml.getBytes(UTF_8)));
    }

    @Test
    void copiesTheBookInfoListDefensively() {
        List<BookInfo> rows = new ArrayList<>();
        rows.add(expectedRow());

        RequestedBookInfo document = new RequestedBookInfo(null, rows);
        rows.clear();

        assertEquals(1, document.bookInfo().size());
        assertThrows(UnsupportedOperationException.class,
                () -> document.bookInfo().add(expectedRow()));
    }

    private static String bookXml(String selfPricingElement) {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <RequestedBookInfo xmlns="%s">
                    <continuationToken>
                        <nextPartitionKey>partition-1</nextPartitionKey>
                        <nextRowKey>row-1</nextRowKey>
                    </continuationToken>
                    <bookInfo>
                        <counterVatNumber>123456789</counterVatNumber>
                        <issueDate>19/10/2026</issueDate>
                        <invType>11.1</invType>
                        <%s>true</%s>
                        <invoiceDetailType>1</invoiceDetailType>
                        <netValue>100.00</netValue>
                        <vatAmount>24.00</vatAmount>
                        <withheldAmount>1.00</withheldAmount>
                        <otherTaxesAmount>2.00</otherTaxesAmount>
                        <stampDutyAmount>3.00</stampDutyAmount>
                        <feesAmount>4.00</feesAmount>
                        <deductionsAmount>5.00</deductionsAmount>
                        <thirdPartyAmount>6.00</thirdPartyAmount>
                        <grossValue>124.00</grossValue>
                        <count>2</count>
                        <minMark>100</minMark>
                        <maxMark>200</maxMark>
                    </bookInfo>
                </RequestedBookInfo>
                """.formatted(NAMESPACE, selfPricingElement, selfPricingElement);
    }

    private static RequestedBookInfo expectedDocument() {
        return new RequestedBookInfo(
                new ContinuationToken("partition-1", "row-1"),
                List.of(expectedRow()));
    }

    private static BookInfo expectedRow() {
        return new BookInfo(
                "123456789",
                "19/10/2026",
                "11.1",
                true,
                "1",
                new BigDecimal("100.00"),
                new BigDecimal("24.00"),
                new BigDecimal("1.00"),
                new BigDecimal("2.00"),
                new BigDecimal("3.00"),
                new BigDecimal("4.00"),
                new BigDecimal("5.00"),
                new BigDecimal("6.00"),
                new BigDecimal("124.00"),
                2,
                "100",
                "200");
    }
}
