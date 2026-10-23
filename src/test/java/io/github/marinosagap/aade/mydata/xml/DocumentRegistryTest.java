package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.CancelledInvoicesDoc;
import io.github.marinosagap.aade.mydata.model.InvoicePaymentMethod;
import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import io.github.marinosagap.aade.mydata.model.PaymentMethodDetail;
import io.github.marinosagap.aade.mydata.model.PaymentMethodsDoc;
import io.github.marinosagap.aade.mydata.model.classification.ExpenseClassification;
import io.github.marinosagap.aade.mydata.model.classification.ExpensesClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassification;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceExpensesClassification;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceExpensesClassificationDetail;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceIncomeClassification;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceIncomeClassificationDetail;
import io.github.marinosagap.aade.mydata.model.request.BookInfo;
import io.github.marinosagap.aade.mydata.model.request.RequestedBookInfo;
import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import io.github.marinosagap.aade.mydata.model.request.RequestedE3Info;
import io.github.marinosagap.aade.mydata.model.request.RequestedVatInfo;
import io.github.marinosagap.aade.mydata.model.response.AadeResponse;
import io.github.marinosagap.aade.mydata.model.response.ProviderInfo;
import io.github.marinosagap.aade.mydata.model.response.ReceptionEmails;
import io.github.marinosagap.aade.mydata.model.response.ReceptionProviders;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseError;
import io.github.marinosagap.aade.mydata.model.response.ResponseErrors;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DocumentRegistryTest {

    @Test
    void rootsAreTheNineSupportedDocumentsInOrder() {
        assertEquals(List.of(
                InvoicesDoc.class,
                PaymentMethodsDoc.class,
                RequestedDoc.class,
                RequestedVatInfo.class,
                RequestedE3Info.class,
                RequestedBookInfo.class,
                ResponseDoc.class,
                IncomeClassificationsDoc.class,
                ExpensesClassificationsDoc.class),
                DocumentRegistry.roots());
    }

    @Test
    void descriptorsPinElementNameNamespaceAndSchemaFile() {
        assertDescriptor(InvoicesDoc.class, "InvoicesDoc",
                XmlNamespaces.INVOICE, "InvoicesDoc-v2.0.2.xsd");
        assertDescriptor(PaymentMethodsDoc.class, "PaymentMethodsDoc",
                XmlNamespaces.PAYMENT, "paymentMethods-v2.0.2.xsd");
        assertDescriptor(RequestedDoc.class, "RequestedDoc",
                XmlNamespaces.INVOICE, "requestedInvoicesDoc-v2.0.2.xsd");
        assertDescriptor(RequestedVatInfo.class, "RequestedVatInfo",
                XmlNamespaces.INVOICE, "RequestVatInfoResponse-v2.0.2.xsd");
        assertDescriptor(RequestedE3Info.class, "RequestedE3Info",
                XmlNamespaces.INVOICE, "RequestE3InfoResponse-v2.0.2.xsd");
        assertDescriptor(RequestedBookInfo.class, "RequestedBookInfo",
                XmlNamespaces.REQUESTED_BOOK_INFO, "requestedBookInfo-v1.0.xsd");
        assertDescriptor(ResponseDoc.class, "ResponseDoc",
                XmlNamespaces.NONE, "response-v2.0.2.xsd");
        assertDescriptor(IncomeClassificationsDoc.class, "IncomeClassificationsDoc",
                XmlNamespaces.INCOME, "incomeClassification-v2.0.2.xsd");
        assertDescriptor(ExpensesClassificationsDoc.class, "ExpensesClassificationsDoc",
                XmlNamespaces.EXPENSES, "expensesClassification-v2.0.2.xsd");
    }

    @Test
    void unsupportedRootIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> DocumentRegistry.descriptorFor(CancelledInvoicesDoc.class));
    }

    @Test
    void nullRootIsRejected() {
        assertThrows(NullPointerException.class,
                () -> DocumentRegistry.descriptorFor(null));
    }

    @Test
    void paymentRecordsUseThePaymentNamespace() {
        assertEquals(XmlNamespaces.PAYMENT,
                DocumentRegistry.contentNamespace(InvoicePaymentMethod.class));
        assertEquals(XmlNamespaces.PAYMENT,
                DocumentRegistry.contentNamespace(PaymentMethodsDoc.class));
    }

    @Test
    void incomeClassificationRecordsUseTheIncomeNamespace() {
        assertEquals(XmlNamespaces.INCOME,
                DocumentRegistry.contentNamespace(IncomeClassification.class));
        assertEquals(XmlNamespaces.INCOME,
                DocumentRegistry.contentNamespace(InvoiceIncomeClassification.class));
        assertEquals(XmlNamespaces.INCOME,
                DocumentRegistry.contentNamespace(InvoiceIncomeClassificationDetail.class));
        assertEquals(XmlNamespaces.INCOME,
                DocumentRegistry.contentNamespace(IncomeClassificationsDoc.class));
    }

    @Test
    void expenseClassificationRecordsUseTheExpensesNamespace() {
        assertEquals(XmlNamespaces.EXPENSES,
                DocumentRegistry.contentNamespace(ExpenseClassification.class));
        assertEquals(XmlNamespaces.EXPENSES,
                DocumentRegistry.contentNamespace(InvoiceExpensesClassification.class));
        assertEquals(XmlNamespaces.EXPENSES,
                DocumentRegistry.contentNamespace(InvoiceExpensesClassificationDetail.class));
        assertEquals(XmlNamespaces.EXPENSES,
                DocumentRegistry.contentNamespace(ExpensesClassificationsDoc.class));
    }

    @Test
    void bookRecordsUseTheBookNamespace() {
        assertEquals(XmlNamespaces.REQUESTED_BOOK_INFO,
                DocumentRegistry.contentNamespace(RequestedBookInfo.class));
        assertEquals(XmlNamespaces.REQUESTED_BOOK_INFO,
                DocumentRegistry.contentNamespace(BookInfo.class));
    }

    @Test
    void responseRecordsUseNoNamespace() {
        for (Class<?> type : List.of(
                ResponseDoc.class,
                AadeResponse.class,
                ProviderInfo.class,
                ReceptionEmails.class,
                ReceptionProviders.class,
                ResponseError.class,
                ResponseErrors.class)) {
            assertEquals(XmlNamespaces.NONE, DocumentRegistry.contentNamespace(type), type.getName());
        }
    }

    @Test
    void coreInvoiceRecordsUseTheInvoiceNamespace() {
        assertEquals(XmlNamespaces.INVOICE,
                DocumentRegistry.contentNamespace(PaymentMethodDetail.class));
        assertEquals(XmlNamespaces.INVOICE,
                DocumentRegistry.contentNamespace(InvoicesDoc.class));
        assertEquals(XmlNamespaces.INVOICE,
                DocumentRegistry.contentNamespace(RequestedDoc.class));
    }

    @Test
    void requestedDocComponentsOverrideTheBodyNamespace() {
        assertEquals(XmlNamespaces.INVOICE,
                DocumentRegistry.bodyNamespaceOverride(RequestedDoc.class, "incomeClassificationsDoc"));
        assertEquals(XmlNamespaces.INVOICE,
                DocumentRegistry.bodyNamespaceOverride(RequestedDoc.class, "expensesClassificationsDoc"));
        assertEquals(XmlNamespaces.INVOICE,
                DocumentRegistry.bodyNamespaceOverride(RequestedDoc.class, "paymentMethodsDoc"));
    }

    @Test
    void requestedBookInfoContinuationTokenOverridesTheBodyNamespace() {
        assertEquals(XmlNamespaces.REQUESTED_BOOK_INFO,
                DocumentRegistry.bodyNamespaceOverride(
                        RequestedBookInfo.class, "continuationToken"));
    }

    @Test
    void noOverrideOutsideTheRequestedDocWrappers() {
        assertNull(DocumentRegistry.bodyNamespaceOverride(InvoicesDoc.class, "incomeClassification"));
        assertNull(DocumentRegistry.bodyNamespaceOverride(RequestedDoc.class, "invoicesDoc"));
        assertNull(DocumentRegistry.bodyNamespaceOverride(
                RequestedBookInfo.class, "bookInfo"));
    }

    @Test
    void prefixMapsDeclareOnlyTheNamespacesTheRootCanUse() {
        assertEquals(Map.of(
                        XmlNamespaces.INCOME, "icls",
                        XmlNamespaces.EXPENSES, "ecls"),
                DocumentRegistry.descriptorFor(InvoicesDoc.class).prefixByNamespace());
        assertEquals(Map.of(XmlNamespaces.INVOICE, "inv"),
                DocumentRegistry.descriptorFor(PaymentMethodsDoc.class).prefixByNamespace());
        assertEquals(Map.of(
                        XmlNamespaces.INCOME, "icls",
                        XmlNamespaces.EXPENSES, "ecls",
                        XmlNamespaces.PAYMENT, "pm"),
                DocumentRegistry.descriptorFor(RequestedDoc.class).prefixByNamespace());
    }

    @Test
    void otherRootsDeclareNoPrefixes() {
        for (Class<?> type : List.of(
                RequestedVatInfo.class,
                RequestedE3Info.class,
                RequestedBookInfo.class,
                ResponseDoc.class,
                IncomeClassificationsDoc.class,
                ExpensesClassificationsDoc.class)) {
            assertEquals(Map.of(),
                    DocumentRegistry.descriptorFor(type).prefixByNamespace(), type.getName());
        }
    }

    private static void assertDescriptor(Class<?> type, String elementName,
                                        String namespace, String schemaFile) {
        DocumentDescriptor descriptor = DocumentRegistry.descriptorFor(type);
        assertEquals(type, descriptor.type());
        assertEquals(elementName, descriptor.elementName());
        assertEquals(namespace, descriptor.namespace());
        assertEquals(schemaFile, descriptor.schemaFile());
    }
}
