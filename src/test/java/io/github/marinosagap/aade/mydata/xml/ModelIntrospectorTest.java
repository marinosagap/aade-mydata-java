package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.AadeBookInvoice;
import io.github.marinosagap.aade.mydata.model.Counterpart;
import io.github.marinosagap.aade.mydata.model.InvoiceDetails;
import io.github.marinosagap.aade.mydata.model.InvoiceHeader;
import io.github.marinosagap.aade.mydata.model.InvoiceSummary;
import io.github.marinosagap.aade.mydata.model.Issuer;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassification;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelIntrospectorTest {

    @Test
    void invoiceHeaderHasThirtyOneComponentsInDeclarationOrder() {
        RecordModel model = ModelIntrospector.model(InvoiceHeader.class);

        assertEquals(31, model.components().size());
        assertEquals("series", model.components().get(0).name());
        assertEquals(7, indexOf(model, "correlatedInvoices"));
        assertEquals(16, indexOf(model, "otherCorrelatedEntities"));
        assertEquals(21, indexOf(model, "multipleConnectedMarks"));
    }

    @Test
    void componentsAreAlsoAvailableByName() {
        RecordModel model = ModelIntrospector.model(InvoiceHeader.class);

        assertNotNull(model.byName().get("series"));
        assertEquals("series", model.byName().get("series").name());
        assertEquals(model.components().size(), model.byName().size());
    }

    @Test
    void listOfLongsIsALongList() {
        ComponentModel component =
                ModelIntrospector.model(InvoiceHeader.class).byName().get("correlatedInvoices");

        assertTrue(component.list());
        assertEquals(List.class, component.rawType());
        assertEquals(Long.class, component.elementType());
        assertEquals(ValueKind.LONG, component.kind());
    }

    @Test
    void listOfRecordsIsARecordList() {
        ComponentModel component = ModelIntrospector.model(InvoiceDetails.class)
                .byName().get("incomeClassification");

        assertTrue(component.list());
        assertEquals(IncomeClassification.class, component.elementType());
        assertEquals(ValueKind.RECORD, component.kind());
    }

    @Test
    void decimalComponentIsABigDecimal() {
        ComponentModel component = ModelIntrospector.model(InvoiceSummary.class)
                .byName().get("totalNetValue");

        assertFalse(component.list());
        assertEquals(BigDecimal.class, component.rawType());
        assertEquals(ValueKind.BIG_DECIMAL, component.kind());
    }

    @Test
    void issuerComponentIsAParty() {
        ComponentModel component = ModelIntrospector.model(AadeBookInvoice.class)
                .byName().get("issuer");

        assertEquals(ValueKind.PARTY, component.kind());
    }

    @Test
    void numericEnumCodeIsItsNumber() {
        assertEquals(1, ModelIntrospector.enumCode(VatCategory.STANDARD_24));
    }

    @Test
    void textualEnumCodeIsItsText() {
        assertEquals("E3_561_001",
                ModelIntrospector.enumCode(IncomeClassificationType.E3_561_001));
    }

    @Test
    void numericEnumIsParsedFromItsCode() {
        assertEquals(VatCategory.STANDARD_24,
                ModelIntrospector.parseEnum(VatCategory.class, "1"));
    }

    @Test
    void textualEnumIsParsedFromItsCode() {
        assertEquals(IncomeClassificationType.E3_561_001,
                ModelIntrospector.parseEnum(IncomeClassificationType.class, "E3_561_001"));
    }

    @Test
    void unknownEnumCodeIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ModelIntrospector.parseEnum(VatCategory.class, "99"));
    }

    @Test
    void counterpartIsTheOnlyDistinctParty() {
        assertEquals(Issuer.class, ModelIntrospector.partyImplementation("issuer"));
        assertEquals(Counterpart.class, ModelIntrospector.partyImplementation("counterpart"));
        assertEquals(Issuer.class, ModelIntrospector.partyImplementation("entityData"));
        assertEquals(Issuer.class, ModelIntrospector.partyImplementation("anythingElse"));
    }

    private static int indexOf(RecordModel model, String componentName) {
        for (int index = 0; index < model.components().size(); index++) {
            if (componentName.equals(model.components().get(index).name())) {
                return index;
            }
        }
        throw new AssertionError("No component named " + componentName);
    }
}
