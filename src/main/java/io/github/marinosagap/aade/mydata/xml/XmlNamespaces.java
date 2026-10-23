package io.github.marinosagap.aade.mydata.xml;

/**
 * The XML namespaces used by the AADE myDATA v2.0.2 schemas.
 *
 * <p>These strings are taken verbatim from the {@code targetNamespace} of the
 * bundled XSD files. The invoice namespace uses {@code http} while the income,
 * expense and payment namespaces use {@code https}; that asymmetry is
 * intentional and matches the published schemas.</p>
 *
 * <p>{@link #NONE} is the empty namespace, used by the response documents which
 * declare no namespace at all.</p>
 */
final class XmlNamespaces {

    /** Core invoice, cancellation and request records. */
    static final String INVOICE = "http://www.aade.gr/myDATA/invoice/v1.0";

    /** Income-classification records. */
    static final String INCOME = "https://www.aade.gr/myDATA/incomeClassificaton/v1.0";

    /** Expense-classification records. */
    static final String EXPENSES = "https://www.aade.gr/myDATA/expensesClassificaton/v1.0";

    /** Payment-method records. */
    static final String PAYMENT = "https://www.aade.gr/myDATA/paymentMethod/v1.0";

    /** Income and expense summary-book records. */
    static final String REQUESTED_BOOK_INFO =
            "https://www.aade.gr/myDATA/requestedBookInfo/v1.0";

    /** No namespace, as used by the response documents. */
    static final String NONE = "";

    private XmlNamespaces() {
    }
}
