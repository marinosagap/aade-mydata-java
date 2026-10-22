package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.CurrencyCode;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceType;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceVariationType;
import io.github.marinosagap.aade.mydata.model.enums.MovePurpose;
import io.github.marinosagap.aade.mydata.model.enums.ReceivingNotePurpose;
import io.github.marinosagap.aade.mydata.model.enums.ReverseDeliveryNotePurpose;
import io.github.marinosagap.aade.mydata.model.enums.SpecialInvoiceCategory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The header of an invoice ({@code invoiceHeader} in the AADE XML schema).
 *
 * <p>Component order matches {@code InvoiceHeaderType} in schema v2.0.2.
 * Optional components may be {@code null} and are omitted on serialization.</p>
 *
 * @param series                          document series
 * @param aa                              document serial number
 * @param issueDate                       issue date
 * @param invoiceType                     invoice type
 * @param vatPaymentSuspension            whether VAT payment is suspended
 * @param currency                        invoice currency
 * @param exchangeRate                    exchange rate against EUR
 * @param correlatedInvoices              marks of correlated invoices
 * @param selfPricing                     whether self-pricing applies
 * @param dispatchDate                    dispatch date
 * @param dispatchTime                    dispatch time
 * @param vehicleNumber                   vehicle number
 * @param movePurpose                     movement purpose
 * @param fuelInvoice                     whether this is a fuel invoice
 * @param specialInvoiceCategory          special invoice category
 * @param invoiceVariationType            deviation/omission variation type
 * @param otherCorrelatedEntities         other entities correlated with the invoice
 * @param otherDeliveryNoteHeader         alternative loading and delivery addresses
 * @param isDeliveryNote                  whether this is a delivery note
 * @param otherMovePurposeTitle           free-text movement purpose
 * @param thirdPartyCollection            whether collection is on behalf of a third party
 * @param multipleConnectedMarks          additional connected marks
 * @param tableAA                         table serial number (restaurant orders)
 * @param totalCancelDeliveryOrders       whether all delivery orders are cancelled
 * @param reverseDeliveryNote             whether this reverses a delivery note
 * @param reverseDeliveryNotePurpose      reason for issuing a reverse delivery note
 * @param toWeigh                         whether the goods are to be weighed
 * @param receivingNotePurpose            reason for issuing a receiving note
 * @param otherReceivingNotePurposeTitle  free-text receiving purpose
 * @param nonObligatedRecipient           whether the recipient is non-obligated
 * @param withoutDigitalTransportTracking whether digital transport tracking is skipped
 */
