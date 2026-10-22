package io.github.marinosagap.aade.mydata.model.classification;

import io.github.marinosagap.aade.mydata.model.enums.TransactionMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Income classification of a single invoice ({@code InvoiceIncomeClassificationType}).
 *
 * <p>{@code transactionMode} and the detail list are a schema choice, but the
 * record accepts both; validity is enforced later, when the document is built.</p>
 *
 * @param invoiceMark                          the invoice mark
 * @param classificationMark                   the existing classification mark, when amending
 * @param entityVatNumber                      the entity VAT number
 * @param transactionMode                      recipient acceptance/rejection mode
 * @param invoicesIncomeClassificationDetails  per-line classifications
 */
public record InvoiceIncomeClassification(
        Long invoiceMark,
        Long classificationMark,
        String entityVatNumber,
        TransactionMode transactionMode,
        List<InvoiceIncomeClassificationDetail> invoicesIncomeClassificationDetails) {

    public InvoiceIncomeClassification {
        invoicesIncomeClassificationDetails = invoicesIncomeClassificationDetails == null
                ? null : List.copyOf(invoicesIncomeClassificationDetails);
    }

    /**
     * Returns a new builder.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Mutable builder for {@link InvoiceIncomeClassification}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. A list that is never set remains {@code null}.</p>
     */
    public static final class Builder {

        private Long invoiceMark;
        private Long classificationMark;
        private String entityVatNumber;
        private TransactionMode transactionMode;
        private List<InvoiceIncomeClassificationDetail> invoicesIncomeClassificationDetails;

        private Builder() {
        }

        public Builder invoiceMark(Long invoiceMark) {
            this.invoiceMark = invoiceMark;
            return this;
        }

        public Builder classificationMark(Long classificationMark) {
            this.classificationMark = classificationMark;
            return this;
        }

        public Builder entityVatNumber(String entityVatNumber) {
            this.entityVatNumber = entityVatNumber;
            return this;
        }

        public Builder transactionMode(TransactionMode transactionMode) {
            this.transactionMode = transactionMode;
            return this;
        }

        public Builder addInvoicesIncomeClassificationDetail(
                InvoiceIncomeClassificationDetail value) {
            Objects.requireNonNull(value, "value");
            if (invoicesIncomeClassificationDetails == null) {
                invoicesIncomeClassificationDetails = new ArrayList<>();
            }
            invoicesIncomeClassificationDetails.add(value);
            return this;
        }

        public Builder invoicesIncomeClassificationDetails(
                List<InvoiceIncomeClassificationDetail> values) {
            this.invoicesIncomeClassificationDetails =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        /**
         * Builds an immutable {@link InvoiceIncomeClassification}.
         *
         * @return the invoice income classification
         */
        public InvoiceIncomeClassification build() {
            return new InvoiceIncomeClassification(invoiceMark, classificationMark,
                    entityVatNumber, transactionMode,
                    invoicesIncomeClassificationDetails);
        }
    }
}
