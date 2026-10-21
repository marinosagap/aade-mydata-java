package io.github.marinosagap.aade.mydata.http;

import java.net.URI;
import java.util.Objects;

/**
 * The AADE myDATA environments supported by the ERP channel.
 *
 * <p>The environment is required configuration. There is deliberately no
 * default, so a caller cannot send production traffic by omitting a field.</p>
 */
public enum MydataEnvironment {

    /**
     * The AADE development environment at
     * {@code https://mydataapidev.aade.gr/}.
     */
    TEST(URI.create("https://mydataapidev.aade.gr/")),

    /**
     * The AADE production environment at
     * {@code https://mydatapi.aade.gr/myDATA/}.
     */
    PRODUCTION(URI.create("https://mydatapi.aade.gr/myDATA/"));

    private final URI baseUri;

    MydataEnvironment(URI baseUri) {
        this.baseUri = Objects.requireNonNull(baseUri, "baseUri");
    }

    /**
     * Returns the base URI of this environment, always ending with {@code /}.
     *
     * @return the environment base URI
     */
    public URI baseUri() {
        return baseUri;
    }
}
