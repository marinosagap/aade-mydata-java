package io.github.marinosagap.aade.mydata.model.request;

import java.util.List;

/**
 * E3 information response ({@code RequestE3InfoResponse}).
 *
 * @param continuationToken paging cursor, or {@code null} on the last page
 * @param E3Info            the E3 rows, or {@code null} when omitted
 */
public record RequestedE3Info(ContinuationToken continuationToken, List<InvoiceE3Detail> E3Info) {

    public RequestedE3Info {
        E3Info = E3Info == null ? null : List.copyOf(E3Info);
    }
}
