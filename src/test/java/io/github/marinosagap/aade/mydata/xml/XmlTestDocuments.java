package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.AadeBookInvoice;
import io.github.marinosagap.aade.mydata.model.Address;
import io.github.marinosagap.aade.mydata.model.CancelledInvoice;
import io.github.marinosagap.aade.mydata.model.CancelledInvoicesDoc;
import io.github.marinosagap.aade.mydata.model.CorrelatedEntity;
import io.github.marinosagap.aade.mydata.model.Counterpart;
import io.github.marinosagap.aade.mydata.model.ECRToken;
import io.github.marinosagap.aade.mydata.model.InvoiceDetails;
import io.github.marinosagap.aade.mydata.model.InvoiceHeader;
import io.github.marinosagap.aade.mydata.model.InvoicePaymentMethod;
import io.github.marinosagap.aade.mydata.model.InvoiceSummary;
import io.github.marinosagap.aade.mydata.model.InvoicesDoc;
import io.github.marinosagap.aade.mydata.model.Issuer;
import io.github.marinosagap.aade.mydata.model.OtherDeliveryNoteHeader;
import io.github.marinosagap.aade.mydata.model.Party;
import io.github.marinosagap.aade.mydata.model.PaymentMethodDetail;
import io.github.marinosagap.aade.mydata.model.PaymentMethods;
import io.github.marinosagap.aade.mydata.model.PaymentMethodsDoc;
import io.github.marinosagap.aade.mydata.model.ProvidersSignature;
import io.github.marinosagap.aade.mydata.model.Ship;
import io.github.marinosagap.aade.mydata.model.TaxesTotals;
import io.github.marinosagap.aade.mydata.model.TaxTotals;
import io.github.marinosagap.aade.mydata.model.classification.ExpenseClassification;
import io.github.marinosagap.aade.mydata.model.classification.ExpensesClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassification;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassificationsDoc;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceExpensesClassification;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceExpensesClassificationDetail;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceIncomeClassification;
import io.github.marinosagap.aade.mydata.model.classification.InvoiceIncomeClassificationDetail;
import io.github.marinosagap.aade.mydata.model.enums.CountryCode;
import io.github.marinosagap.aade.mydata.model.enums.CurrencyCode;
import io.github.marinosagap.aade.mydata.model.enums.EntityType;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.FeesPercentCategory;
import io.github.marinosagap.aade.mydata.model.enums.FuelCode;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceDetailType;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceVariationType;
import io.github.marinosagap.aade.mydata.model.enums.MovePurpose;
import io.github.marinosagap.aade.mydata.model.enums.OtherTaxesPercentCategory;
import io.github.marinosagap.aade.mydata.model.enums.PaymentMethodType;
import io.github.marinosagap.aade.mydata.model.enums.ReceivingNotePurpose;
import io.github.marinosagap.aade.mydata.model.enums.RecType;
import io.github.marinosagap.aade.mydata.model.enums.ReverseDeliveryNotePurpose;
import io.github.marinosagap.aade.mydata.model.enums.SpecialInvoiceCategory;
import io.github.marinosagap.aade.mydata.model.enums.StampDutyPercentCategory;
import io.github.marinosagap.aade.mydata.model.enums.TaxType;
import io.github.marinosagap.aade.mydata.model.enums.TransmissionFailure;
import io.github.marinosagap.aade.mydata.model.enums.UnitMeasurement;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import io.github.marinosagap.aade.mydata.model.enums.VatExemptionCategory;
import io.github.marinosagap.aade.mydata.model.enums.WithheldPercentCategory;
import io.github.marinosagap.aade.mydata.model.request.BookInfo;
import io.github.marinosagap.aade.mydata.model.request.ContinuationToken;
import io.github.marinosagap.aade.mydata.model.request.InvoiceE3Detail;
import io.github.marinosagap.aade.mydata.model.request.InvoiceVatDetail;
import io.github.marinosagap.aade.mydata.model.request.RequestedBookInfo;
import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import io.github.marinosagap.aade.mydata.model.request.RequestedE3Info;
import io.github.marinosagap.aade.mydata.model.request.RequestedVatInfo;
import io.github.marinosagap.aade.mydata.model.response.AadeResponse;
import io.github.marinosagap.aade.mydata.model.response.ProviderInfo;
import io.github.marinosagap.aade.mydata.model.response.ReceptionEmails;
import io.github.marinosagap.aade.mydata.model.response.ReceptionProviders;
import io.github.marinosagap.aade.mydata.model.response.ResponseDoc;
import io.github.marinosagap.aade.mydata.model.response.ResponseStatusCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Model fixtures shared by the XML codec tests.
 *
 * <p>Each fixture carries the fields its scenario needs. The minimal fixtures
 * are valid and leave optional fields {@code null} so that they are omitted
 * from the XML, the deliberately invalid fixtures exercise the failure paths,
 * and the full fixtures populate the in-scope model to provide the byte-stable
 * sources of the golden documents.</p>
 */
