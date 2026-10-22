package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.TransmissionFailure;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link AadeBookInvoice}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private String uid;
        private Long mark;
        private Long cancelledByMark;
        private String authenticationCode;
        private TransmissionFailure transmissionFailure;
        private Issuer issuer;
        private Counterpart counterpart;
        private InvoiceHeader invoiceHeader;
        private PaymentMethods paymentMethods;
        private List<InvoiceDetails> invoiceDetails;
        private TaxesTotals taxesTotals;
        private InvoiceSummary invoiceSummary;
        private String qrCodeUrl;
        private String downloadingInvoiceUrl;

        private Builder() {
        }

        public Builder uid(String uid) {
            this.uid = uid;
            return this;
        }

        public Builder mark(Long mark) {
            this.mark = mark;
            return this;
        }

        public Builder cancelledByMark(Long cancelledByMark) {
            this.cancelledByMark = cancelledByMark;
            return this;
        }

        public Builder authenticationCode(String authenticationCode) {
            this.authenticationCode = authenticationCode;
            return this;
        }

        public Builder transmissionFailure(TransmissionFailure transmissionFailure) {
            this.transmissionFailure = transmissionFailure;
            return this;
        }

        public Builder issuer(Issuer issuer) {
            this.issuer = issuer;
            return this;
        }

        public Builder counterpart(Counterpart counterpart) {
            this.counterpart = counterpart;
            return this;
        }

        public Builder invoiceHeader(InvoiceHeader invoiceHeader) {
            this.invoiceHeader = invoiceHeader;
            return this;
        }

        public Builder paymentMethods(PaymentMethods paymentMethods) {
            this.paymentMethods = paymentMethods;
            return this;
        }

        public Builder addInvoiceDetail(InvoiceDetails value) {
            Objects.requireNonNull(value, "value");
            if (invoiceDetails == null) {
                invoiceDetails = new ArrayList<>();
            }
            invoiceDetails.add(value);
            return this;
        }

        public Builder invoiceDetails(List<InvoiceDetails> values) {
            this.invoiceDetails = new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        public Builder taxesTotals(TaxesTotals taxesTotals) {
            this.taxesTotals = taxesTotals;
            return this;
        }

        public Builder invoiceSummary(InvoiceSummary invoiceSummary) {
            this.invoiceSummary = invoiceSummary;
            return this;
        }

        public Builder qrCodeUrl(String qrCodeUrl) {
            this.qrCodeUrl = qrCodeUrl;
            return this;
        }

        public Builder downloadingInvoiceUrl(String downloadingInvoiceUrl) {
            this.downloadingInvoiceUrl = downloadingInvoiceUrl;
            return this;
        }

        /**
         * Builds an immutable {@link AadeBookInvoice}.
         *
         * @return the invoice
         */
        public AadeBookInvoice build() {
            return new AadeBookInvoice(uid, mark, cancelledByMark,
                    authenticationCode, transmissionFailure, issuer, counterpart,
                    invoiceHeader, paymentMethods, invoiceDetails, taxesTotals,
                    invoiceSummary, qrCodeUrl, downloadingInvoiceUrl);
        }
    }
}
