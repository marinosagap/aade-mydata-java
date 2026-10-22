package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.CountryCode;
import io.github.marinosagap.aade.mydata.model.enums.CurrencyCode;
import io.github.marinosagap.aade.mydata.model.enums.EntityType;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceVariationType;
import io.github.marinosagap.aade.mydata.model.enums.MovePurpose;
import io.github.marinosagap.aade.mydata.model.enums.ReceivingNotePurpose;
import io.github.marinosagap.aade.mydata.model.enums.ReverseDeliveryNotePurpose;
import io.github.marinosagap.aade.mydata.model.enums.SpecialInvoiceCategory;
import io.github.marinosagap.aade.mydata.model.enums.TransmissionFailure;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InvoiceDocumentBuilderTest {

    private static final Address ADDRESS =
            new Address("Ermou", "1", "10563", "Athens");
    private static final Address DELIVERY_ADDRESS =
            new Address("Stadiou", "2", "10564", "Athens");
    private static final Issuer ISSUER = new Issuer(
            "123456789", CountryCode.GR, 1, "Issuer AE", ADDRESS,
            "DOC-1", "SUP-1", CountryCode.GR);
    private static final Counterpart COUNTERPART = new Counterpart(
            "987654321", CountryCode.GR, 0, "Counterpart AE", ADDRESS,
            "DOC-2", "SUP-2", CountryCode.GR);
    private static final OtherDeliveryNoteHeader OTHER_DELIVERY =
            new OtherDeliveryNoteHeader(ADDRESS, DELIVERY_ADDRESS, 1, 2);
    private static final CorrelatedEntity CORRELATED =
            new CorrelatedEntity(EntityType.SENDER, ISSUER);
    private static final InvoiceHeader HEADER = new InvoiceHeader(
            "A", "1", LocalDate.of(2026, 1, 2), InvoiceType.SALE_INVOICE,
            false, CurrencyCode.EUR, new BigDecimal("1.00"),
            List.of(100L), true, LocalDate.of(2026, 1, 3),
            LocalTime.of(12, 30), "ABC-123", MovePurpose.SALE, false,
            SpecialInvoiceCategory.SUBSIDIES_GRANTS,
            InvoiceVariationType.TRANSMISSION_DEVIATION_BY_ISSUER,
            List.of(CORRELATED), OTHER_DELIVERY, true, "Other move", true,
            List.of(200L), "T1", false, true,
            ReverseDeliveryNotePurpose.REVERSE_CHARGE, false,
            ReceivingNotePurpose.OTHER_CASES, "Other receiving", true, true);
    private static final InvoiceDetails LINE = new InvoiceDetails(
            1, null, null, null, "Item", null, null, null, null, BigDecimal.ONE,
            null, null, null, null, null, null, null, null, null, null,
            null, null, null, null, null, null, null, null, null, null,
            null, null, null);
    private static final TaxTotals TAX =
            new TaxTotals(null, 1, BigDecimal.ONE, BigDecimal.ONE, 1);
    private static final InvoiceSummary SUMMARY = new InvoiceSummary(
            BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.ZERO,
            BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ONE,
            List.of(), List.of());
    private static final PaymentMethodDetail PAYMENT_DETAIL = new PaymentMethodDetail(
            null, BigDecimal.ONE, null, null, null, null, null, null);
    private static final PaymentMethods PAYMENT_METHODS =
            new PaymentMethods(List.of(PAYMENT_DETAIL));
    private static final AadeBookInvoice INVOICE = new AadeBookInvoice(
            "UID-1", 100L, 99L, "AUTH",
            TransmissionFailure.ERP_CONNECTION_FAILURE, ISSUER, COUNTERPART,
            HEADER, PAYMENT_METHODS, List.of(LINE),
            new TaxesTotals(List.of(TAX)), SUMMARY,
            "https://qr.example", "https://download.example");
    private static final InvoicesDoc DOC = new InvoicesDoc(List.of(INVOICE));

    private static InvoiceHeader.Builder fullHeaderBuilder() {
        return InvoiceHeader.builder()
                .series("A")
                .aa("1")
                .issueDate(LocalDate.of(2026, 1, 2))
                .invoiceType(InvoiceType.SALE_INVOICE)
                .vatPaymentSuspension(false)
                .currency(CurrencyCode.EUR)
                .exchangeRate(new BigDecimal("1.00"))
                .addCorrelatedInvoice(100L)
                .selfPricing(true)
                .dispatchDate(LocalDate.of(2026, 1, 3))
                .dispatchTime(LocalTime.of(12, 30))
                .vehicleNumber("ABC-123")
                .movePurpose(MovePurpose.SALE)
                .fuelInvoice(false)
                .specialInvoiceCategory(SpecialInvoiceCategory.SUBSIDIES_GRANTS)
                .invoiceVariationType(InvoiceVariationType.TRANSMISSION_DEVIATION_BY_ISSUER)
                .addOtherCorrelatedEntity(CORRELATED)
                .otherDeliveryNoteHeader(OTHER_DELIVERY)
                .isDeliveryNote(true)
                .otherMovePurposeTitle("Other move")
                .thirdPartyCollection(true)
                .addMultipleConnectedMark(200L)
                .tableAa("T1")
                .totalCancelDeliveryOrders(false)
                .reverseDeliveryNote(true)
                .reverseDeliveryNotePurpose(ReverseDeliveryNotePurpose.REVERSE_CHARGE)
                .toWeigh(false)
                .receivingNotePurpose(ReceivingNotePurpose.OTHER_CASES)
                .otherReceivingNotePurposeTitle("Other receiving")
                .nonObligatedRecipient(true)
                .withoutDigitalTransportTracking(true);
    }

    private static AadeBookInvoice.Builder fullInvoiceBuilder() {
        return AadeBookInvoice.builder()
                .uid("UID-1")
                .mark(100L)
                .cancelledByMark(99L)
                .authenticationCode("AUTH")
                .transmissionFailure(TransmissionFailure.ERP_CONNECTION_FAILURE)
                .issuer(ISSUER)
                .counterpart(COUNTERPART)
                .invoiceHeader(HEADER)
                .paymentMethods(PAYMENT_METHODS)
                .addInvoiceDetail(LINE)
                .taxesTotals(new TaxesTotals(List.of(TAX)))
                .invoiceSummary(SUMMARY)
                .qrCodeUrl("https://qr.example")
                .downloadingInvoiceUrl("https://download.example");
    }

    @Test
    void invoiceHeaderMapsAllComponents() {
        assertEquals(HEADER, fullHeaderBuilder().build());
    }

    @Test
    void invoiceHeaderUsesLowerCamelForTableAa() {
        InvoiceHeader built = InvoiceHeader.builder().tableAa("T1").build();

        assertEquals("T1", built.tableAA());
    }

    @Test
    void invoiceHeaderCopiesListInputs() {
        var correlated = new ArrayList<>(List.of(100L));
        var correlatedEntities = new ArrayList<>(List.of(CORRELATED));
        var marks = new ArrayList<>(List.of(200L));

        InvoiceHeader built = InvoiceHeader.builder()
                .correlatedInvoices(correlated)
                .otherCorrelatedEntities(correlatedEntities)
                .multipleConnectedMarks(marks)
                .build();

        correlated.clear();
        correlatedEntities.clear();
        marks.clear();

        assertEquals(List.of(100L), built.correlatedInvoices());
        assertEquals(List.of(CORRELATED), built.otherCorrelatedEntities());
        assertEquals(List.of(200L), built.multipleConnectedMarks());
    }

    @Test
    void invoiceHeaderRejectsNullListElements() {
        assertThrows(NullPointerException.class,
                () -> InvoiceHeader.builder().addCorrelatedInvoice(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceHeader.builder().addOtherCorrelatedEntity(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceHeader.builder().addMultipleConnectedMark(null));
    }

    @Test
    void invoiceHeaderRejectsNullLists() {
        assertThrows(NullPointerException.class,
                () -> InvoiceHeader.builder().correlatedInvoices(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceHeader.builder().otherCorrelatedEntities(null));
        assertThrows(NullPointerException.class,
                () -> InvoiceHeader.builder().multipleConnectedMarks(null));
    }

    @Test
    void invoiceHeaderOmittedListsStayNull() {
        InvoiceHeader built = InvoiceHeader.builder().series("A").build();

        assertNull(built.correlatedInvoices());
        assertNull(built.otherCorrelatedEntities());
        assertNull(built.multipleConnectedMarks());
    }

    @Test
    void aadeBookInvoiceMapsAllComponents() {
        assertEquals(INVOICE, fullInvoiceBuilder().build());
    }

    @Test
    void aadeBookInvoiceCopiesInvoiceDetails() {
        var details = new ArrayList<>(List.of(LINE));

        AadeBookInvoice built = AadeBookInvoice.builder()
                .invoiceDetails(details)
                .build();

        details.clear();

        assertEquals(List.of(LINE), built.invoiceDetails());
    }

    @Test
    void aadeBookInvoiceRejectsNullInvoiceDetail() {
        assertThrows(NullPointerException.class,
                () -> AadeBookInvoice.builder().addInvoiceDetail(null));
        assertThrows(NullPointerException.class,
                () -> AadeBookInvoice.builder().invoiceDetails(null));
    }

    @Test
    void invoicesDocAddsAndCopiesInvoices() {
        var invoices = new ArrayList<>(List.of(INVOICE));

        InvoicesDoc built = InvoicesDoc.builder().invoice(invoices).build();
        invoices.clear();

        assertEquals(List.of(INVOICE), built.invoice());
        assertEquals(DOC, InvoicesDoc.builder().addInvoice(INVOICE).build());
    }

    @Test
    void invoicesDocRejectsNullInvoiceElement() {
        assertThrows(NullPointerException.class,
                () -> InvoicesDoc.builder().addInvoice(null));
        assertThrows(NullPointerException.class,
                () -> InvoicesDoc.builder().invoice(null));
    }

    @Test
    void emptyBuildersLeaveAllComponentsNull() {
        InvoiceHeader emptyHeader = new InvoiceHeader(
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null,
                null);
        AadeBookInvoice emptyInvoice = new AadeBookInvoice(
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null);

        assertEquals(emptyHeader, InvoiceHeader.builder().build());
        assertEquals(emptyInvoice, AadeBookInvoice.builder().build());
        assertEquals(new InvoicesDoc(null), InvoicesDoc.builder().build());
    }

    @Test
    void buildTwiceProducesEqualRecords() {
        var header = fullHeaderBuilder();
        assertEquals(header.build(), header.build());

        var invoice = fullInvoiceBuilder();
        assertEquals(invoice.build(), invoice.build());

        var doc = InvoicesDoc.builder().addInvoice(INVOICE);
        assertEquals(doc.build(), doc.build());
    }

    @Test
    void buildersCanBeReusedWithoutChangingEarlierResults() {
        var header = fullHeaderBuilder();
        InvoiceHeader firstHeader = header.build();
        header.series("B");
        assertEquals(HEADER, firstHeader);

        var invoice = fullInvoiceBuilder();
        AadeBookInvoice firstInvoice = invoice.build();
        invoice.uid("UID-2");
        assertEquals(INVOICE, firstInvoice);

        var doc = InvoicesDoc.builder().addInvoice(INVOICE);
        InvoicesDoc firstDoc = doc.build();
        doc.addInvoice(INVOICE);
        assertEquals(DOC, firstDoc);
    }
}
