package io.github.marinosagap.aade.mydata.model;

/**
 * ECR token block ({@code ECRToken}).
 *
 * <p>Component names keep the XSD capitalisation because they are serialized
 * as XML element names.</p>
 *
 * @param SigningAuthor the signing author
 * @param SessionNumber the ECR session number
 */
public record ECRToken(String SigningAuthor, String SessionNumber) {

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link ECRToken}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private String SigningAuthor;
        private String SessionNumber;

        private Builder() {
        }

        public Builder signingAuthor(String signingAuthor) {
            this.SigningAuthor = signingAuthor;
            return this;
        }

        public Builder sessionNumber(String sessionNumber) {
            this.SessionNumber = sessionNumber;
            return this;
        }

        /**
         * Builds an immutable {@link ECRToken}.
         *
         * @return the ECR token
         */
        public ECRToken build() {
            return new ECRToken(SigningAuthor, SessionNumber);
        }
    }
}
