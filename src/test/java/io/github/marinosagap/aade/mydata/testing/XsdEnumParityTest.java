package io.github.marinosagap.aade.mydata.testing;

import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.ExpenseClassificationType;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationCategory;
import io.github.marinosagap.aade.mydata.model.enums.IncomeClassificationType;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.InputStream;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

class XsdEnumParityTest {

    private static Document xsd() throws Exception {
        try (InputStream in = XsdEnumParityTest.class.getResourceAsStream(
                "/io/github/marinosagap/aade/mydata/xsd/v2.0.2/SimpleTypes-v2.0.2.xsd")) {
            var factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            return factory.newDocumentBuilder().parse(in);
        }
    }

    private static Set<String> enumValues(Document doc, String simpleTypeName) {
        NodeList types = doc.getElementsByTagNameNS("http://www.w3.org/2001/XMLSchema", "simpleType");
        for (int i = 0; i < types.getLength(); i++) {
            Element t = (Element) types.item(i);
            if (!simpleTypeName.equals(t.getAttribute("name"))) {
                continue;
            }
            Set<String> out = new TreeSet<>();
            NodeList enums = t.getElementsByTagNameNS("http://www.w3.org/2001/XMLSchema", "enumeration");
            for (int j = 0; j < enums.getLength(); j++) {
                out.add(((Element) enums.item(j)).getAttribute("value"));
            }
            return out;
        }
        throw new IllegalStateException("missing simpleType " + simpleTypeName);
    }

    @Test
    void classificationEnumsMatchXsd() throws Exception {
        Document doc = xsd();
        assertEquals(enumValues(doc, "IncomeClassificationValueType"),
                codes(IncomeClassificationType.class));
        assertEquals(enumValues(doc, "IncomeClassificationCategoryType"),
                codes(IncomeClassificationCategory.class));
        assertEquals(enumValues(doc, "ExpensesClassificationValueType"),
                codes(ExpenseClassificationType.class));
        assertEquals(enumValues(doc, "ExpensesClassificationCategoryType"),
                codes(ExpenseClassificationCategory.class));
    }

    @Test
    void existingEnumsMatchXsd() throws Exception {
        Document doc = xsd();
        assertEquals(enumValues(doc, "InvoiceType"),
                codes(io.github.marinosagap.aade.mydata.model.enums.InvoiceType.class));
        assertEquals(enumValues(doc, "CountryType"),
                codes(io.github.marinosagap.aade.mydata.model.enums.CountryCode.class));
        assertEquals(enumValues(doc, "CurrencyType"),
                codes(io.github.marinosagap.aade.mydata.model.enums.CurrencyCode.class));
        assertEquals(enumValues(doc, "FuelCodes"),
                codes(io.github.marinosagap.aade.mydata.model.enums.FuelCode.class));
    }

    private static Set<String> codes(Class<? extends Enum<?>> type) {
        Set<String> out = new TreeSet<>();
        for (Object c : EnumAssertions.codes(type)) {
            out.add(String.valueOf(c));
        }
        return out;
    }
}
