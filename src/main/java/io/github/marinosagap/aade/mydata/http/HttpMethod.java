package io.github.marinosagap.aade.mydata.http;

/**
 * The HTTP methods supported by the myDATA transport.
 *
 * <p>Phase 5 exposes only the methods used by the ERP channel. Additional
 * methods can be added without changing the request model.</p>
 */
public enum HttpMethod {

    /** The HTTP {@code GET} method. */
    GET,

    /** The HTTP {@code POST} method. */
    POST
}
