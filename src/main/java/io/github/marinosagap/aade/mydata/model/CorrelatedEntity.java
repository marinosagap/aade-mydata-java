package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.EntityType;

/**
 * Another entity correlated with the invoice ({@code otherCorrelatedEntities}).
 *
 * @param type       role of the entity
 * @param entityData the entity's party data
 */
public record CorrelatedEntity(EntityType type, Party entityData) {
}