final class XmlTestDocuments {

    private XmlTestDocuments() {
    }

    static Address address(String city) {
        return new Address("Ermou", "1", "10563", city);
    }

    static Issuer issuer() {
        return new Issuer("123456789", CountryCode.GR, 0, "Πωλητής",
                address("Αθήνα"), null, null, null);
    }

    static Counterpart counterpart() {
        return new Counterpart("987654321", CountryCode.GR, 0, "Πελάτης",
                address("Θεσσαλονίκη"), null, null, null);
    }

    static InvoiceHeader minimalHeader() {
        return new InvoiceHeader("A", "1", LocalDate.of(2026, 10, 19), InvoiceType.SALE_INVOICE,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null);
    }

    static InvoiceDetails minimalLine() {
        return line(1);
    }

    /**
     * Returns an invoice line with the given line number.
     *
     * @param lineNumber the line number
     * @return the line
     */
    static InvoiceDetails line(int lineNumber) {
        return new InvoiceDetails(lineNumber, null, null, null, "Υπηρεσία", null, BigDecimal.ONE,
                null, null, new BigDecimal("100.00"), VatCategory.STANDARD_24,
                new BigDecimal("24.00"), null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null);
    }

    static InvoiceSummary minimalSummary() {
        return new InvoiceSummary(new BigDecimal("100.00"), new BigDecimal("24.00"),
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, new BigDecimal("124.00"), null, null);
    }

    static AadeBookInvoice minimalInvoice() {
        return new AadeBookInvoice(null, null, null, null, null, issuer(), counterpart(),
                minimalHeader(), null, List.of(minimalLine()), null, minimalSummary(), null, null);
    }

    static InvoicesDoc minimalInvoicesDoc() {
        return new InvoicesDoc(List.of(minimalInvoice()));
    }

    /**
     * Returns a header whose required invoice type is absent.
     *
     * <p>The document that carries this header is schema-invalid on purpose:
     * it is used to exercise the validation failure path.</p>
     *
     * @return the header
     */
    static InvoiceHeader headerWithoutInvoiceType() {
        return new InvoiceHeader("A", "1", LocalDate.of(2026, 10, 19), null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null);
    }

    /**
     * Returns a document whose header omits the required invoice type.
     *
     * @return the schema-invalid document
     */
    static InvoicesDoc invoicesDocWithoutInvoiceType() {
        return invoicesDocWith(headerWithoutInvoiceType());
    }

    /**
     * Returns a header whose series is absent.
     *
     * @return the header
     */
    static InvoiceHeader headerWithoutSeries() {
        return new InvoiceHeader(null, "1", LocalDate.of(2026, 10, 19), InvoiceType.SALE_INVOICE,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null);
    }

    /**
     * Returns a header whose series is an empty string.
     *
     * @return the header
     */
    static InvoiceHeader headerWithEmptySeries() {
        return new InvoiceHeader("", "1", LocalDate.of(2026, 10, 19), InvoiceType.SALE_INVOICE,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null);
    }

    /**
     * Returns a header carrying a date, a time and two booleans.
     *
     * @return the header
     */
    static InvoiceHeader headerWithTimestamps() {
        return new InvoiceHeader("A", "1", LocalDate.of(2026, 10, 19), InvoiceType.SALE_INVOICE,
                true, null, null, null, false, LocalDate.of(2026, 10, 20), LocalTime.of(10, 15),
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null);
    }

    /**
     * Returns an invoice line whose amounts have a scale of two.
     *
     * @return the line
     */
    static InvoiceDetails lineWithDecimalScale() {
        return new InvoiceDetails(1, null, null, null, "Υπηρεσία", null, new BigDecimal("0.10"),
                null, null, new BigDecimal("0.10"), VatCategory.STANDARD_24,
                new BigDecimal("24.00"), null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null);
    }

    /**
     * Returns a document whose invoice line carries a scale of two.
     *
     * @return the document
     */
    static InvoicesDoc invoicesDocWithDecimalScale() {
        AadeBookInvoice invoice = new AadeBookInvoice(null, null, null, null, null, issuer(),
                counterpart(), minimalHeader(), null, List.of(lineWithDecimalScale()), null,
                minimalSummary(), null, null);
        return new InvoicesDoc(List.of(invoice));
    }

    /**
     * Returns a header with two correlated invoice marks.
     *
     * @return the header
     */
    static InvoiceHeader headerWithCorrelatedInvoices() {
        return new InvoiceHeader("A", "1", LocalDate.of(2026, 10, 19), InvoiceType.SALE_INVOICE,
                null, null, null, List.of(100L, 200L),
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null);
    }

