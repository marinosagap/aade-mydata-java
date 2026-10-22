package io.github.marinosagap.aade.mydata.http;

/**
 * A typed failure returned by a myDATA endpoint call.
 *
 * <p>Every failure carries the original immutable {@link MydataResponse}, so a
 * caller can inspect the status, headers and body even after the failure has
 * been classified. The three permitted variants cover a non-API HTTP failure,
 * an AADE {@code ResponseDoc} error and a malformed or unexpected successful
 * response.</p>
 *
 * <p>Failure messages never include credentials, request headers or request
 * bodies.</p>
 */
public sealed interface MydataFailure
        permits MydataHttpFailure, MydataApiFailure, MydataProtocolFailure {

    /**
     * Returns the original HTTP response.
     *
     * @return the response, never {@code null}
     */
    MydataResponse response();

    /**
     * Returns a short diagnostic message.
     *
     * @return the message, never {@code null}
     */
    String message();
}
