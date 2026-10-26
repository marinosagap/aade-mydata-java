package io.github.marinosagap.aade.mydata.model.enums;

import io.github.marinosagap.aade.mydata.testing.EnumAssertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class MappingEnumsTest {

    @Test
    void transmissionFailureCodes() {
        EnumAssertions.assertCodes(TransmissionFailure.class, 1, 2, 3, 4);
    }

    @Test
    void entityTypeCodes() {
        EnumAssertions.assertCodes(EntityType.class, 1, 2, 3, 4, 5, 6);
    }

    @Test
    void transactionModeCodesCoverTheSchemaAndTheLiveZero() {
        EnumAssertions.assertCodes(TransactionMode.class, 1, 2, 0);
        assertThrows(IllegalArgumentException.class, () -> TransactionMode.fromCode(3));
    }
}
