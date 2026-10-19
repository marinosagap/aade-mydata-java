package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.TransmissionFailure;

import java.util.List;

/**
 * One invoice as stored in the myDATA books ({@code invoice} in the AADE XML
 * schema).
 *
 * <p>Besides the business document ({@link #invoiceHeader()},
 * {@link #invoiceDetails()}, {@link #invoiceSummary()}) an invoice carries the
 * AADE-assigned identifiers ({@code uid}, {@code mark},
 * {@code authenticationCode}) returned after transmission.</p>
 *
 * @param uid                   AADE unique identifier
 * @param mark                  AADE mark (serial number)
 * @param cancelledByMark       mark of the cancelling invoice
 * @param authenticationCode    AADE authentication code
 * @param transmissionFailure   transmission failure reason, when reported
 * @param issuer                issuing party
 * @param counterpart           receiving party
 * @param invoiceHeader         invoice header
 * @param paymentMethods        payment methods
 * @param invoiceDetails        invoice lines
 * @param taxesTotals           tax totals by tax family
 * @param invoiceSummary        invoice totals
 * @param qrCodeUrl             QR code URL
 * @param downloadingInvoiceUrl download URL
 */
public record AadeBookInvoice(
        String uid,
        Long mark,
        Long cancelledByMark,
        String authenticationCode,
        TransmissionFailure transmissionFailure,
        Issuer issuer,
        Counterpart counterpart,
        InvoiceHeader invoiceHeader,
        PaymentMethods paymentMethods,
        List<InvoiceDetails> invoiceDetails,
        TaxesTotals taxesTotals,
        InvoiceSummary invoiceSummary,
        String qrCodeUrl,
        String downloadingInvoiceUrl) {

    public AadeBookInvoice {
        invoiceDetails = invoiceDetails == null ? null : List.copyOf(invoiceDetails);
    }
}
