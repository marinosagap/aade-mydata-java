package io.github.marinosagap.aade.mydata.model;

/**
 * Provider signature block ({@code ProvidersSignature}).
 *
 * <p>Component names keep the XSD capitalisation because they are serialized
 * as XML element names.</p>
 *
 * @param SigningAuthor          the signing author
 * @param Signature              the signature value
 * @param EndToEndReferenceID    the end-to-end reference identifier
 */
public record ProvidersSignature(String SigningAuthor, String Signature, String EndToEndReferenceID) {

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link ProvidersSignature}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private String SigningAuthor;
        private String Signature;
        private String EndToEndReferenceID;

        private Builder() {
        }

        public Builder signingAuthor(String signingAuthor) {
            this.SigningAuthor = signingAuthor;
            return this;
        }

        public Builder signature(String signature) {
            this.Signature = signature;
            return this;
        }

        public Builder endToEndReferenceId(String endToEndReferenceId) {
            this.EndToEndReferenceID = endToEndReferenceId;
            return this;
        }

        /**
         * Builds an immutable {@link ProvidersSignature}.
         *
         * @return the provider signature
         */
        public ProvidersSignature build() {
            return new ProvidersSignature(SigningAuthor, Signature, EndToEndReferenceID);
        }
    }
}
