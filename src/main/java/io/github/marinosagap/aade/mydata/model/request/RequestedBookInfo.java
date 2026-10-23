package io.github.marinosagap.aade.mydata.model.request;

import java.util.List;

/**
 * Income or expense summary response ({@code RequestedBookInfo}).
 *
 * @param continuationToken paging cursor, or {@code null} on the last page
 * @param bookInfo          the summary rows, or {@code null} when omitted
 */
public record RequestedBookInfo(
        ContinuationToken continuationToken,
        List<BookInfo> bookInfo) {

    public RequestedBookInfo {
        bookInfo = bookInfo == null ? null : List.copyOf(bookInfo);
    }
}
