package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.EntityType;

/**
 * Another entity correlated with the invoice ({@code otherCorrelatedEntities}).
 *
 * @param type       role of the entity
 * @param entityData the entity's party data
 */
public record CorrelatedEntity(EntityType type, Party entityData) {

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link CorrelatedEntity}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it.</p>
     */
    public static final class Builder {

        private EntityType type;
        private Party entityData;

        private Builder() {
        }

        public Builder type(EntityType type) {
            this.type = type;
            return this;
        }

        public Builder entityData(Party entityData) {
            this.entityData = entityData;
            return this;
        }

        /**
         * Builds an immutable {@link CorrelatedEntity}.
         *
         * @return the correlated entity
         */
        public CorrelatedEntity build() {
            return new CorrelatedEntity(type, entityData);
        }
    }
}
