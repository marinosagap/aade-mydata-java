package io.github.marinosagap.aade.mydata.model;

/**
 * ECR token block ({@code ECRToken}).
 *
 * <p>Component names keep the XSD capitalisation because they are serialized
 * as XML element names.</p>
 *
 * @param SigningAuthor the signing author
 * @param SessionNumber the ECR session number
 */
public record ECRToken(String SigningAuthor, String SessionNumber) {
}
