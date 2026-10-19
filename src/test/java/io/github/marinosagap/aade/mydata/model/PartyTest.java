package io.github.marinosagap.aade.mydata.model;

import org.junit.jupiter.api.Test;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import io.github.marinosagap.aade.mydata.model.enums.CountryCode;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartyTest {

    static String[] names(Class<?> type) {
        return Arrays.stream(type.getRecordComponents())
                .map(RecordComponent::getName)
                .toArray(String[]::new);
    }

    static Class<?>[] types(Class<?> type) {
        return Arrays.stream(type.getRecordComponents())
                .map(RecordComponent::getType)
                .toArray(Class<?>[]::new);
    }

    @Test
    void issuerAndCounterpartDeclareIdenticalComponents() {
        assertArrayEquals(names(Issuer.class), names(Counterpart.class));
        assertArrayEquals(types(Issuer.class), types(Counterpart.class));
    }

    @Test
    void componentNamesMatchXsdOrder() {
        assertArrayEquals(
                new String[]{"vatNumber", "country", "branch", "name", "address",
                        "documentIdNo", "supplyAccountNo", "countryDocumentId"},
                names(Issuer.class));
    }

    @Test
    void issuerComponentTypesMatchXsd() {
        assertArrayEquals(new Class<?>[]{
                String.class, CountryCode.class, Integer.class, String.class,
                Address.class, String.class, String.class, CountryCode.class},
                types(Issuer.class));
    }

    @Test
    void isSealedAndPermitsExactlyBoth() {
        assertTrue(Party.class.isSealed());
        assertEquals(Set.of(Issuer.class, Counterpart.class),
                Set.copyOf(Arrays.asList(Party.class.getPermittedSubclasses())));
    }

    @Test
    void permitsNullOptionals() {
        var p = new Issuer(null, null, null, null, null, null, null, null);
        assertDoesNotThrow(p::hashCode);
    }
}
