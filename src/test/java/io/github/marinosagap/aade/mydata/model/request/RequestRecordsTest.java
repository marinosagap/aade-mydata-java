package io.github.marinosagap.aade.mydata.model.request;

import io.github.marinosagap.aade.mydata.testing.RecordComponents;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RequestRecordsTest {

    @Test
    void continuationTokenMatchesXsd() {
        RecordComponents.assertNames(ContinuationToken.class, "nextPartitionKey", "nextRowKey");
    }

    @Test
    void requestedDocReusesDocumentWrappers() {
        RecordComponents.assertNames(RequestedDoc.class,
                "continuationToken", "invoicesDoc", "cancelledInvoicesDoc",
                "incomeClassificationsDoc", "expensesClassificationsDoc", "paymentMethodsDoc");
    }

    @Test
    void requestedVatInfoMatchesXsd() {
        RecordComponents.assertNames(RequestedVatInfo.class, "continuationToken", "VatInfo");
        assertNull(new RequestedVatInfo(null, null).VatInfo());
    }

    @Test
    void requestedE3InfoMatchesXsd() {
        RecordComponents.assertNames(RequestedE3Info.class, "continuationToken", "E3Info");
        RecordComponents.assertNames(InvoiceE3Detail.class,
                "V_Afm", "V_Mark", "vBook", "IsCancelled", "IssueDate",
                "V_Class_Category", "V_Class_Type", "V_Class_Value");
        assertNull(new RequestedE3Info(null, null).E3Info());
    }

    @Test
    void invoiceVatDetailMatchesXsd() {
        RecordComponents.assertNames(InvoiceVatDetail.class,
                "Mark", "IsCancelled", "IssueDate",
                "Vat301", "Vat302", "Vat303", "Vat304", "Vat305", "Vat306",
                "Vat331", "Vat332", "Vat333", "Vat334", "Vat335", "Vat336",
                "Vat361", "Vat362", "Vat363", "Vat364", "Vat365", "Vat366",
                "Vat381", "Vat382", "Vat383", "Vat384", "Vat385", "Vat386",
                "Vat342", "Vat345", "Vat348", "Vat349", "Vat310",
                "Vat402", "Vat407", "Vat411", "Vat423", "Vat422",
                "VatUnclassified361", "VatUnclassified381");
        assertEquals(39, InvoiceVatDetail.class.getRecordComponents().length);
    }
}
