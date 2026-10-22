package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.CountryCode;
import io.github.marinosagap.aade.mydata.model.enums.EntityType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PartyBuilderTest {

    private static final Address ADDRESS =
            new Address("Ermou", "1", "10563", "Athens");
    private static final Address DELIVERY_ADDRESS =
            new Address("Stadiou", "2", "10564", "Athens");
    private static final Issuer ISSUER = new Issuer(
            "123456789", CountryCode.GR, 1, "Issuer AE", ADDRESS,
            "DOC-1", "SUP-1", CountryCode.GR);
    private static final Counterpart COUNTERPART = new Counterpart(
            "987654321", CountryCode.GR, 0, "Counterpart AE", ADDRESS,
            "DOC-2", "SUP-2", CountryCode.GR);
    private static final Ship SHIP = new Ship(
            "APP-1", LocalDate.of(2026, 1, 2), "DOY", "SHIP-1");

    @Test
    void addressMapsAllComponents() {
        Address built = Address.builder()
                .street("Ermou")
                .number("1")
                .postalCode("10563")
                .city("Athens")
                .build();

        assertEquals(ADDRESS, built);
    }

    @Test
    void issuerMapsAllComponents() {
        Issuer built = Issuer.builder()
                .vatNumber("123456789")
                .country(CountryCode.GR)
                .branch(1)
                .name("Issuer AE")
                .address(ADDRESS)
                .documentIdNo("DOC-1")
                .supplyAccountNo("SUP-1")
                .countryDocumentId(CountryCode.GR)
                .build();

        assertEquals(ISSUER, built);
    }

    @Test
    void counterpartMapsAllComponents() {
        Counterpart built = Counterpart.builder()
                .vatNumber("987654321")
                .country(CountryCode.GR)
                .branch(0)
                .name("Counterpart AE")
                .address(ADDRESS)
                .documentIdNo("DOC-2")
                .supplyAccountNo("SUP-2")
                .countryDocumentId(CountryCode.GR)
                .build();

        assertEquals(COUNTERPART, built);
    }

    @Test
    void correlatedEntityMapsAllComponents() {
        CorrelatedEntity built = CorrelatedEntity.builder()
                .type(EntityType.OTHER_CORRELATED_ENTITIES)
                .entityData(ISSUER)
                .build();

        assertEquals(new CorrelatedEntity(EntityType.OTHER_CORRELATED_ENTITIES, ISSUER), built);
    }

    @Test
    void otherDeliveryNoteHeaderMapsAllComponents() {
        OtherDeliveryNoteHeader built = OtherDeliveryNoteHeader.builder()
                .loadingAddress(ADDRESS)
                .deliveryAddress(DELIVERY_ADDRESS)
                .startShippingBranch(1)
                .completeShippingBranch(2)
                .build();

        assertEquals(new OtherDeliveryNoteHeader(ADDRESS, DELIVERY_ADDRESS, 1, 2), built);
    }

    @Test
    void shipMapsAllComponents() {
        Ship built = Ship.builder()
                .applicationId("APP-1")
                .applicationDate(LocalDate.of(2026, 1, 2))
                .doy("DOY")
                .shipId("SHIP-1")
                .build();

        assertEquals(SHIP, built);
    }

    @Test
    void emptyBuildersLeaveAllComponentsNull() {
        assertEquals(new Address(null, null, null, null), Address.builder().build());
        assertEquals(new Issuer(null, null, null, null, null, null, null, null),
                Issuer.builder().build());
        assertEquals(new Counterpart(null, null, null, null, null, null, null, null),
                Counterpart.builder().build());
        assertEquals(new CorrelatedEntity(null, null), CorrelatedEntity.builder().build());
        assertEquals(new OtherDeliveryNoteHeader(null, null, null, null),
                OtherDeliveryNoteHeader.builder().build());
        assertEquals(new Ship(null, null, null, null), Ship.builder().build());
    }

    @Test
    void omittedOptionalFieldsStayNull() {
        Issuer built = Issuer.builder()
                .vatNumber("123456789")
                .country(CountryCode.GR)
                .name("Issuer AE")
                .address(ADDRESS)
                .build();

        assertNull(built.branch());
        assertNull(built.documentIdNo());
        assertNull(built.supplyAccountNo());
        assertNull(built.countryDocumentId());
    }

    @Test
    void buildTwiceProducesEqualRecords() {
        var address = Address.builder()
                .street("Ermou").number("1").postalCode("10563").city("Athens");
        assertEquals(address.build(), address.build());

        var issuer = Issuer.builder()
                .vatNumber("123456789").country(CountryCode.GR).branch(1)
                .name("Issuer AE").address(ADDRESS).documentIdNo("DOC-1")
                .supplyAccountNo("SUP-1").countryDocumentId(CountryCode.GR);
        assertEquals(issuer.build(), issuer.build());

        var counterpart = Counterpart.builder()
                .vatNumber("987654321").country(CountryCode.GR).branch(0)
                .name("Counterpart AE").address(ADDRESS).documentIdNo("DOC-2")
                .supplyAccountNo("SUP-2").countryDocumentId(CountryCode.GR);
        assertEquals(counterpart.build(), counterpart.build());

        var correlated = CorrelatedEntity.builder()
                .type(EntityType.OTHER_CORRELATED_ENTITIES).entityData(ISSUER);
        assertEquals(correlated.build(), correlated.build());

        var delivery = OtherDeliveryNoteHeader.builder()
                .loadingAddress(ADDRESS).deliveryAddress(DELIVERY_ADDRESS)
                .startShippingBranch(1).completeShippingBranch(2);
        assertEquals(delivery.build(), delivery.build());

        var ship = Ship.builder()
                .applicationId("APP-1").applicationDate(LocalDate.of(2026, 1, 2))
                .doy("DOY").shipId("SHIP-1");
        assertEquals(ship.build(), ship.build());
    }

    @Test
    void buildersCanBeReusedWithoutChangingEarlierResults() {
        var address = Address.builder()
                .street("Ermou").number("1").postalCode("10563").city("Athens");
        Address firstAddress = address.build();
        address.street("Other");
        assertEquals(ADDRESS, firstAddress);

        var issuer = Issuer.builder()
                .vatNumber("123456789").country(CountryCode.GR).branch(1)
                .name("Issuer AE").address(ADDRESS).documentIdNo("DOC-1")
                .supplyAccountNo("SUP-1").countryDocumentId(CountryCode.GR);
        Issuer firstIssuer = issuer.build();
        issuer.name("Other");
        assertEquals(ISSUER, firstIssuer);

        var counterpart = Counterpart.builder()
                .vatNumber("987654321").country(CountryCode.GR).branch(0)
                .name("Counterpart AE").address(ADDRESS).documentIdNo("DOC-2")
                .supplyAccountNo("SUP-2").countryDocumentId(CountryCode.GR);
        Counterpart firstCounterpart = counterpart.build();
        counterpart.name("Other");
        assertEquals(COUNTERPART, firstCounterpart);

        var correlated = CorrelatedEntity.builder()
                .type(EntityType.OTHER_CORRELATED_ENTITIES).entityData(ISSUER);
        CorrelatedEntity firstCorrelated = correlated.build();
        correlated.type(EntityType.SENDER);
        assertEquals(new CorrelatedEntity(EntityType.OTHER_CORRELATED_ENTITIES, ISSUER),
                firstCorrelated);

        var delivery = OtherDeliveryNoteHeader.builder()
                .loadingAddress(ADDRESS).deliveryAddress(DELIVERY_ADDRESS)
                .startShippingBranch(1).completeShippingBranch(2);
        OtherDeliveryNoteHeader firstDelivery = delivery.build();
        delivery.startShippingBranch(3);
        assertEquals(new OtherDeliveryNoteHeader(ADDRESS, DELIVERY_ADDRESS, 1, 2),
                firstDelivery);

        var ship = Ship.builder()
                .applicationId("APP-1").applicationDate(LocalDate.of(2026, 1, 2))
                .doy("DOY").shipId("SHIP-1");
        Ship firstShip = ship.build();
        ship.shipId("SHIP-2");
        assertEquals(SHIP, firstShip);
    }
}
