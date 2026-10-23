package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.CancelledInvoicesDoc;
import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceIncomeClassification;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceIncomeClassificationDetail;
import io.github.marinosagap.aade.mydata.model.enums.TransactionMode;
import io.github.marinosagap.aade.mydata.model.response.AadeResponse;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseError;
import io.github.marinosagap.aade.mydata.model.response.ResponseErrors;
import io.github.marinosagap.aade.mydata.model.response.ResponseStatusCode;
import org.junit.jupiter.api.Test;
import org.w3c.dom.ls.LSInput;
import org.xml.sax.SAXParseException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XmlValidationTest {

    private static final String INVOICE_NAMESPACE = "http://www.aade.gr/myDATA/invoice/v1.0";
    private static final String XSI_NAMESPACE = "http://www.w3.org/2001/XMLSchema-instance";

    @Test
    void everySupportedRootValidatesAgainstItsBundledSchema() {
        List<Object> documents = List.of(
                XmlTestDocuments.minimalInvoicesDoc(),
                XmlTestDocuments.minimalPaymentMethodsDoc(),
                XmlTestDocuments.minimalRequestedDoc(),
                XmlTestDocuments.minimalRequestedVatInfo(),
                XmlTestDocuments.minimalRequestedE3Info(),
                XmlTestDocuments.minimalRequestedBookInfo(),
                XmlTestDocuments.minimalResponseDoc(),
                XmlTestDocuments.minimalIncomeClassificationsDoc(),
                XmlTestDocuments.minimalExpensesClassificationsDoc());
        for (Object document : documents) {
            assertDoesNotThrow(
                    () -> MydataXml.validate(document.getClass(), MydataXml.toBytes(document)),
                    document.getClass().getSimpleName());
        }
    }

    @Test
    void validateOfADocumentUsesItsRuntimeType() {
        assertDoesNotThrow(() -> MydataXml.validate(XmlTestDocuments.minimalInvoicesDoc()));
    }

    @Test
    void toValidatedBytesReturnsTheSameBytesAsToBytes() {
        InvoicesDoc document = XmlTestDocuments.minimalInvoicesDoc();
        assertArrayEquals(MydataXml.toBytes(document), MydataXml.toValidatedBytes(document));
    }

    @Test
    void anInvoiceWithoutItsRequiredTypeFailsWithSchemaFileAndLocation() {
        InvoicesDoc document = XmlTestDocuments.invoicesDocWithoutInvoiceType();
        XmlValidationException failure = assertThrows(XmlValidationException.class,
                () -> MydataXml.validate(InvoicesDoc.class, MydataXml.toBytes(document)));
        assertEquals("InvoicesDoc-v2.0.2.xsd", failure.schemaFile());
        assertTrue(failure.getMessage().contains("InvoicesDoc-v2.0.2.xsd"),
                failure.getMessage());
        assertTrue(failure.line() > 0, failure.getMessage());
        assertTrue(failure.column() > 0, failure.getMessage());
        assertTrue(failure.getMessage()
                .contains(":" + failure.line() + ":" + failure.column() + ":"), failure.getMessage());
        assertInstanceOf(SAXParseException.class, failure.getCause());
    }

    @Test
    void requestedDocWithEveryNestedDocumentValidates() {
        assertDoesNotThrow(
                () -> MydataXml.validate(XmlTestDocuments.minimalRequestedDoc()));
    }

    @Test
    void aSuccessfulResponseValidates() {
        assertDoesNotThrow(() -> MydataXml.validate(XmlTestDocuments.minimalResponseDoc()));
    }

    @Test
    void anErrorResponseValidates() {
        AadeResponse response = new AadeResponse(null, null, null, null, null, null, null,
                null, null, null,
                new ResponseErrors(List.of(new ResponseError("bad", "E1"))),
                ResponseStatusCode.VALIDATION_ERROR);
        ResponseDoc document = new ResponseDoc(List.of(response));
        assertDoesNotThrow(() -> MydataXml.validate(document));
    }

    @Test
    void aResponseWithBothInvoiceMarkAndErrorsFailsTheSchemaChoice() {
        AadeResponse response = new AadeResponse(1, null, 100L, null, null, null, null,
                null, null, null,
                new ResponseErrors(List.of(new ResponseError("bad", "E1"))),
                ResponseStatusCode.VALIDATION_ERROR);
        ResponseDoc document = new ResponseDoc(List.of(response));
        XmlValidationException failure = assertThrows(XmlValidationException.class,
                () -> MydataXml.validate(document));
        assertEquals("response-v2.0.2.xsd", failure.schemaFile());
    }

    @Test
    void aClassificationWithBothTransactionModeAndDetailsFailsTheSchemaChoice() {
        InvoiceIncomeClassification classification = new InvoiceIncomeClassification(100L, null,
                null, TransactionMode.REJECTION_DISAGREEMENT,
                List.of(new InvoiceIncomeClassificationDetail(1,
                        List.of(XmlTestDocuments.incomeClassification()))));
        IncomeClassificationsDoc document = new IncomeClassificationsDoc(List.of(classification));
        XmlValidationException failure = assertThrows(XmlValidationException.class,
                () -> MydataXml.validate(document));
        assertEquals("incomeClassification-v2.0.2.xsd", failure.schemaFile());
    }

    @Test
    void anUnsupportedRootIsRejectedBeforeTheDocumentIsRead() {
        assertThrows(IllegalArgumentException.class,
                () -> MydataXml.validate(CancelledInvoicesDoc.class, new byte[0]));
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class,
                () -> MydataXml.validate((Class<?>) null, new byte[0]));
        assertThrows(NullPointerException.class,
                () -> MydataXml.validate(InvoicesDoc.class, (byte[]) null));
    }

    @Test
    void validateOfAStreamLeavesTheStreamOpen() {
        CloseTrackingInputStream in =
                new CloseTrackingInputStream(MydataXml.toBytes(XmlTestDocuments.minimalInvoicesDoc()));
        MydataXml.validate(InvoicesDoc.class, in);
        assertFalse(in.isClosed());
    }

    @Test
    void validationIgnoresTheSchemaLocationHint() {
        String xml = MydataXml.toXml(XmlTestDocuments.minimalInvoicesDoc());
        int rootEnd = xml.indexOf('>', xml.indexOf("<InvoicesDoc"));
        String withHint = xml.substring(0, rootEnd)
                + " xmlns:xsi=\"" + XSI_NAMESPACE + "\""
                + " xsi:schemaLocation=\"" + INVOICE_NAMESPACE
                + " https://example.invalid/missing-schema.xsd\""
                + xml.substring(rootEnd);
        assertDoesNotThrow(() -> MydataXml.validate(InvoicesDoc.class,
                withHint.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void theResolverServesOnlyTheBundledSchemaNames() throws IOException {
        BundledSchemaResolver resolver = new BundledSchemaResolver();
        assertNull(resolver.resolveResource(null, null, null, null, null));
        assertNull(resolver.resolveResource(null, null, null,
                "https://example.invalid/missing-schema.xsd", null));
        LSInput input = resolver.resolveResource(null, null, null,
                "file:///some/where/InvoicesDoc-v2.0.2.xsd", null);
        assertNotNull(input);
        assertTrue(input.getSystemId().endsWith("/InvoicesDoc-v2.0.2.xsd"), input.getSystemId());
        input.getByteStream().close();
    }

    /**
     * An input stream that records whether it was closed.
     */
    private static final class CloseTrackingInputStream extends ByteArrayInputStream {

        private boolean closed;

        CloseTrackingInputStream(byte[] content) {
            super(content);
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
