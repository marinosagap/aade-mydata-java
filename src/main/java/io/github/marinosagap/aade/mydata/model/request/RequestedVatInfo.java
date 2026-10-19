package io.github.marinosagap.aade.mydata.model.request;

import java.util.List;

/**
 * VAT information response ({@code RequestVatInfoResponse}).
 *
 * @param continuationToken paging cursor, or {@code null} on the last page
 * @param VatInfo           the VAT rows, or {@code null} when omitted
 */
public record RequestedVatInfo(ContinuationToken continuationToken, List<InvoiceVatDetail> VatInfo) {

    public RequestedVatInfo {
        VatInfo = VatInfo == null ? null : List.copyOf(VatInfo);
    }
}
