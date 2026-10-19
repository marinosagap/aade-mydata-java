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
import java.util.List;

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
}
