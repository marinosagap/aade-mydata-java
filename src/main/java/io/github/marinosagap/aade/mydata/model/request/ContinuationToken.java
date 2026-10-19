package io.github.marinosagap.aade.mydata.model.request;

/**
 * Paging cursor returned by myDATA book requests.
 *
 * @param nextPartitionKey the next partition key
 * @param nextRowKey       the next row key
 */
public record ContinuationToken(String nextPartitionKey, String nextRowKey) {
}