public record InvoiceHeader(
        String series,
        String aa,
        LocalDate issueDate,
        InvoiceType invoiceType,
        Boolean vatPaymentSuspension,
        CurrencyCode currency,
        BigDecimal exchangeRate,
        List<Long> correlatedInvoices,
        Boolean selfPricing,
        LocalDate dispatchDate,
        LocalTime dispatchTime,
        String vehicleNumber,
        MovePurpose movePurpose,
        Boolean fuelInvoice,
        SpecialInvoiceCategory specialInvoiceCategory,
        InvoiceVariationType invoiceVariationType,
        List<CorrelatedEntity> otherCorrelatedEntities,
        OtherDeliveryNoteHeader otherDeliveryNoteHeader,
        Boolean isDeliveryNote,
        String otherMovePurposeTitle,
        Boolean thirdPartyCollection,
        List<Long> multipleConnectedMarks,
        String tableAA,
        Boolean totalCancelDeliveryOrders,
        Boolean reverseDeliveryNote,
        ReverseDeliveryNotePurpose reverseDeliveryNotePurpose,
        Boolean toWeigh,
        ReceivingNotePurpose receivingNotePurpose,
        String otherReceivingNotePurposeTitle,
        Boolean nonObligatedRecipient,
        Boolean withoutDigitalTransportTracking) {

    public InvoiceHeader {
        correlatedInvoices = correlatedInvoices == null ? null : List.copyOf(correlatedInvoices);
        otherCorrelatedEntities = otherCorrelatedEntities == null ? null : List.copyOf(otherCorrelatedEntities);
        multipleConnectedMarks = multipleConnectedMarks == null ? null : List.copyOf(multipleConnectedMarks);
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
     * Mutable builder for {@link InvoiceHeader}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. Lists that are never set remain {@code null}.</p>
     */
    public static final class Builder {

        private String series;
        private String aa;
        private LocalDate issueDate;
        private InvoiceType invoiceType;
        private Boolean vatPaymentSuspension;
        private CurrencyCode currency;
        private BigDecimal exchangeRate;
        private List<Long> correlatedInvoices;
        private Boolean selfPricing;
        private LocalDate dispatchDate;
        private LocalTime dispatchTime;
        private String vehicleNumber;
        private MovePurpose movePurpose;
        private Boolean fuelInvoice;
        private SpecialInvoiceCategory specialInvoiceCategory;
        private InvoiceVariationType invoiceVariationType;
        private List<CorrelatedEntity> otherCorrelatedEntities;
        private OtherDeliveryNoteHeader otherDeliveryNoteHeader;
        private Boolean isDeliveryNote;
        private String otherMovePurposeTitle;
        private Boolean thirdPartyCollection;
        private List<Long> multipleConnectedMarks;
        private String tableAA;
        private Boolean totalCancelDeliveryOrders;
        private Boolean reverseDeliveryNote;
        private ReverseDeliveryNotePurpose reverseDeliveryNotePurpose;
        private Boolean toWeigh;
        private ReceivingNotePurpose receivingNotePurpose;
        private String otherReceivingNotePurposeTitle;
        private Boolean nonObligatedRecipient;
        private Boolean withoutDigitalTransportTracking;

        private Builder() {
        }

        public Builder series(String series) {
            this.series = series;
            return this;
        }

        public Builder aa(String aa) {
            this.aa = aa;
            return this;
        }

        public Builder issueDate(LocalDate issueDate) {
            this.issueDate = issueDate;
            return this;
        }

        public Builder invoiceType(InvoiceType invoiceType) {
            this.invoiceType = invoiceType;
            return this;
        }

        public Builder vatPaymentSuspension(Boolean vatPaymentSuspension) {
            this.vatPaymentSuspension = vatPaymentSuspension;
            return this;
        }

        public Builder currency(CurrencyCode currency) {
            this.currency = currency;
            return this;
        }

        public Builder exchangeRate(BigDecimal exchangeRate) {
            this.exchangeRate = exchangeRate;
            return this;
        }

        public Builder addCorrelatedInvoice(Long value) {
            Objects.requireNonNull(value, "value");
            if (correlatedInvoices == null) {
                correlatedInvoices = new ArrayList<>();
            }
            correlatedInvoices.add(value);
            return this;
        }

        public Builder correlatedInvoices(List<Long> values) {
            this.correlatedInvoices = new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        public Builder selfPricing(Boolean selfPricing) {
            this.selfPricing = selfPricing;
            return this;
        }

        public Builder dispatchDate(LocalDate dispatchDate) {
            this.dispatchDate = dispatchDate;
            return this;
        }

        public Builder dispatchTime(LocalTime dispatchTime) {
            this.dispatchTime = dispatchTime;
            return this;
        }

        public Builder vehicleNumber(String vehicleNumber) {
            this.vehicleNumber = vehicleNumber;
            return this;
        }

        public Builder movePurpose(MovePurpose movePurpose) {
            this.movePurpose = movePurpose;
            return this;
        }

        public Builder fuelInvoice(Boolean fuelInvoice) {
            this.fuelInvoice = fuelInvoice;
            return this;
        }

        public Builder specialInvoiceCategory(SpecialInvoiceCategory specialInvoiceCategory) {
            this.specialInvoiceCategory = specialInvoiceCategory;
            return this;
        }

        public Builder invoiceVariationType(InvoiceVariationType invoiceVariationType) {
            this.invoiceVariationType = invoiceVariationType;
            return this;
        }

        public Builder addOtherCorrelatedEntity(CorrelatedEntity value) {
            Objects.requireNonNull(value, "value");
            if (otherCorrelatedEntities == null) {
                otherCorrelatedEntities = new ArrayList<>();
            }
            otherCorrelatedEntities.add(value);
            return this;
        }

        public Builder otherCorrelatedEntities(List<CorrelatedEntity> values) {
            this.otherCorrelatedEntities =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        public Builder otherDeliveryNoteHeader(OtherDeliveryNoteHeader otherDeliveryNoteHeader) {
            this.otherDeliveryNoteHeader = otherDeliveryNoteHeader;
            return this;
        }

        public Builder isDeliveryNote(Boolean isDeliveryNote) {
            this.isDeliveryNote = isDeliveryNote;
            return this;
        }

        public Builder otherMovePurposeTitle(String otherMovePurposeTitle) {
            this.otherMovePurposeTitle = otherMovePurposeTitle;
            return this;
        }

        public Builder thirdPartyCollection(Boolean thirdPartyCollection) {
            this.thirdPartyCollection = thirdPartyCollection;
            return this;
        }

        public Builder addMultipleConnectedMark(Long value) {
            Objects.requireNonNull(value, "value");
            if (multipleConnectedMarks == null) {
                multipleConnectedMarks = new ArrayList<>();
            }
            multipleConnectedMarks.add(value);
            return this;
        }

        public Builder multipleConnectedMarks(List<Long> values) {
            this.multipleConnectedMarks = new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        public Builder tableAa(String tableAA) {
            this.tableAA = tableAA;
            return this;
        }

        public Builder totalCancelDeliveryOrders(Boolean totalCancelDeliveryOrders) {
            this.totalCancelDeliveryOrders = totalCancelDeliveryOrders;
            return this;
        }

        public Builder reverseDeliveryNote(Boolean reverseDeliveryNote) {
            this.reverseDeliveryNote = reverseDeliveryNote;
            return this;
        }

        public Builder reverseDeliveryNotePurpose(ReverseDeliveryNotePurpose reverseDeliveryNotePurpose) {
            this.reverseDeliveryNotePurpose = reverseDeliveryNotePurpose;
            return this;
        }

        public Builder toWeigh(Boolean toWeigh) {
            this.toWeigh = toWeigh;
            return this;
        }

        public Builder receivingNotePurpose(ReceivingNotePurpose receivingNotePurpose) {
            this.receivingNotePurpose = receivingNotePurpose;
            return this;
        }

        public Builder otherReceivingNotePurposeTitle(String otherReceivingNotePurposeTitle) {
            this.otherReceivingNotePurposeTitle = otherReceivingNotePurposeTitle;
            return this;
        }

        public Builder nonObligatedRecipient(Boolean nonObligatedRecipient) {
            this.nonObligatedRecipient = nonObligatedRecipient;
            return this;
        }

        public Builder withoutDigitalTransportTracking(Boolean withoutDigitalTransportTracking) {
            this.withoutDigitalTransportTracking = withoutDigitalTransportTracking;
            return this;
        }

        /**
         * Builds an immutable {@link InvoiceHeader}.
         *
         * @return the invoice header
         */
        public InvoiceHeader build() {
            return new InvoiceHeader(series, aa, issueDate, invoiceType,
                    vatPaymentSuspension, currency, exchangeRate, correlatedInvoices,
                    selfPricing, dispatchDate, dispatchTime, vehicleNumber,
                    movePurpose, fuelInvoice, specialInvoiceCategory,
                    invoiceVariationType, otherCorrelatedEntities,
                    otherDeliveryNoteHeader, isDeliveryNote, otherMovePurposeTitle,
                    thirdPartyCollection, multipleConnectedMarks, tableAA,
                    totalCancelDeliveryOrders, reverseDeliveryNote,
                    reverseDeliveryNotePurpose, toWeigh, receivingNotePurpose,
                    otherReceivingNotePurposeTitle, nonObligatedRecipient,
                    withoutDigitalTransportTracking);
        }
    }
}
