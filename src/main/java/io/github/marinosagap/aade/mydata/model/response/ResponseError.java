package io.github.marinosagap.aade.mydata.model.response;

/**
 * One validation error ({@code ErrorType}).
 *
 * <p>Order follows the XSD: {@code message} precedes {@code code}.</p>
 *
 * @param message the human-readable message
 * @param code    the AADE error code
 */
public record ResponseError(String message, String code) {
}