    /**
     * Returns a document whose invoice has two invoice lines.
     *
     * @return the document
     */
    static InvoicesDoc invoicesDocWithTwoLines() {
        AadeBookInvoice invoice = new AadeBookInvoice(null, null, null, null, null, issuer(),
                counterpart(), minimalHeader(), null, List.of(line(1), line(2)), null,
                minimalSummary(), null, null);
        return new InvoicesDoc(List.of(invoice));
    }

    /**
     * Returns a document whose invoice carries the given header.
     *
     * @param header the invoice header
     * @return the document
     */
    static InvoicesDoc invoicesDocWith(InvoiceHeader header) {
        AadeBookInvoice invoice = new AadeBookInvoice(null, null, null, null, null, issuer(),
                counterpart(), header, null, List.of(minimalLine()), null, minimalSummary(),
                null, null);
        return new InvoicesDoc(List.of(invoice));
    }

    /**
     * Returns a header carrying one correlated entity whose party data is the
     * given party.
     *
     * <p>The AADE schema uses the same type for every party and carries no
     * discriminator, so a counterpart placed in this slot cannot be told
     * apart from an issuer when the document is read back.</p>
     *
     * @param entityData the party data of the correlated entity
     * @return the header
     */
    static InvoiceHeader headerWithCorrelatedEntity(Party entityData) {
        return new InvoiceHeader("A", "1", LocalDate.of(2026, 10, 19), InvoiceType.SALE_INVOICE,
                null, null, null, null,
                null, null, null, null,
                null, null, null, null,
                List.of(new CorrelatedEntity(EntityType.OTHER_CORRELATED_ENTITIES, entityData)),
                null, null, null, null, null,
                null, null, null, null, null,
                null, null, null, null);
    }

    /**
     * Returns a document whose invoice header carries a correlated entity
     * whose party data is an issuer.
     *
     * @return the document
     */
    static InvoicesDoc invoicesDocWithCorrelatedEntity() {
        return invoicesDocWith(headerWithCorrelatedEntity(issuer()));
    }

    /**
     * Returns a document whose invoice header carries a correlated entity
     * whose party data is a counterpart.
     *
     * @return the document
     */
    static InvoicesDoc invoicesDocWithCorrelatedCounterpart() {
        return invoicesDocWith(headerWithCorrelatedEntity(counterpart()));
    }

    /**
     * Returns one income classification row.
     *
     * @return the classification
     */
    static IncomeClassification incomeClassification() {
        return new IncomeClassification(IncomeClassificationType.E3_561_001,
                IncomeClassificationCategory.CATEGORY_1_1, new BigDecimal("100.00"), 1);
    }

    /**
     * Returns one expense classification row.
     *
     * @return the classification
     */
    static ExpenseClassification expenseClassification() {
        return new ExpenseClassification(ExpenseClassificationType.E3_101,
                ExpenseClassificationCategory.CATEGORY_2_1, new BigDecimal("50.00"),
                new BigDecimal("12.00"), VatCategory.STANDARD_24, null, 1);
    }

    /**
     * Returns a document whose invoice line carries income and expense classifications.
     *
     * @return the document
     */
    static InvoicesDoc invoicesDocWithClassifications() {
        InvoiceDetails line = new InvoiceDetails(1, null, null, null, "Υπηρεσία", null,
                BigDecimal.ONE, null, null, new BigDecimal("100.00"), VatCategory.STANDARD_24,
                new BigDecimal("24.00"), null, null, null, null, null,
                null, null, null, null, null,
                null, null, null,
                List.of(incomeClassification()), List.of(expenseClassification()),
                null, null, null, null, null,
                null);
        AadeBookInvoice invoice = new AadeBookInvoice(null, null, null, null, null, issuer(),
                counterpart(), minimalHeader(), null, List.of(line), null, minimalSummary(),
                null, null);
        return new InvoicesDoc(List.of(invoice));
    }

    /**
     * Returns one payment entry with a provider signature and an ECR token.
     *
     * <p>The values respect the schema limits: the provider and ECR signing
     * authors are at most 20 and 15 characters long, and the ECR session
     * number is exactly 6 characters long.</p>
     *
     * @return the payment entry
     */
    static PaymentMethodDetail paymentMethodDetail() {
        return new PaymentMethodDetail(PaymentMethodType.CASH, new BigDecimal("100.00"),
                "Πληρωμή στα ταμεία", null, "transaction-1", "terminal-1",
                new ProvidersSignature("Σύνταξη", "Signature", "reference-1"),
                new ECRToken("Σύνταξη", "sess01"));
    }

    /**
     * Returns a document whose invoice carries a payment entry.
     *
     * @return the document
     */
    static InvoicesDoc invoicesDocWithPaymentMethodDetail() {
        AadeBookInvoice invoice = new AadeBookInvoice(null, null, null, null, null, issuer(),
                counterpart(), minimalHeader(), new PaymentMethods(List.of(paymentMethodDetail())),
                List.of(minimalLine()), null, minimalSummary(), null, null);
        return new InvoicesDoc(List.of(invoice));
    }

