package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.InvoicePaymentMethod;
import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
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
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The registry of the myDATA root documents and the namespace rules that the
 * XML codec relies on.
 *
 * <p>Everything here is built explicitly from the published AADE v2.0.2
 * schemas: XML element names are never derived from Java class names, because
 * the two do not always agree (for example {@code IncomeClassificationsDoc}
 * writes the element {@code IncomeClassificationsDoc} inside the income
 * namespace).</p>
 */
final class DocumentRegistry {

    /** The package holding the response records, which declare no namespace. */
    private static final String RESPONSE_PACKAGE =
            "io.github.marinosagap.aade.mydata.model.response";

    /** The supported root document types, in registry order. */
    private static final List<Class<?>> ROOTS = List.of(
            InvoicesDoc.class,
            PaymentMethodsDoc.class,
            RequestedDoc.class,
            RequestedVatInfo.class,
            RequestedE3Info.class,
            RequestedBookInfo.class,
            ResponseDoc.class,
            IncomeClassificationsDoc.class,
            ExpensesClassificationsDoc.class);

    /** The descriptor of every supported root document. */
    private static final Map<Class<?>, DocumentDescriptor> DESCRIPTORS = buildDescriptors();

    /** The content namespace of the record types that are not in the invoice namespace. */
    private static final Map<Class<?>, String> CONTENT_NAMESPACES = buildContentNamespaces();

    /** The explicit body-namespace overrides, keyed by the parent record type. */
    private static final Map<Class<?>, Map<String, String>> BODY_NAMESPACE_OVERRIDES = Map.of(
            RequestedDoc.class, Map.of(
                    "incomeClassificationsDoc", XmlNamespaces.INVOICE,
                    "expensesClassificationsDoc", XmlNamespaces.INVOICE,
                    "paymentMethodsDoc", XmlNamespaces.INVOICE),
            RequestedBookInfo.class, Map.of(
                    "continuationToken", XmlNamespaces.REQUESTED_BOOK_INFO));

    private DocumentRegistry() {
    }

    /**
     * Returns the supported root document types, in registry order.
     *
     * @return an immutable list of root types
     */
    static List<Class<?>> roots() {
        return ROOTS;
    }

    /**
     * Returns the descriptor of a root document.
     *
     * @param type the root document type
     * @return the matching descriptor
     * @throws NullPointerException     if {@code type} is {@code null}
     * @throws IllegalArgumentException if {@code type} is not a supported root
     */
    static DocumentDescriptor descriptorFor(Class<?> type) {
        Objects.requireNonNull(type, "type");
        DocumentDescriptor descriptor = DESCRIPTORS.get(type);
        if (descriptor == null) {
            throw new IllegalArgumentException("Unsupported myDATA root: " + type.getName());
        }
        return descriptor;
    }

    /**
     * Returns the namespace of the schema type that declares the components of
     * the given record.
     *
     * @param recordType the model record type
     * @return the content namespace, {@link XmlNamespaces#NONE} for the
     *         response records
     * @throws NullPointerException if {@code recordType} is {@code null}
     */
    static String contentNamespace(Class<?> recordType) {
        Objects.requireNonNull(recordType, "recordType");
        if (RESPONSE_PACKAGE.equals(recordType.getPackageName())) {
            return XmlNamespaces.NONE;
        }
        return CONTENT_NAMESPACES.getOrDefault(recordType, XmlNamespaces.INVOICE);
    }

    /**
     * Returns the namespace to use for the body of a component that overrides
     * the namespace of its own record.
     *
     * <p>The three {@code RequestedDoc} wrappers hold records that live in
     * other namespaces, but their immediate child elements are in the invoice
     * namespace.</p>
     *
     * @param parentType    the record that declares the component
     * @param componentName the component name
     * @return the overriding namespace, or {@code null} when there is none
     * @throws NullPointerException if either argument is {@code null}
     */
    static String bodyNamespaceOverride(Class<?> parentType, String componentName) {
        Objects.requireNonNull(parentType, "parentType");
        Objects.requireNonNull(componentName, "componentName");
        Map<String, String> overrides = BODY_NAMESPACE_OVERRIDES.get(parentType);
        return overrides == null ? null : overrides.get(componentName);
    }

