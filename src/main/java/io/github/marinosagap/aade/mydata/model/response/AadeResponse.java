package io.github.marinosagap.aade.mydata.model.response;

/**
 * Per-entity response from a myDATA submission ({@code ResponseType}).
 *
 * @param index               index of the submitted entity
 * @param invoiceUid          AADE invoice UID
 * @param invoiceMark         AADE invoice mark
 * @param classificationMark  AADE classification mark
 * @param cancellationMark    AADE cancellation mark
 * @param paymentMethodMark   AADE payment-method mark
 * @param authenticationCode  AADE authentication code
 * @param receptionProviders  providers that received the document
 * @param receptionEmails     e-mail recipients that received the document
 * @param qrUrl               QR code URL
 * @param errors              validation errors
 * @param statusCode          overall outcome
 */
public record AadeResponse(
        Integer index,
        String invoiceUid,
        Long invoiceMark,
        Long classificationMark,
        Long cancellationMark,
        Long paymentMethodMark,
        String authenticationCode,
        ReceptionProviders receptionProviders,
        ReceptionEmails receptionEmails,
        String qrUrl,
        ResponseErrors errors,
        ResponseStatusCode statusCode) {
}