    /**
     * Returns a payment methods document with one invoice and one payment entry.
     *
     * @return the document
     */
    static PaymentMethodsDoc paymentMethodsDocWithDetails() {
        InvoicePaymentMethod paymentMethod = new InvoicePaymentMethod(100L, null, "123456789",
                List.of(paymentMethodDetail()));
        return new PaymentMethodsDoc(List.of(paymentMethod));
    }

    /**
     * Returns an income classifications document with one classification.
     *
     * @return the document
     */
    static IncomeClassificationsDoc incomeClassificationsDoc() {
        InvoiceIncomeClassificationDetail detail = new InvoiceIncomeClassificationDetail(1,
                List.of(incomeClassification()));
        InvoiceIncomeClassification classification = new InvoiceIncomeClassification(100L, null,
                "123456789", null, List.of(detail));
        return new IncomeClassificationsDoc(List.of(classification));
    }

    /**
     * Returns an expense classifications document with one classification.
     *
     * @return the document
     */
    static ExpensesClassificationsDoc expensesClassificationsDoc() {
        InvoiceExpensesClassificationDetail detail = new InvoiceExpensesClassificationDetail(1,
                List.of(expenseClassification()));
        InvoiceExpensesClassification classification = new InvoiceExpensesClassification(100L, null,
                "123456789", null, List.of(detail), 1);
        return new ExpensesClassificationsDoc(List.of(classification));
    }

    /**
     * Returns a requested document carrying all three embedded documents.
     *
     * @return the document
     */
    static RequestedDoc requestedDocWithAllWrappers() {
        return new RequestedDoc(null, null, null, incomeClassificationsDoc(),
                expensesClassificationsDoc(), paymentMethodsDocWithDetails());
    }

    /**
     * Returns a response document with one successful response.
     *
     * @return the document
     */
    static ResponseDoc responseDocWithResponse() {
        AadeResponse response = new AadeResponse(1, "uid-1", 100L, null, null, null, "auth-1",
                null, null, "https://example.org/qr", null, ResponseStatusCode.SUCCESS);
        return new ResponseDoc(List.of(response));
    }

    /**
     * Returns an E3 information document with one row.
     *
     * @return the document
     */
    static RequestedE3Info requestedE3InfoWithDateTime() {
        InvoiceE3Detail detail = new InvoiceE3Detail("123456789", "100", "book-1", false,
                LocalDateTime.of(2026, 10, 19, 10, 15), "category", "type",
                new BigDecimal("100.00"));
        return new RequestedE3Info(null, List.of(detail));
    }

    /**
     * Returns a payment methods document with one invoice and one payment entry.
     *
     * @return the document
     */
    static PaymentMethodsDoc minimalPaymentMethodsDoc() {
        return paymentMethodsDocWithDetails();
    }

    /**
     * Returns a requested document carrying every nested document it supports.
     *
     * <p>The nested invoices, cancellations, income classifications, expense
     * classifications and payment methods exercise the namespace overrides of
     * the {@code RequestedDoc} schema.</p>
     *
     * @return the document
     */
    static RequestedDoc minimalRequestedDoc() {
        CancelledInvoicesDoc cancelledInvoices = new CancelledInvoicesDoc(List.of(
                new CancelledInvoice(100L, 200L, LocalDate.of(2026, 10, 20))));
        return new RequestedDoc(null, minimalInvoicesDoc(), cancelledInvoices,
                incomeClassificationsDoc(), expensesClassificationsDoc(),
                paymentMethodsDocWithDetails());
    }

    /**
     * Returns a VAT information document with one row.
     *
     * <p>Only the issue date is required, so every VAT cell stays absent.</p>
     *
     * @return the document
     */
    static RequestedVatInfo minimalRequestedVatInfo() {
        InvoiceVatDetail detail = new InvoiceVatDetail(null, null,
                LocalDateTime.of(2026, 10, 19, 10, 15),
                null, null, null, null, null, null,
                null, null, null, null, null, null,
                null, null, null, null, null, null,
                null, null, null, null, null, null,
                null, null, null, null, null, null,
                null, null, null, null, null, null);
        return new RequestedVatInfo(null, List.of(detail));
    }

    /**
     * Returns an E3 information document with one row.
     *
     * <p>Only the issue date is required, so every E3 cell stays absent.</p>
     *
     * @return the document
     */
    static RequestedE3Info minimalRequestedE3Info() {
        InvoiceE3Detail detail = new InvoiceE3Detail(null, null, null, null,
                LocalDateTime.of(2026, 10, 19, 10, 15), null, null, null);
        return new RequestedE3Info(null, List.of(detail));
    }

