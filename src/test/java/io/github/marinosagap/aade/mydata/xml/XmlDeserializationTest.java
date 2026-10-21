package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.CancelledInvoicesDoc;
import io.github.marinosagap.aade.mydata.model.CorrelatedEntity;
import io.github.marinosagap.aade.mydata.model.Counterpart;
import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import io.github.marinosagap.aade.mydata.model.Issuer;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XmlDeserializationTest {

    private static final String INVOICE_NAMESPACE = "http://www.aade.gr/myDATA/invoice/v1.0";

    @Test
    void fromBytesReadsBackTheDocument() {
        InvoicesDoc document = XmlTestDocuments.minimalInvoicesDoc();
        assertEquals(document, MydataXml.fromBytes(InvoicesDoc.class, MydataXml.toBytes(document)));
    }

    @Test
    void fromXmlReadsBackTheDocument() {
        InvoicesDoc document = XmlTestDocuments.minimalInvoicesDoc();
        assertEquals(document, MydataXml.fromXml(InvoicesDoc.class, MydataXml.toXml(document)));
    }

    @Test
    void readReadsBackTheDocumentAndLeavesTheStreamOpen() {
        InvoicesDoc document = XmlTestDocuments.minimalInvoicesDoc();
        CloseTrackingInputStream in = new CloseTrackingInputStream(MydataXml.toBytes(document));
        assertEquals(document, MydataXml.read(InvoicesDoc.class, in));
        assertFalse(in.isClosed());
    }

    @Test
    void fromBytesKeepsTheGreekText() {
        byte[] bytes = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc())
                .replace("<series>A</series>", "<series>ΑΒΓ</series>")
                .getBytes(StandardCharsets.UTF_8);
        InvoicesDoc document = MydataXml.fromBytes(InvoicesDoc.class, bytes);
        assertEquals("ΑΒΓ", document.invoice().get(0).invoiceHeader().series());
        assertEquals("Υπηρεσία", document.invoice().get(0).invoiceDetails().get(0).itemDescr());
        assertEquals("Πωλητής", document.invoice().get(0).issuer().name());
        assertEquals("Πελάτης", document.invoice().get(0).counterpart().name());
    }

    @Test
    void unknownElementsAreSkippedWithTheirSubtree() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc())
                .replace("</invoice>", "<futureField><nested>ignored</nested></futureField></invoice>");
        assertEquals(XmlTestDocuments.minimalInvoicesDoc(), MydataXml.fromXml(InvoicesDoc.class, xml));
    }

    @Test
    void anUnknownEnumCodeIsRejectedWithTheElementPath() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc())
                .replace("<invoiceType>1.1</invoiceType>", "<invoiceType>9.9</invoiceType>");
        XmlDeserializationException failure = assertThrows(XmlDeserializationException.class,
                () -> MydataXml.fromXml(InvoicesDoc.class, xml));
        assertTrue(failure.getMessage().contains("InvoicesDoc/invoice/invoiceHeader/invoiceType"),
                failure.getMessage());
        assertTrue(failure.getMessage().contains("InvoiceType"), failure.getMessage());
        assertTrue(failure.getMessage().contains("9.9"), failure.getMessage());
    }

    @Test
    void aRootElementWithAnotherNameIsRejected() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc())
                .replace("<InvoicesDoc", "<NotInvoicesDoc");
        XmlDeserializationException failure = assertThrows(XmlDeserializationException.class,
                () -> MydataXml.fromXml(InvoicesDoc.class, xml));
        assertTrue(failure.getMessage().contains("InvoicesDoc"), failure.getMessage());
        assertTrue(failure.getMessage().contains("NotInvoicesDoc"), failure.getMessage());
    }

    @Test
    void aRootElementWithAnotherNamespaceIsRejected() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc())
                .replace("xmlns=\"" + INVOICE_NAMESPACE + "\"", "xmlns=\"urn:wrong\"");
        XmlDeserializationException failure = assertThrows(XmlDeserializationException.class,
                () -> MydataXml.fromXml(InvoicesDoc.class, xml));
        assertTrue(failure.getMessage().contains(INVOICE_NAMESPACE), failure.getMessage());
        assertTrue(failure.getMessage().contains("urn:wrong"), failure.getMessage());
    }

    @Test
    void aDuplicateScalarIsRejected() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc())
                .replace("<invoiceType>1.1</invoiceType>",
                        "<invoiceType>1.1</invoiceType><invoiceType>1.2</invoiceType>");
        XmlDeserializationException failure = assertThrows(XmlDeserializationException.class,
                () -> MydataXml.fromXml(InvoicesDoc.class, xml));
        assertTrue(failure.getMessage().contains("InvoicesDoc/invoice/invoiceHeader/invoiceType"),
                failure.getMessage());
    }

    @Test
    void anAbsentListReadsAsNull() {
        String xml = "<InvoicesDoc xmlns=\"" + INVOICE_NAMESPACE + "\"></InvoicesDoc>";
        assertEquals(new InvoicesDoc(null), MydataXml.fromXml(InvoicesDoc.class, xml));
    }

    @Test
    void repeatedListElementsKeepTheirDocumentOrder() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc());
        int start = xml.indexOf("<invoice>");
        int end = xml.indexOf("</invoice>") + "</invoice>".length();
        String second = xml.substring(start, end).replace("<lineNumber>1</lineNumber>",
                "<lineNumber>2</lineNumber>");
        String doubled = xml.substring(0, end) + second + xml.substring(end);
        InvoicesDoc document = MydataXml.fromXml(InvoicesDoc.class, doubled);
        assertEquals(2, document.invoice().size());
        assertEquals(1, document.invoice().get(0).invoiceDetails().get(0).lineNumber());
        assertEquals(2, document.invoice().get(1).invoiceDetails().get(0).lineNumber());
    }

    @Test
    void emptyTextReadsAsAnEmptyStringForStrings() {
        String xml = MydataXml.toXml(XmlTestDocuments.invoicesDocWith(
                XmlTestDocuments.headerWithEmptySeries()));
        InvoicesDoc document = MydataXml.fromXml(InvoicesDoc.class, xml);
        assertEquals("", document.invoice().get(0).invoiceHeader().series());
    }

    @Test
    void emptyTextReadsAsNullForOtherScalars() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc())
                .replace("<invoiceHeader>", "<invoiceHeader><exchangeRate></exchangeRate>");
        InvoicesDoc document = MydataXml.fromXml(InvoicesDoc.class, xml);
        assertNull(document.invoice().get(0).invoiceHeader().exchangeRate());
    }

    @Test
    void anEmptyScalarInsideAListIsRejectedWithTheElementPath() {
        String xml = MydataXml.toXml(XmlTestDocuments.invoicesDocWith(
                XmlTestDocuments.headerWithCorrelatedInvoices()))
                .replace("<correlatedInvoices>100</correlatedInvoices>",
                        "<correlatedInvoices></correlatedInvoices>");
        XmlDeserializationException failure = assertThrows(XmlDeserializationException.class,
                () -> MydataXml.fromXml(InvoicesDoc.class, xml));
        assertTrue(failure.getMessage().contains("InvoicesDoc/invoice/invoiceHeader/correlatedInvoices"),
                failure.getMessage());
    }

    @Test
    void partiesAreReadAsTheirOwnType() {
        InvoicesDoc document = MydataXml.fromXml(InvoicesDoc.class,
                MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc()));
        assertInstanceOf(Issuer.class, document.invoice().get(0).issuer());
        assertInstanceOf(Counterpart.class, document.invoice().get(0).counterpart());
    }

    @Test
    void aCorrelatedEntityIsReadAsAnIssuer() {
        InvoicesDoc document = MydataXml.fromXml(InvoicesDoc.class,
                MydataXml.toXml(XmlTestDocuments.invoicesDocWithCorrelatedEntity()));
        CorrelatedEntity entity = document.invoice().get(0).invoiceHeader()
                .otherCorrelatedEntities().get(0);
        assertInstanceOf(Issuer.class, entity.entityData());
        assertEquals("Πωλητής", entity.entityData().name());
    }

    @Test
    void aCounterpartInTheEntityDataSlotIsReadBackAsAnIssuer() {
        InvoicesDoc document = MydataXml.fromXml(InvoicesDoc.class,
                MydataXml.toXml(XmlTestDocuments.invoicesDocWithCorrelatedCounterpart()));
        CorrelatedEntity entity = document.invoice().get(0).invoiceHeader()
                .otherCorrelatedEntities().get(0);
        assertFalse(entity.entityData() instanceof Counterpart,
                "the schema carries no party discriminator, so the slot reads back as an issuer");
        assertInstanceOf(Issuer.class, entity.entityData());
        assertEquals("Πελάτης", entity.entityData().name());
    }

    @Test
    void aDocumentWithADtdIsRejectedWithoutReadingTheExternalFile(@TempDir Path directory)
            throws IOException {
        Path secret = directory.resolve("secret.txt");
        Files.writeString(secret, "TOP-SECRET-CONTENT");
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<!DOCTYPE InvoicesDoc [ <!ENTITY xxe SYSTEM \"" + secret.toUri() + "\"> ]>"
                + "<InvoicesDoc xmlns=\"" + INVOICE_NAMESPACE + "\">"
                + "<invoice><uid>&xxe;</uid></invoice></InvoicesDoc>";
        XmlDeserializationException failure = assertThrows(XmlDeserializationException.class,
                () -> MydataXml.fromXml(InvoicesDoc.class, xml));
        assertTrue(failure.getMessage().contains("DTD"), failure.getMessage());
        assertFalse(failure.getMessage().contains("TOP-SECRET-CONTENT"), failure.getMessage());
    }

    @Test
    void aResponseDocumentRoundTripsWithoutANamespace() {
        ResponseDoc document = XmlTestDocuments.responseDocWithResponse();
        assertEquals(document, MydataXml.fromXml(ResponseDoc.class, MydataXml.toXml(document)));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> MydataXml.fromXml(null, "<InvoicesDoc/>"));
        assertThrows(NullPointerException.class, () -> MydataXml.fromXml(InvoicesDoc.class, null));
        assertThrows(NullPointerException.class, () -> MydataXml.read(InvoicesDoc.class, null));
    }

    @Test
    void anUnsupportedRootTypeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> MydataXml.fromXml(CancelledInvoicesDoc.class, "<InvoicesDoc/>"));
    }

    /**
     * An input stream that records whether it was closed.
     */
    private static final class CloseTrackingInputStream extends ByteArrayInputStream {

        private boolean closed;

        CloseTrackingInputStream(byte[] bytes) {
            super(bytes);
        }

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
