package io.github.marinosagap.aade.mydata.xml;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WcfUnwrapperTest {

    private static final String WCF_NS = "http://schemas.microsoft.com/2003/10/Serialization/";

    /**
     * A received-book answer for a long period carries more than 100,000
     * escaped tags (&lt; and &gt;). The JDK's default JAXP limits (JDK 24 and
     * later ship {@code jdk.xml.maxGeneralEntitySizeLimit=100000}) count the
     * text the predefined entities produce, so the wrapper must lift them.
     */
    @Test
    void unwrapsADocumentLargerThanTheJdkDefaultEntityLimit() {
        String inner = largeDocument(12_000);
        String wrapped = "<string xmlns=\"" + WCF_NS + "\">" + escape(inner) + "</string>";

        String unwrapped = WcfUnwrapper.unwrap(wrapped.getBytes(StandardCharsets.UTF_8));

        assertEquals(inner, unwrapped);
    }

    @Test
    void unwrapsALargeDocumentInsideASoapEnvelope() {
        String inner = largeDocument(12_000);
        String wrapped = "<s:Envelope xmlns:s=\"http://schemas.xmlsoap.org/soap/envelope/\"><s:Body>"
                + "<string xmlns=\"" + WCF_NS + "\">" + escape(inner) + "</string>"
                + "</s:Body></s:Envelope>";

        String unwrapped = WcfUnwrapper.unwrap(wrapped.getBytes(StandardCharsets.UTF_8));

        assertEquals(inner, unwrapped);
    }

    @Test
    void stillRefusesADocumentWithADtd() {
        String withDtd = "<!DOCTYPE string [<!ENTITY a \"aaaa\">]>"
                + "<string xmlns=\"" + WCF_NS + "\">&a;</string>";

        assertThrows(XmlDeserializationException.class,
                () -> WcfUnwrapper.unwrap(withDtd.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void returnsNullForADocumentThatIsNotWrapped() {
        assertNull(WcfUnwrapper.unwrap("<RequestedDoc/>".getBytes(StandardCharsets.UTF_8)));
    }

    /**
     * A document whose escaped form carries about {@code invoices * 13}
     * predefined entity references; the JDK limit counts those references
     * (each yields one character), not the length of the text.
     */
    private static String largeDocument(int invoices) {
        // LF only: an XML parser turns CR LF into LF, which would make the
        // round trip unequal for a reason unrelated to the entity limit.
        StringBuilder xml = new StringBuilder("<RequestedDoc>\n");
        for (int i = 0; i < invoices; i++) {
            xml.append("<invoice><mark>").append(400000000000000L + i)
                    .append("</mark><name>A &amp; B</name></invoice>\n");
        }
        return xml.append("</RequestedDoc>").toString();
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