    /**
     * Returns a summary-book response with one row.
     *
     * @return the document
     */
    static RequestedBookInfo minimalRequestedBookInfo() {
        BookInfo row = new BookInfo(
                "123456789", "19/10/2026", "11.1", true, "1",
                new BigDecimal("100.00"), new BigDecimal("24.00"),
                new BigDecimal("1.00"), new BigDecimal("2.00"),
                new BigDecimal("3.00"), new BigDecimal("4.00"),
                new BigDecimal("5.00"), new BigDecimal("6.00"),
                new BigDecimal("124.00"), 2, "100", "200");
        return new RequestedBookInfo(null, List.of(row));
    }

    /**
     * Returns a response document with one successful response.
     *
     * <p>Only the XSD success branch is set: an invoice mark without errors.</p>
     *
     * @return the document
     */
    static ResponseDoc minimalResponseDoc() {
        AadeResponse response = new AadeResponse(1, null, 100L, null, null, null, null,
                null, null, null, null, ResponseStatusCode.SUCCESS);
        return new ResponseDoc(List.of(response));
    }

    /**
     * Returns an income classifications document with one classification.
     *
     * @return the document
     */
    static IncomeClassificationsDoc minimalIncomeClassificationsDoc() {
        return incomeClassificationsDoc();
    }

    /**
     * Returns an expense classifications document with one classification.
     *
     * @return the document
     */
    static ExpensesClassificationsDoc minimalExpensesClassificationsDoc() {
        return expensesClassificationsDoc();
    }

    /**
     * Returns an invoices document that exercises the in-scope invoice model
     * in depth.
     *
     * <p>The document carries all identifiers of the stored invoice, a header
     * with all 31 components, two lines with repeated scalar lists and
     * classifications, two payment entries, two tax-total rows and every
     * summary amount. It is the byte-stable source of
     * {@code invoices-doc.xml}.</p>
     *
     * @return the document
     */
    static InvoicesDoc fullInvoicesDoc() {
        AadeBookInvoice invoice = new AadeBookInvoice(
                "UID-2026-0001",
                4000000000001L,
                4000000000002L,
                "authcode-0001",
                TransmissionFailure.MYDATA_CONNECTION_FAILURE,
                fullIssuer(),
                fullCounterpart(),
                fullInvoiceHeader(),
                new PaymentMethods(List.of(posPayment(), cashPayment())),
                List.of(fullFirstLine(), fullSecondLine()),
                new TaxesTotals(List.of(
                        new TaxTotals(TaxType.WITHHELD_TAX, 1, new BigDecimal("100.00"),
                                new BigDecimal("0.10"), 1),
                        new TaxTotals(TaxType.OTHER_TAX, 17, new BigDecimal("100.00"),
                                new BigDecimal("0.40"), 2))),
                fullSummary(),
                "https://example.gr/qr/UID-2026-0001",
                "https://example.gr/invoice/UID-2026-0001.pdf");
        return new InvoicesDoc(List.of(invoice));
    }

    /**
     * Returns a payment-methods document with one invoice and two payment
     * entries.
     *
     * <p>The document is the byte-stable source of
     * {@code payment-methods-doc.xml}.</p>
     *
     * @return the document
     */
    static PaymentMethodsDoc fullPaymentMethodsDoc() {
        InvoicePaymentMethod paymentMethod = new InvoicePaymentMethod(4000000000001L,
                4000000000003L, "123456789", List.of(posPayment(), cashPayment()));
        return new PaymentMethodsDoc(List.of(paymentMethod));
    }

    /**
     * Returns a requested document carrying every nested document it supports.
     *
     * <p>The income and expense classifications use the detail-list branch of
     * the schema choice, and the expense classification also sets
     * {@code classificationPostMode}. The document is the byte-stable source
     * of {@code requested-doc.xml}.</p>
     *
     * @return the document
     */
    static RequestedDoc fullRequestedDoc() {
        CancelledInvoicesDoc cancelledInvoices = new CancelledInvoicesDoc(List.of(
                new CancelledInvoice(4000000000001L, 4000000000002L,
                        LocalDate.of(2026, 10, 20)),
                new CancelledInvoice(4000000000003L, 4000000000004L,
                        LocalDate.of(2026, 10, 21))));
        return new RequestedDoc(new ContinuationToken("partition-1", "row-1"),
                fullInvoicesDoc(), cancelledInvoices, fullIncomeClassificationsDoc(),
                fullExpensesClassificationsDoc(), fullPaymentMethodsDoc());
    }

