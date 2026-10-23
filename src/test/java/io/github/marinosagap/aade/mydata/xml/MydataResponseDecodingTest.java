package io.github.marinosagap.aade.mydata.xml;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.marinosagap.aade.mydata.model.request.RequestedDoc;
import org.junit.jupiter.api.Test;

class MydataResponseDecodingTest {

    private static final String WCF_NAMESPACE =
            "http://schemas.microsoft.com/2003/10/Serialization/";
    private static final String INVOICE_NAMESPACE =
            "http://www.aade.gr/myDATA/invoice/v1.0";

    private static final RequestedDoc EMPTY_DOCUMENT =
            new RequestedDoc(null, null, null, null, null, null);

    @Test
    void fromResponseUnwrapsAWcfString() {
        String wrapped = wcfString(MydataXml.toXml(EMPTY_DOCUMENT));

        assertEquals(EMPTY_DOCUMENT,
                MydataXml.fromResponse(RequestedDoc.class, wrapped.getBytes(UTF_8)));
    }

    @Test
    void fromResponseUnwrapsASoapBodyString() {
        String wrapped = """
                <soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/">
                    <soap:Body>
                        <string xmlns="%s">%s</string>
                    </soap:Body>
                </soap:Envelope>
                """.formatted(WCF_NAMESPACE,
                escapeXml(MydataXml.toXml(EMPTY_DOCUMENT)));

        assertEquals(EMPTY_DOCUMENT,
                MydataXml.fromResponse(RequestedDoc.class, wrapped.getBytes(UTF_8)));
    }

    @Test
    void fromResponseMatchesTheResponseRootByLocalName() {
        String xml = MydataXml.toXml(EMPTY_DOCUMENT)
                .replace("xmlns=\"" + INVOICE_NAMESPACE + "\"",
                        "xmlns=\"urn:changed-namespace\"");

        assertEquals(EMPTY_DOCUMENT,
                MydataXml.fromResponse(RequestedDoc.class, xml.getBytes(UTF_8)));
    }

    @Test
    void fromResponseStillRejectsAnUnexpectedRootName() {
        String xml = MydataXml.toXml(EMPTY_DOCUMENT)
                .replace("<RequestedDoc", "<NotRequestedDoc")
                .replace("</RequestedDoc>", "</NotRequestedDoc>");

        XmlDeserializationException failure = assertThrows(
                XmlDeserializationException.class,
                () -> MydataXml.fromResponse(RequestedDoc.class, xml.getBytes(UTF_8)));

        assertTrue(failure.getMessage().contains("RequestedDoc"), failure.getMessage());
        assertTrue(failure.getMessage().contains("NotRequestedDoc"), failure.getMessage());
    }

    @Test
    void fromBytesRemainsStrictAboutWcfWrapping() {
        String wrapped = wcfString(MydataXml.toXml(EMPTY_DOCUMENT));

        assertThrows(XmlDeserializationException.class,
                () -> MydataXml.fromBytes(RequestedDoc.class, wrapped.getBytes(UTF_8)));
    }

    private static String wcfString(String innerXml) {
        return "<?xml version=\"1.0\" encoding=\"utf-8\"?><string xmlns=\""
                + WCF_NAMESPACE + "\">" + escapeXml(innerXml) + "</string>";
    }

    private static String escapeXml(String xml) {
        return xml.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
