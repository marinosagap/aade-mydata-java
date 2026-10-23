package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import io.github.marinosagap.aade.mydata.model.PaymentMethodsDoc;
import io.github.marinosagap.aade.mydata.model.classification.ExpensesClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.request.RequestedBookInfo;
import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import io.github.marinosagap.aade.mydata.model.request.RequestedE3Info;
import io.github.marinosagap.aade.mydata.model.request.RequestedVatInfo;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.io.InputStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Checks the checked-in golden XML of all nine root documents.
 *
 * <p>A golden file must be byte-identical to the output of the writer, valid
 * against its bundled AADE schema, and survive a read-back without losing a
 * value or a decimal scale.</p>
 */
class GoldenDocumentTest {

    /**
     * One golden document and the root type it belongs to.
     *
     * @param file     the file name below {@code /xml/golden/}
     * @param document the model document
     * @param type     the root document type
     */
    record GoldenCase(String file, Object document, Class<?> type) {
    }

    /**
     * Returns the golden case of every supported root document.
     *
     * @return the nine cases
     */
    static Stream<GoldenCase> cases() {
        return Stream.of(
                new GoldenCase("invoices-doc.xml", XmlTestDocuments.fullInvoicesDoc(),
                        InvoicesDoc.class),
                new GoldenCase("payment-methods-doc.xml",
                        XmlTestDocuments.fullPaymentMethodsDoc(), PaymentMethodsDoc.class),
                new GoldenCase("requested-doc.xml", XmlTestDocuments.fullRequestedDoc(),
                        RequestedDoc.class),
                new GoldenCase("requested-vat-info.xml",
                        XmlTestDocuments.fullRequestedVatInfo(), RequestedVatInfo.class),
                new GoldenCase("requested-e3-info.xml",
                        XmlTestDocuments.fullRequestedE3Info(), RequestedE3Info.class),
                new GoldenCase("requested-book-info.xml",
                        XmlTestDocuments.fullRequestedBookInfo(), RequestedBookInfo.class),
                new GoldenCase("response-doc.xml", XmlTestDocuments.fullResponseDoc(),
                        ResponseDoc.class),
                new GoldenCase("income-classifications-doc.xml",
                        XmlTestDocuments.fullIncomeClassificationsDoc(),
                        IncomeClassificationsDoc.class),
                new GoldenCase("expenses-classifications-doc.xml",
                        XmlTestDocuments.fullExpensesClassificationsDoc(),
                        ExpensesClassificationsDoc.class));
    }

    /**
     * Writes a full fixture, compares it with its golden file, validates the
     * bytes and reads them back.
     *
     * @param testCase the golden case
     * @throws IOException if the golden file cannot be read
     */
    @ParameterizedTest
    @MethodSource("cases")
    void goldenDocumentIsByteStableAndRoundTrips(GoldenCase testCase) throws IOException {
        byte[] actual = MydataXml.toBytes(testCase.document());
        assertArrayEquals(readGolden(testCase.file()), actual, testCase.file());
        MydataXml.validate(testCase.type(), actual);
        assertEquals(testCase.document(), MydataXml.fromBytes(testCase.type(), actual),
                testCase.file() + " round-trip");
    }

    /**
     * Reads a golden file from the test classpath.
     *
     * @param file the file name below {@code /xml/golden/}
     * @return the file bytes
     * @throws IOException if the file cannot be read
     */
    private static byte[] readGolden(String file) throws IOException {
        try (InputStream in = GoldenDocumentTest.class
                .getResourceAsStream("/xml/golden/" + file)) {
            assertNotNull(in, "missing golden: " + file);
            return in.readAllBytes();
        }
    }
}
