package io.github.marinosagap.aade.mydata.http;

/**
 * The ERP-channel credentials issued by AADE.
 *
 * <p>Both values are required, must not be blank and must contain printable
 * ASCII only. The validation prevents a caller from injecting an additional
 * HTTP header and keeps every value acceptable to
 * {@link java.net.http.HttpRequest.Builder#header}.</p>
 *
 * <p>The subscription key is a secret. {@link #toString()} redacts it; do not
 * log the record through a mechanism that bypasses {@code toString()}.</p>
 *
 * @param userId          the AADE user id
 * @param subscriptionKey the AADE subscription key
 */
public record MydataCredentials(String userId, String subscriptionKey) {

    /**
     * Validates the credentials.
     *
     * @param userId          the AADE user id
     * @param subscriptionKey the AADE subscription key
     * @throws IllegalArgumentException if either value is blank or contains a
     *                                  character outside printable ASCII
     */
    public MydataCredentials {
        userId = HeaderValues.requireNonBlank(userId, "userId");
        subscriptionKey = HeaderValues.requireNonBlank(
                subscriptionKey, "subscriptionKey");
    }

    /**
     * Returns the credentials with the subscription key redacted.
     *
     * @return a safe representation
     */
    @Override
    public String toString() {
        return "MydataCredentials[userId=" + userId
                + ", subscriptionKey=***]";
    }
}
