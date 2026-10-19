package io.github.marinosagap.aade.mydata.testing;

import io.github.marinosagap.aade.mydata.model.Address;
import io.github.marinosagap.aade.mydata.model.enums.CountryCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestingSupportTest {

    @Test
    void readsRecordComponentNamesInDeclarationOrder() {
        RecordComponents.assertNames(Address.class, "street", "number", "postalCode", "city");
    }

    @Test
    void readsRealEnumCodes() {
        assertEquals(247, EnumAssertions.codes(CountryCode.class).size());
    }

    @Test
    void missingCodeAccessorFailsLoudly() {
        assertThrows(IllegalStateException.class, () -> EnumAssertions.codes(java.time.DayOfWeek.class));
    }
}
