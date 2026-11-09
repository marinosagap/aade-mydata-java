/**
 * XML codec for the AADE myDATA documents.
 *
 * <p>{@link io.github.marinosagap.aade.mydata.xml.MydataXml} is the only entry
 * point. It writes the nine supported root documents to UTF-8 XML and reads
 * them back with the JDK StAX parser, so no third-party XML or JSON library is
 * needed. Everything else in this package is an implementation detail.</p>
 *
 * <ul>
 *   <li><strong>Writing</strong> &mdash; {@code toXml}, {@code toBytes} and
 *       {@code write} produce compact XML with the namespaces AADE expects.</li>
 *   <li><strong>Reading</strong> &mdash; {@code fromXml}, {@code fromBytes} and
 *       {@code read} map elements to record components by local name and skip
 *       fields they do not know, so a newer AADE release does not break
 *       parsing. {@code fromResponse} additionally unwraps the SOAP/WCF
 *       envelope that live AADE endpoints sometimes return.</li>
 *   <li><strong>Validation</strong> &mdash; opt-in and offline. {@code validate}
 *       and {@code toValidatedBytes} check a document against the XSDs bundled in
 *       the jar and never touch the network.</li>
 * </ul>
 *
 * <p>Failures are unchecked and share the base type
 * {@link io.github.marinosagap.aade.mydata.xml.MydataXmlException}:
 * {@link io.github.marinosagap.aade.mydata.xml.XmlSerializationException},
 * {@link io.github.marinosagap.aade.mydata.xml.XmlDeserializationException}
 * and {@link io.github.marinosagap.aade.mydata.xml.XmlValidationException}.</p>
 *
 * <pre>{@code
 * String xml = MydataXml.toXml(invoicesDoc);
 * MydataXml.validate(invoicesDoc);           // optional, offline
 * ResponseDoc response = MydataXml.fromXml(ResponseDoc.class, responseXml);
 * }</pre>
 */
package io.github.marinosagap.aade.mydata.xml;
