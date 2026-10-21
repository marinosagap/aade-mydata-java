package io.github.marinosagap.aade.mydata.http;

import java.net.URI;
import java.time.Duration;
import java.util.Objects;

/**
 * Immutable configuration for the ERP-channel HTTP client.
 *
 * <p>Use {@link #builder()} to create a configuration. The environment and
 * credentials are required; the base URI is optional and defaults to the
 * environment URI. Both timeouts default to ten seconds for the connection and
 * sixty seconds for the request.</p>
 *
 * <p>The canonical constructor validates every component, including a direct
 * record construction that bypasses the builder. The credentials are redacted
 * by {@link MydataCredentials#toString()}, so {@link #toString()} is safe to
 * print.</p>
 *
 * @param environment    the AADE environment, never {@code null}
 * @param credentials    the ERP-channel credentials, never {@code null}
 * @param baseUri        the base URI, normalised to end with {@code /}
 * @param connectTimeout the connection timeout for a library-owned client
 * @param requestTimeout the timeout applied to every request
 */
public record MydataConfig(
        MydataEnvironment environment,
        MydataCredentials credentials,
        URI baseUri,
        Duration connectTimeout,
        Duration requestTimeout) {

    /**
     * Validates and normalises the configuration.
     *
     * @throws NullPointerException     if a component is {@code null}
     * @throws IllegalArgumentException if a timeout is not strictly positive
     *                                  or the base URI is not an absolute
     *                                  HTTP(S) URI without user-info, query or
     *                                  fragment
     */
    public MydataConfig {
        environment = Objects.requireNonNull(environment, "environment");
        credentials = Objects.requireNonNull(credentials, "credentials");
        baseUri = normaliseBaseUri(baseUri);
        connectTimeout = requirePositive(connectTimeout, "connectTimeout");
        requestTimeout = requirePositive(requestTimeout, "requestTimeout");
    }

    /**
     * Creates a new configuration builder.
     *
     * @return a builder with the default timeouts
     */
    public static Builder builder() {
        return new Builder();
    }

    private static Duration requirePositive(Duration value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isZero() || value.isNegative()) {
            throw new IllegalArgumentException(name + " must be positive");
        }
        return value;
    }

    private static URI normaliseBaseUri(URI value) {
        Objects.requireNonNull(value, "baseUri");
        if (!value.isAbsolute()) {
            throw new IllegalArgumentException("baseUri must be absolute");
        }
        String scheme = value.getScheme();
        if (scheme == null
                || (!scheme.equalsIgnoreCase("http")
                && !scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException(
                    "baseUri must use the http or https scheme");
        }
        if (value.getRawUserInfo() != null
                || value.getRawQuery() != null
                || value.getRawFragment() != null) {
            throw new IllegalArgumentException(
                    "baseUri must not contain user-info, query or fragment");
        }
        if (value.getHost() == null) {
            throw new IllegalArgumentException("baseUri must have a host");
        }
        URI normalised = value.normalize();
        String text = normalised.toString();
        if (!text.endsWith("/")) {
            text += "/";
        }
        return URI.create(text);
    }

    /**
     * Builds an immutable {@link MydataConfig}.
     *
     * <p>The builder is mutable only until {@link #build()} returns; the
     * resulting configuration is immutable and thread-safe.</p>
     */
    public static final class Builder {

        private MydataEnvironment environment;
        private MydataCredentials credentials;
        private URI baseUri;
        private Duration connectTimeout = Duration.ofSeconds(10);
        private Duration requestTimeout = Duration.ofSeconds(60);

        private Builder() {
        }

        /**
         * Sets the required AADE environment.
         *
         * @param environment the environment
         * @return this builder
         */
        public Builder environment(MydataEnvironment environment) {
            this.environment = Objects.requireNonNull(environment, "environment");
            return this;
        }

        /**
         * Sets the required credentials.
         *
         * @param credentials the credentials
         * @return this builder
         */
        public Builder credentials(MydataCredentials credentials) {
            this.credentials = Objects.requireNonNull(credentials, "credentials");
            return this;
        }

        /**
         * Sets the required credentials from their values.
         *
         * @param userId          the AADE user id
         * @param subscriptionKey the AADE subscription key
         * @return this builder
         * @throws IllegalArgumentException if either value is invalid
         */
        public Builder credentials(String userId, String subscriptionKey) {
            return credentials(new MydataCredentials(userId, subscriptionKey));
        }

        /**
         * Overrides the environment base URI.
         *
         * <p>The URI must be absolute, use {@code http} or {@code https}, have
         * a host and contain no user-info, query or fragment. It is normalised
         * to end with {@code /}. This is primarily useful for loopback mock
         * servers and gateways.</p>
         *
         * @param baseUri the base URI override
         * @return this builder
         */
        public Builder baseUri(URI baseUri) {
            this.baseUri = Objects.requireNonNull(baseUri, "baseUri");
            return this;
        }

        /**
         * Sets the timeout for the {@code HttpClient} the library creates.
         *
         * <p>This value cannot change an injected client.</p>
         *
         * @param connectTimeout the connection timeout, strictly positive
         * @return this builder
         */
        public Builder connectTimeout(Duration connectTimeout) {
            this.connectTimeout = Objects.requireNonNull(
                    connectTimeout, "connectTimeout");
            return this;
        }

        /**
         * Sets the timeout applied to every request.
         *
         * @param requestTimeout the request timeout, strictly positive
         * @return this builder
         */
        public Builder requestTimeout(Duration requestTimeout) {
            this.requestTimeout = Objects.requireNonNull(
                    requestTimeout, "requestTimeout");
            return this;
        }

        /**
         * Builds the configuration.
         *
         * @return an immutable configuration
         * @throws IllegalArgumentException if the environment or credentials
         *                                  are missing, or a value is invalid
         */
        public MydataConfig build() {
            if (environment == null) {
                throw new IllegalArgumentException("environment is required");
            }
            if (credentials == null) {
                throw new IllegalArgumentException("credentials are required");
            }
            URI effectiveBaseUri = baseUri != null
                    ? baseUri
                    : environment.baseUri();
            return new MydataConfig(
                    environment,
                    credentials,
                    effectiveBaseUri,
                    connectTimeout,
                    requestTimeout);
        }
    }
}
