package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.AadeBookInvoice;
import io.github.marinosagap.aade.mydata.model.CancelledInvoicesDoc;
import io.github.marinosagap.aade.mydata.model.InvoiceHeader;
import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XmlSerializationTest {

    private static final String INVOICE_NAMESPACE = "http://www.aade.gr/myDATA/invoice/v1.0";
    private static final String INCOME_NAMESPACE =
            "https://www.aade.gr/myDATA/incomeClassificaton/v1.0";
    private static final String EXPENSES_NAMESPACE =
            "https://www.aade.gr/myDATA/expensesClassificaton/v1.0";
    private static final String PAYMENT_NAMESPACE =
            "https://www.aade.gr/myDATA/paymentMethod/v1.0";

    @Test
    void outputStartsWithTheXmlDeclaration() {
        byte[] bytes = MydataXml.toBytes(XmlTestDocuments.minimalInvoicesDoc());
        String xml = new String(bytes, StandardCharsets.UTF_8);
        assertTrue(xml.startsWith("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"), xml);
    }

    @Test
    void rootElementCarriesTheDefaultNamespace() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc());
        int root = xml.indexOf("<InvoicesDoc");
        assertTrue(root >= 0, xml);
        assertTrue(xml.startsWith("<InvoicesDoc xmlns=\"" + INVOICE_NAMESPACE + "\"", root), xml);
    }

    @Test
    void rootDeclaresEveryPrefixTheDocumentSupports() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc());
        assertTrue(xml.contains("xmlns:icls=\"" + INCOME_NAMESPACE + "\""), xml);
        assertTrue(xml.contains("xmlns:ecls=\"" + EXPENSES_NAMESPACE + "\""), xml);
    }

    @Test
    void toXmlMatchesToBytes() {
        InvoicesDoc document = XmlTestDocuments.minimalInvoicesDoc();
        assertEquals(new String(MydataXml.toBytes(document), StandardCharsets.UTF_8),
                MydataXml.toXml(document));
    }

    @Test
    void nullComponentsAreOmitted() {
        String xml = MydataXml.toXml(invoicesDocWith(XmlTestDocuments.headerWithoutSeries()));
        assertFalse(xml.contains("<series"), xml);
    }

    @Test
    void emptyListsAreOmitted() {
        String xml = MydataXml.toXml(new InvoicesDoc(List.of()));
        assertFalse(xml.contains("<invoice"), xml);
    }

    @Test
    void emptyStringsWriteAnEmptyElement() {
        String xml = MydataXml.toXml(invoicesDocWith(XmlTestDocuments.headerWithEmptySeries()));
        assertTrue(xml.contains("<series"), xml);
        assertTrue(xml.contains("<series></series>") || xml.contains("<series/>"), xml);
    }

    @Test
    void decimalsKeepTheirScale() {
        String xml = MydataXml.toXml(XmlTestDocuments.invoicesDocWithDecimalScale());
        assertTrue(xml.contains(">0.10<"), xml);
        assertFalse(xml.contains("0.1E"), xml);
    }

    @Test
    void datesAndTimesUseTheIsoForm() {
        String xml = MydataXml.toXml(invoicesDocWith(XmlTestDocuments.headerWithTimestamps()));
        assertTrue(xml.contains("<issueDate>2026-10-19</issueDate>"), xml);
        assertTrue(xml.contains("<dispatchDate>2026-10-20</dispatchDate>"), xml);
        assertTrue(xml.contains("<dispatchTime>10:15:00</dispatchTime>"), xml);
    }

    @Test
    void dateTimesUseTheIsoFormWithSeconds() {
        String xml = MydataXml.toXml(XmlTestDocuments.requestedE3InfoWithDateTime());
        assertTrue(xml.contains("<IssueDate>2026-10-19T10:15:00</IssueDate>"), xml);
    }

    @Test
    void booleansAndEnumsUseTheirWireValues() {
        String xml = MydataXml.toXml(invoicesDocWith(XmlTestDocuments.headerWithTimestamps()));
        assertTrue(xml.contains("<vatPaymentSuspension>true</vatPaymentSuspension>"), xml);
        assertTrue(xml.contains("<selfPricing>false</selfPricing>"), xml);
        assertTrue(xml.contains("<invoiceType>1.1</invoiceType>"), xml);
        assertTrue(xml.contains("<vatCategory>1</vatCategory>"), xml);
    }

    @Test
    void paymentMethodDetailWritesCapitalisedNestedRecords() {
        String xml = MydataXml.toXml(XmlTestDocuments.invoicesDocWithPaymentMethodDetail());
        assertTrue(xml.contains("<ProvidersSignature>"), xml);
        assertTrue(xml.contains("<SigningAuthor>Σύνταξη</SigningAuthor>"), xml);
        assertTrue(xml.contains("<Signature>Signature</Signature>"), xml);
        assertTrue(xml.contains("<EndToEndReferenceID>reference-1</EndToEndReferenceID>"), xml);
        assertTrue(xml.contains("<ECRToken>"), xml);
        assertTrue(xml.contains("<SessionNumber>sess01</SessionNumber>"), xml);
    }

    @Test
    void invoicesDocDeclaresTheClassificationPrefixes() {
        String xml = MydataXml.toXml(XmlTestDocuments.invoicesDocWithClassifications());
        assertTrue(xml.contains("xmlns:icls=\"" + INCOME_NAMESPACE + "\""), xml);
        assertTrue(xml.contains("xmlns:ecls=\"" + EXPENSES_NAMESPACE + "\""), xml);
        assertTrue(xml.contains("<incomeClassification>"), xml);
        assertTrue(xml.contains("<expensesClassification>"), xml);
        assertTrue(xml.contains("<icls:classificationType>E3_561_001</icls:classificationType>"), xml);
        assertTrue(xml.contains("<ecls:classificationType>E3_101</ecls:classificationType>"), xml);
    }

    @Test
    void paymentMethodsDocDeclaresTheInvoicePrefix() {
        String xml = MydataXml.toXml(XmlTestDocuments.paymentMethodsDocWithDetails());
        assertTrue(xml.contains("xmlns:inv=\"" + INVOICE_NAMESPACE + "\""), xml);
        assertTrue(xml.contains("<inv:type>3</inv:type>"), xml);
        assertTrue(xml.contains("<inv:amount>100.00</inv:amount>"), xml);
        assertTrue(xml.contains("<inv:ProvidersSignature>"), xml);
    }

    @Test
    void requestedDocDeclaresItsPrefixes() {
        String xml = MydataXml.toXml(XmlTestDocuments.requestedDocWithAllWrappers());
        assertTrue(xml.contains("xmlns:icls=\"" + INCOME_NAMESPACE + "\""), xml);
        assertTrue(xml.contains("xmlns:ecls=\"" + EXPENSES_NAMESPACE + "\""), xml);
        assertTrue(xml.contains("xmlns:pm=\"" + PAYMENT_NAMESPACE + "\""), xml);
    }

    @Test
    void requestedDocWritesIncomeClassificationsInTheInvoiceNamespace() {
        String xml = MydataXml.toXml(XmlTestDocuments.requestedDocWithAllWrappers());
        assertTrue(xml.contains("<incomeClassificationsDoc>"), xml);
        assertTrue(xml.contains("<incomeInvoiceClassification>"), xml);
        assertTrue(xml.contains("<icls:invoiceMark>100</icls:invoiceMark>"), xml);
        assertFalse(xml.contains("<icls:incomeInvoiceClassification>"), xml);
    }

    @Test
    void requestedDocWritesPaymentMethodsInTheInvoiceNamespace() {
        String xml = MydataXml.toXml(XmlTestDocuments.requestedDocWithAllWrappers());
        assertTrue(xml.contains("<paymentMethodsDoc>"), xml);
        assertTrue(xml.contains("<paymentMethods>"), xml);
        assertTrue(xml.contains("<pm:invoiceMark>100</pm:invoiceMark>"), xml);
        assertTrue(xml.contains("<pm:paymentMethodDetails>"), xml);
        assertTrue(xml.contains("<type>3</type>"), xml);
        assertFalse(xml.contains("<pm:type>"), xml);
    }

    @Test
    void responseDocHasNoNamespace() {
        String xml = MydataXml.toXml(XmlTestDocuments.responseDocWithResponse());
        assertFalse(xml.contains("xmlns"), xml);
        assertTrue(xml.contains("<ResponseDoc>"), xml);
        assertTrue(xml.contains("<statusCode>Success</statusCode>"), xml);
    }

    @Test
    void repeatedListElementsAreWrittenOncePerItemInDocumentOrder() {
        String xml = MydataXml.toXml(XmlTestDocuments.invoicesDocWithTwoLines());
        assertEquals(2, countOccurrences(xml, "<invoiceDetails>"), xml);
        assertTrue(xml.indexOf("<lineNumber>1</lineNumber>")
                < xml.indexOf("<lineNumber>2</lineNumber>"), xml);
    }

    @Test
    void repeatedScalarListElementsAreWrittenOncePerItem() {
        String xml = MydataXml.toXml(invoicesDocWith(XmlTestDocuments.headerWithCorrelatedInvoices()));
        assertEquals(2, countOccurrences(xml, "<correlatedInvoices>"), xml);
        assertTrue(xml.indexOf("<correlatedInvoices>100</correlatedInvoices>")
                < xml.indexOf("<correlatedInvoices>200</correlatedInvoices>"), xml);
    }

    @Test
    void unsupportedRootIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> MydataXml.toBytes(new CancelledInvoicesDoc(List.of())));
    }

    @Test
    void nullDocumentIsRejected() {
        assertThrows(NullPointerException.class, () -> MydataXml.toBytes(null));
    }

    @Test
    void writeLeavesTheStreamOpen() {
        CloseTrackingOutputStream out = new CloseTrackingOutputStream();
        MydataXml.write(XmlTestDocuments.minimalInvoicesDoc(), out);
        assertFalse(out.isClosed());
        assertTrue(out.size() > 0);
    }

    private static InvoicesDoc invoicesDocWith(InvoiceHeader header) {
        AadeBookInvoice invoice = new AadeBookInvoice(null, null, null, null, null,
                XmlTestDocuments.issuer(), XmlTestDocuments.counterpart(), header, null,
                List.of(XmlTestDocuments.minimalLine()), null, XmlTestDocuments.minimalSummary(),
                null, null);
        return new InvoicesDoc(List.of(invoice));
    }

    private static int countOccurrences(String text, String needle) {
        int count = 0;
        int index = text.indexOf(needle);
        while (index >= 0) {
            count++;
            index = text.indexOf(needle, index + needle.length());
        }
        return count;
    }

    /**
     * An output stream that records whether it was closed.
     */
    private static final class CloseTrackingOutputStream extends ByteArrayOutputStream {

        private boolean closed;

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        boolean isClosed() {
            return closed;
        }
    }
}