    /**
     * Returns a VAT information document in which every VAT cell is set.
     *
     * <p>The document is the byte-stable source of
     * {@code requested-vat-info.xml}.</p>
     *
     * @return the document
     */
    static RequestedVatInfo fullRequestedVatInfo() {
        InvoiceVatDetail detail = new InvoiceVatDetail(
                "4000000000001",
                false,
                LocalDateTime.of(2026, 10, 19, 10, 15, 30),
                new BigDecimal("100.00"),
                new BigDecimal("200.00"),
                new BigDecimal("300.00"),
                new BigDecimal("400.00"),
                new BigDecimal("500.00"),
                new BigDecimal("600.00"),
                new BigDecimal("700.00"),
                new BigDecimal("800.00"),
                new BigDecimal("900.00"),
                new BigDecimal("1000.00"),
                new BigDecimal("1100.00"),
                new BigDecimal("1200.00"),
                new BigDecimal("1300.00"),
                new BigDecimal("1400.00"),
                new BigDecimal("1500.00"),
                new BigDecimal("1600.00"),
                new BigDecimal("1700.00"),
                new BigDecimal("1800.00"),
                new BigDecimal("1900.00"),
                new BigDecimal("2000.00"),
                new BigDecimal("2100.00"),
                new BigDecimal("2200.00"),
                new BigDecimal("2300.00"),
                new BigDecimal("2400.00"),
                new BigDecimal("2500.00"),
                new BigDecimal("2600.00"),
                new BigDecimal("2700.00"),
                new BigDecimal("2800.00"),
                new BigDecimal("24.000"),
                new BigDecimal("3000.00"),
                new BigDecimal("3100.00"),
                new BigDecimal("3200.00"),
                new BigDecimal("3300.00"),
                new BigDecimal("3400.00"),
                new BigDecimal("3500.00"),
                new BigDecimal("3600.00"));
        return new RequestedVatInfo(new ContinuationToken("partition-vat", "row-vat"),
                List.of(detail));
    }

    /**
     * Returns an E3 information document in which every component is set.
     *
     * <p>The document is the byte-stable source of
     * {@code requested-e3-info.xml}.</p>
     *
     * @return the document
     */
    static RequestedE3Info fullRequestedE3Info() {
        InvoiceE3Detail detail = new InvoiceE3Detail("123456789", "4000000000001", "book-1",
                false, LocalDateTime.of(2026, 10, 19, 10, 15, 30), "category1_3",
                "E3_561_003", new BigDecimal("100.00"));
        return new RequestedE3Info(new ContinuationToken("partition-e3", "row-e3"),
                List.of(detail));
    }

    /**
     * Returns a summary-book document in which every component is set.
     *
     * <p>The document is the byte-stable source of
     * {@code requested-book-info.xml}.</p>
     *
     * @return the document
     */
    static RequestedBookInfo fullRequestedBookInfo() {
        BookInfo row = new BookInfo(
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
                "4000000000001",
                "4000000000002");
        return new RequestedBookInfo(
                new ContinuationToken("partition-book", "row-book"),
                List.of(row));
    }

    /**
     * Returns a response document using the success branch with every field
     * set.
     *
     * <p>{@code errors} stays {@code null} because the schema makes it the
     * alternative branch of the invoice identifiers. The document is the
     * byte-stable source of {@code response-doc.xml}.</p>
     *
     * @return the document
     */
    static ResponseDoc fullResponseDoc() {
        AadeResponse response = new AadeResponse(
                1,
                "UID-2026-0001",
                4000000000001L,
                4000000000004L,
                4000000000002L,
                4000000000003L,
                "authcode-0001",
                new ReceptionProviders(List.of(
                        new ProviderInfo(List.of("123456789", "987654321")))),
                new ReceptionEmails(List.of("buyer@example.gr", "accounting@example.gr")),
                "https://example.gr/qr/UID-2026-0001",
                null,
                ResponseStatusCode.SUCCESS);
        return new ResponseDoc(List.of(response));
    }

    /**
     * Returns an income classifications document using the detail-list
     * choice.
     *
     * <p>The document is the byte-stable source of
     * {@code income-classifications-doc.xml}.</p>
     *
     * @return the document
     */
    static IncomeClassificationsDoc fullIncomeClassificationsDoc() {
        InvoiceIncomeClassification classification = new InvoiceIncomeClassification(
                4000000000001L,
                4000000000004L,
                "123456789",
                null,
                List.of(
                        new InvoiceIncomeClassificationDetail(1, List.of(
                                new IncomeClassification(IncomeClassificationType.E3_561_001,
                                        IncomeClassificationCategory.CATEGORY_1_1,
                                        new BigDecimal("100.00"), 1),
                                new IncomeClassification(IncomeClassificationType.E3_562,
                                        IncomeClassificationCategory.CATEGORY_1_5,
                                        new BigDecimal("50.00"), 2))),
                        new InvoiceIncomeClassificationDetail(2, List.of(
                                new IncomeClassification(IncomeClassificationType.E3_561_003,
                                        IncomeClassificationCategory.CATEGORY_1_3,
                                        new BigDecimal("50.00"), 3)))));
        return new IncomeClassificationsDoc(List.of(classification));
    }

