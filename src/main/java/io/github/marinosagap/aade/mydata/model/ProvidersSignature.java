package io.github.marinosagap.aade.mydata.model;

/**
 * Provider signature block ({@code ProvidersSignature}).
 *
 * <p>Component names keep the XSD capitalisation because they are serialized
 * as XML element names.</p>
 *
 * @param SigningAuthor          the signing author
 * @param Signature              the signature value
 * @param EndToEndReferenceID    the end-to-end reference identifier
 */
public record ProvidersSignature(String SigningAuthor, String Signature, String EndToEndReferenceID) {
}