    private static Map<Class<?>, DocumentDescriptor> buildDescriptors() {
        Map<Class<?>, DocumentDescriptor> descriptors = new HashMap<>();
        descriptors.put(InvoicesDoc.class, new DocumentDescriptor(
                InvoicesDoc.class,
                "InvoicesDoc",
                XmlNamespaces.INVOICE,
                "InvoicesDoc-v2.0.2.xsd",
                Map.of(
                        XmlNamespaces.INCOME, "icls",
                        XmlNamespaces.EXPENSES, "ecls")));
        descriptors.put(PaymentMethodsDoc.class, new DocumentDescriptor(
                PaymentMethodsDoc.class,
                "PaymentMethodsDoc",
                XmlNamespaces.PAYMENT,
                "paymentMethods-v2.0.2.xsd",
                Map.of(XmlNamespaces.INVOICE, "inv")));
        descriptors.put(RequestedDoc.class, new DocumentDescriptor(
                RequestedDoc.class,
                "RequestedDoc",
                XmlNamespaces.INVOICE,
                "requestedInvoicesDoc-v2.0.2.xsd",
                Map.of(
                        XmlNamespaces.INCOME, "icls",
                        XmlNamespaces.EXPENSES, "ecls",
                        XmlNamespaces.PAYMENT, "pm")));
        descriptors.put(RequestedVatInfo.class, new DocumentDescriptor(
                RequestedVatInfo.class,
                "RequestedVatInfo",
                XmlNamespaces.INVOICE,
                "RequestVatInfoResponse-v2.0.2.xsd",
                Map.of()));
        descriptors.put(RequestedE3Info.class, new DocumentDescriptor(
                RequestedE3Info.class,
                "RequestedE3Info",
                XmlNamespaces.INVOICE,
                "RequestE3InfoResponse-v2.0.2.xsd",
                Map.of()));
        descriptors.put(RequestedBookInfo.class, new DocumentDescriptor(
                RequestedBookInfo.class,
                "RequestedBookInfo",
                XmlNamespaces.REQUESTED_BOOK_INFO,
                "requestedBookInfo-v1.0.xsd",
                Map.of()));
        descriptors.put(ResponseDoc.class, new DocumentDescriptor(
                ResponseDoc.class,
                "ResponseDoc",
                XmlNamespaces.NONE,
                "response-v2.0.2.xsd",
                Map.of()));
        descriptors.put(IncomeClassificationsDoc.class, new DocumentDescriptor(
                IncomeClassificationsDoc.class,
                "IncomeClassificationsDoc",
                XmlNamespaces.INCOME,
                "incomeClassification-v2.0.2.xsd",
                Map.of()));
        descriptors.put(ExpensesClassificationsDoc.class, new DocumentDescriptor(
                ExpensesClassificationsDoc.class,
                "ExpensesClassificationsDoc",
                XmlNamespaces.EXPENSES,
                "expensesClassification-v2.0.2.xsd",
                Map.of()));
        return Map.copyOf(descriptors);
    }

    private static Map<Class<?>, String> buildContentNamespaces() {
        Map<Class<?>, String> namespaces = new HashMap<>();
        namespaces.put(InvoicePaymentMethod.class, XmlNamespaces.PAYMENT);
        namespaces.put(PaymentMethodsDoc.class, XmlNamespaces.PAYMENT);
        namespaces.put(IncomeClassification.class, XmlNamespaces.INCOME);
        namespaces.put(InvoiceIncomeClassification.class, XmlNamespaces.INCOME);
        namespaces.put(InvoiceIncomeClassificationDetail.class, XmlNamespaces.INCOME);
        namespaces.put(IncomeClassificationsDoc.class, XmlNamespaces.INCOME);
        namespaces.put(ExpenseClassification.class, XmlNamespaces.EXPENSES);
        namespaces.put(InvoiceExpensesClassification.class, XmlNamespaces.EXPENSES);
        namespaces.put(InvoiceExpensesClassificationDetail.class, XmlNamespaces.EXPENSES);
        namespaces.put(ExpensesClassificationsDoc.class, XmlNamespaces.EXPENSES);
        namespaces.put(RequestedBookInfo.class, XmlNamespaces.REQUESTED_BOOK_INFO);
        namespaces.put(BookInfo.class, XmlNamespaces.REQUESTED_BOOK_INFO);
        return Map.copyOf(namespaces);
    }
}