    /**
     * Returns an expense classifications document using the detail-list
     * choice and a posting mode.
     *
     * <p>The document is the byte-stable source of
     * {@code expenses-classifications-doc.xml}.</p>
     *
     * @return the document
     */
    static ExpensesClassificationsDoc fullExpensesClassificationsDoc() {
        InvoiceExpensesClassification classification = new InvoiceExpensesClassification(
                4000000000001L,
                4000000000005L,
                "123456789",
                null,
                List.of(
                        new InvoiceExpensesClassificationDetail(1, List.of(
                                new ExpenseClassification(ExpenseClassificationType.E3_101,
                                        ExpenseClassificationCategory.CATEGORY_2_1,
                                        new BigDecimal("40.00"), new BigDecimal("9.60"),
                                        VatCategory.STANDARD_24, null, 1),
                                new ExpenseClassification(ExpenseClassificationType.E3_585_009,
                                        ExpenseClassificationCategory.CATEGORY_2_3,
                                        new BigDecimal("10.00"), new BigDecimal("2.40"),
                                        VatCategory.STANDARD_24, null, 2))),
                        new InvoiceExpensesClassificationDetail(2, List.of(
                                new ExpenseClassification(ExpenseClassificationType.E3_585_016,
                                        ExpenseClassificationCategory.CATEGORY_2_4,
                                        new BigDecimal("5.00"), new BigDecimal("0.00"),
                                        VatCategory.ZERO, VatExemptionCategory.ARTICLE_2_3,
                                        3)))),
                1);
        return new ExpensesClassificationsDoc(List.of(classification));
    }

    /**
     * Returns the fully populated issuer of the full fixtures.
     *
     * <p>The party doubles as the {@code entityData} of the correlated
     * entity, because the schema carries no discriminator there.</p>
     *
     * @return the issuer
     */
    private static Issuer fullIssuer() {
        return new Issuer("123456789", CountryCode.GR, 0, "Πωλητής Ανώνυμη Εταιρεία",
                new Address("Ερμού", "10", "10563", "Αθήνα"),
                "ΑΔΤ-123456", "ΠΑΡ-987654", CountryCode.GR);
    }

    /**
     * Returns the fully populated counterpart of the full fixtures.
     *
     * @return the counterpart
     */
    private static Counterpart fullCounterpart() {
        return new Counterpart("987654321", CountryCode.GR, 1, "Πελάτης Ανώνυμη Εταιρεία",
                new Address("Τσιμισκή", "25", "54624", "Θεσσαλονίκη"),
                "ΑΔΤ-654321", "ΠΑΡ-123456", CountryCode.GR);
    }

    /**
     * Returns a header with all 31 components set.
     *
     * @return the header
     */
    private static InvoiceHeader fullInvoiceHeader() {
        return new InvoiceHeader(
                "ΤΙΜ-Α",
                "42",
                LocalDate.of(2026, 10, 19),
                InvoiceType.SALE_INVOICE,
                true,
                CurrencyCode.EUR,
                new BigDecimal("1.00000"),
                List.of(100L, 200L),
                false,
                LocalDate.of(2026, 10, 20),
                LocalTime.of(10, 15, 30),
                "ΚΗΜ-1234",
                MovePurpose.SALE,
                false,
                SpecialInvoiceCategory.ACCOUNTING_ENTRY,
                InvoiceVariationType.TRANSMISSION_DEVIATION_BY_ISSUER,
                List.of(new CorrelatedEntity(EntityType.TRANSPORTER, fullIssuer())),
                new OtherDeliveryNoteHeader(
                        new Address("Ακτή Μιαούλη", "1", "18535", "Πειραιάς"),
                        new Address("Λεωφόρος 62", "3", "71307", "Ηράκλειο"),
                        0, 1),
                true,
                "Διακίνηση δειγμάτων",
                true,
                List.of(300L, 400L, 500L),
                "Τ12",
                false,
                true,
                ReverseDeliveryNotePurpose.REVERSE_CHARGE,
                true,
                ReceivingNotePurpose.OTHER_CASES,
                "Λοιπή περίπτωση παραλαβής",
                true,
                true);
    }

    /**
     * Returns the first line of the full invoice, with the optional
     * components that apply to its VAT category set.
     *
     * @return the line
     */
    private static InvoiceDetails fullFirstLine() {
        return new InvoiceDetails(
                1,
                RecType.FEE_LINE_WITH_VAT,
                "1234567890",
                "ITEM-001",
                "Υπηρεσία λογισμικού",
                FuelCode.DIESEL,
                new BigDecimal("24.000"),
                UnitMeasurement.LITRES,
                InvoiceDetailType.THIRD_PARTY_SALES_SETTLEMENT,
                new BigDecimal("100.00"),
                VatCategory.STANDARD_24,
                new BigDecimal("24.00"),
                null,
                new Ship("APP-2026-1", LocalDate.of(2026, 10, 18), "ΔΟΥ Πειραιά",
                        "ΠΛΟΙΟ-Α"),
                true,
                new BigDecimal("0.10"),
                WithheldPercentCategory.INTEREST_15,
                new BigDecimal("0.20"),
                StampDutyPercentCategory.ONE_POINT_TWO_PERCENT,
                new BigDecimal("0.30"),
                FeesPercentCategory.MONTHLY_BILL_UP_TO_50_12,
                OtherTaxesPercentCategory.OTHER_TAXES,
                new BigDecimal("0.40"),
                new BigDecimal("0.50"),
                "Γραμμή με όλα τα πεδία",
                List.of(
                        new IncomeClassification(IncomeClassificationType.E3_561_001,
                                IncomeClassificationCategory.CATEGORY_1_1,
                                new BigDecimal("100.00"), 1),
                        new IncomeClassification(IncomeClassificationType.E3_562,
                                IncomeClassificationCategory.CATEGORY_1_5,
                                new BigDecimal("50.00"), 2)),
                List.of(
                        new ExpenseClassification(ExpenseClassificationType.E3_101,
                                ExpenseClassificationCategory.CATEGORY_2_1,
                                new BigDecimal("40.00"), new BigDecimal("9.60"),
                                VatCategory.STANDARD_24, null, 1),
                        new ExpenseClassification(ExpenseClassificationType.E3_585_009,
                                ExpenseClassificationCategory.CATEGORY_2_3,
                                new BigDecimal("10.00"), new BigDecimal("2.40"),
                                VatCategory.STANDARD_24, null, 2)),
                new BigDecimal("1.500"),
                2,
                "Κιβώτια",
                false,
                MovePurpose.SALE_ON_BEHALF_OF_THIRD_PARTY,
                "Λοιπός σκοπός γραμμής");
    }

    /**
     * Returns the second line of the full invoice, which uses the VAT
     * exemption branch.
     *
     * @return the line
     */
    private static InvoiceDetails fullSecondLine() {
        return new InvoiceDetails(
                2,
                null,
                null,
                "ITEM-002",
                "Παροχή υπηρεσιών συντήρησης",
                null,
                new BigDecimal("3.500"),
                UnitMeasurement.PIECES,
                null,
                new BigDecimal("50.00"),
                VatCategory.ZERO,
                new BigDecimal("0.00"),
                VatExemptionCategory.ARTICLE_2_3,
                null,
                false,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "Δεύτερη γραμμή",
                List.of(new IncomeClassification(IncomeClassificationType.E3_561_003,
                        IncomeClassificationCategory.CATEGORY_1_3,
                        new BigDecimal("50.00"), 3)),
                List.of(new ExpenseClassification(ExpenseClassificationType.E3_585_016,
                        ExpenseClassificationCategory.CATEGORY_2_4,
                        new BigDecimal("5.00"), new BigDecimal("0.00"),
                        VatCategory.ZERO, VatExemptionCategory.ARTICLE_2_3, 3)),
                null,
                null,
                null,
                null,
                null,
                null);
    }

    /**
     * Returns the summary of the full invoice, with every amount and both
     * classification lists set.
     *
     * @return the summary
     */
    private static InvoiceSummary fullSummary() {
        return new InvoiceSummary(
                new BigDecimal("150.00"),
                new BigDecimal("24.00"),
                new BigDecimal("0.10"),
                new BigDecimal("0.30"),
                new BigDecimal("0.20"),
                new BigDecimal("0.40"),
                new BigDecimal("0.50"),
                new BigDecimal("174.00"),
                List.of(
                        new IncomeClassification(IncomeClassificationType.E3_561_001,
                                IncomeClassificationCategory.CATEGORY_1_1,
                                new BigDecimal("100.00"), 10),
                        new IncomeClassification(IncomeClassificationType.E3_561_003,
                                IncomeClassificationCategory.CATEGORY_1_3,
                                new BigDecimal("50.00"), 11)),
                List.of(new ExpenseClassification(ExpenseClassificationType.E3_101,
                        ExpenseClassificationCategory.CATEGORY_2_1,
                        new BigDecimal("40.00"), new BigDecimal("9.60"),
                        VatCategory.STANDARD_24, null, 10)));
    }

    /**
     * Returns the POS payment entry, which carries a provider signature and
     * an ECR token.
     *
     * <p>The signing authors respect the 20- and 15-character limits and the
     * ECR session number is exactly six characters long.</p>
     *
     * @return the payment entry
     */
    private static PaymentMethodDetail posPayment() {
        return new PaymentMethodDetail(PaymentMethodType.POS, new BigDecimal("173.90"),
                "Πληρωμή με κάρτα", new BigDecimal("0.00"), "TX-2026-0001", "TERM-001",
                new ProvidersSignature("Σύνταξη", "Signature-1", "reference-1"),
                new ECRToken("Σύνταξη", "sess01"));
    }

    /**
     * Returns the cash payment entry of the full invoice.
     *
     * @return the payment entry
     */
    private static PaymentMethodDetail cashPayment() {
        return new PaymentMethodDetail(PaymentMethodType.CASH, new BigDecimal("0.10"),
                "Μετρητά", new BigDecimal("0.00"), null, null, null, null);
    }
}
