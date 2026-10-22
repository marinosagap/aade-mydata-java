package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.classification.ExpenseClassification;
import io.github.marinosagap.aade.mydata.model.classification.IncomeClassification;
import io.github.marinosagap.aade.mydata.model.enums.FeesPercentCategory;
import io.github.marinosagap.aade.mydata.model.enums.FuelCode;
import io.github.marinosagap.aade.mydata.model.enums.InvoiceDetailType;
import io.github.marinosagap.aade.mydata.model.enums.MovePurpose;
import io.github.marinosagap.aade.mydata.model.enums.OtherTaxesPercentCategory;
import io.github.marinosagap.aade.mydata.model.enums.RecType;
import io.github.marinosagap.aade.mydata.model.enums.StampDutyPercentCategory;
import io.github.marinosagap.aade.mydata.model.enums.UnitMeasurement;
import io.github.marinosagap.aade.mydata.model.enums.VatCategory;
import io.github.marinosagap.aade.mydata.model.enums.VatExemptionCategory;
import io.github.marinosagap.aade.mydata.model.enums.WithheldPercentCategory;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * One invoice line ({@code invoiceDetails} in the AADE XML schema).
 *
 * <p>Component order matches {@code InvoiceRowType} in schema v2.0.2.
 * {@code TaricNo}, {@code quantity15} and {@code notVAT195} keep their
 * unconventional spelling because the component name is the XML element
 * name.</p>
 *
 * @param lineNumber                     line number
 * @param recType                        special line type
 * @param TaricNo                        tariff (TARIC) code
 * @param itemCode                       item code
 * @param itemDescr                      item description
 * @param fuelCode                       fuel code
 * @param quantity                       quantity
 * @param measurementUnit                measurement unit
 * @param invoiceDetailType              third-party sales marking
 * @param netValue                       net value
 * @param vatCategory                    VAT category
 * @param vatAmount                      VAT amount
 * @param vatExemptionCategory           VAT exemption category
 * @param dienergia                      customs/ship details
 * @param discountOption                 whether a discount applies
 * @param withheldAmount                 withheld amount
 * @param withheldPercentCategory        withheld tax category
 * @param stampDutyAmount                stamp duty amount
 * @param stampDutyPercentCategory       stamp duty category
 * @param feesAmount                     fees amount
 * @param feesPercentCategory            fee category
 * @param otherTaxesPercentCategory      other-tax category
 * @param otherTaxesAmount               other taxes amount
 * @param deductionsAmount               deductions amount
 * @param lineComments                   free-text line comments
 * @param incomeClassification           income classifications for the line
 * @param expensesClassification         expense classifications for the line
 * @param quantity15                     quantity for the 15% special regime
 * @param otherMeasurementUnitQuantity   quantity in the other unit
 * @param otherMeasurementUnitTitle      name of the other measurement unit
 * @param notVAT195                      whether the line is outside VAT article 19.5
 * @param movePurposeLine                movement purpose for this line
 * @param otherMovePurposeLineTitle      free-text movement purpose for this line
 */
public record InvoiceDetails(
        Integer lineNumber,
        RecType recType,
        String TaricNo,
        String itemCode,
        String itemDescr,
        FuelCode fuelCode,
        BigDecimal quantity,
        UnitMeasurement measurementUnit,
        InvoiceDetailType invoiceDetailType,
        BigDecimal netValue,
        VatCategory vatCategory,
        BigDecimal vatAmount,
        VatExemptionCategory vatExemptionCategory,
        Ship dienergia,
        Boolean discountOption,
        BigDecimal withheldAmount,
        WithheldPercentCategory withheldPercentCategory,
        BigDecimal stampDutyAmount,
        StampDutyPercentCategory stampDutyPercentCategory,
        BigDecimal feesAmount,
        FeesPercentCategory feesPercentCategory,
        OtherTaxesPercentCategory otherTaxesPercentCategory,
        BigDecimal otherTaxesAmount,
        BigDecimal deductionsAmount,
        String lineComments,
        List<IncomeClassification> incomeClassification,
        List<ExpenseClassification> expensesClassification,
        BigDecimal quantity15,
        Integer otherMeasurementUnitQuantity,
        String otherMeasurementUnitTitle,
        Boolean notVAT195,
        MovePurpose movePurposeLine,
        String otherMovePurposeLineTitle) {

    public InvoiceDetails {
        incomeClassification = incomeClassification == null ? null : List.copyOf(incomeClassification);
        expensesClassification = expensesClassification == null ? null : List.copyOf(expensesClassification);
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
     * Mutable builder for {@link InvoiceDetails}.
     *
     * <p>Not thread-safe. The builder is reusable; {@link #build()} does not
     * reset it. Lists that are never set remain {@code null}.</p>
     */
    public static final class Builder {

        private Integer lineNumber;
        private RecType recType;
        private String TaricNo;
        private String itemCode;
        private String itemDescr;
        private FuelCode fuelCode;
        private BigDecimal quantity;
        private UnitMeasurement measurementUnit;
        private InvoiceDetailType invoiceDetailType;
        private BigDecimal netValue;
        private VatCategory vatCategory;
        private BigDecimal vatAmount;
        private VatExemptionCategory vatExemptionCategory;
        private Ship dienergia;
        private Boolean discountOption;
        private BigDecimal withheldAmount;
        private WithheldPercentCategory withheldPercentCategory;
        private BigDecimal stampDutyAmount;
        private StampDutyPercentCategory stampDutyPercentCategory;
        private BigDecimal feesAmount;
        private FeesPercentCategory feesPercentCategory;
        private OtherTaxesPercentCategory otherTaxesPercentCategory;
        private BigDecimal otherTaxesAmount;
        private BigDecimal deductionsAmount;
        private String lineComments;
        private List<IncomeClassification> incomeClassification;
        private List<ExpenseClassification> expensesClassification;
        private BigDecimal quantity15;
        private Integer otherMeasurementUnitQuantity;
        private String otherMeasurementUnitTitle;
        private Boolean notVAT195;
        private MovePurpose movePurposeLine;
        private String otherMovePurposeLineTitle;

        private Builder() {
        }

        public Builder lineNumber(Integer lineNumber) {
            this.lineNumber = lineNumber;
            return this;
        }

        public Builder recType(RecType recType) {
            this.recType = recType;
            return this;
        }

        public Builder taricNo(String taricNo) {
            this.TaricNo = taricNo;
            return this;
        }

        public Builder itemCode(String itemCode) {
            this.itemCode = itemCode;
            return this;
        }

        public Builder itemDescr(String itemDescr) {
            this.itemDescr = itemDescr;
            return this;
        }

        public Builder fuelCode(FuelCode fuelCode) {
            this.fuelCode = fuelCode;
            return this;
        }

        public Builder quantity(BigDecimal quantity) {
            this.quantity = quantity;
            return this;
        }

        public Builder measurementUnit(UnitMeasurement measurementUnit) {
            this.measurementUnit = measurementUnit;
            return this;
        }

        public Builder invoiceDetailType(InvoiceDetailType invoiceDetailType) {
            this.invoiceDetailType = invoiceDetailType;
            return this;
        }

        public Builder netValue(BigDecimal netValue) {
            this.netValue = netValue;
            return this;
        }

        public Builder vatCategory(VatCategory vatCategory) {
            this.vatCategory = vatCategory;
            return this;
        }

        public Builder vatAmount(BigDecimal vatAmount) {
            this.vatAmount = vatAmount;
            return this;
        }

        public Builder vatExemptionCategory(VatExemptionCategory vatExemptionCategory) {
            this.vatExemptionCategory = vatExemptionCategory;
            return this;
        }

        public Builder dienergia(Ship dienergia) {
            this.dienergia = dienergia;
            return this;
        }

        public Builder discountOption(Boolean discountOption) {
            this.discountOption = discountOption;
            return this;
        }

        public Builder withheldAmount(BigDecimal withheldAmount) {
            this.withheldAmount = withheldAmount;
            return this;
        }

        public Builder withheldPercentCategory(WithheldPercentCategory withheldPercentCategory) {
            this.withheldPercentCategory = withheldPercentCategory;
            return this;
        }

        public Builder stampDutyAmount(BigDecimal stampDutyAmount) {
            this.stampDutyAmount = stampDutyAmount;
            return this;
        }

        public Builder stampDutyPercentCategory(StampDutyPercentCategory stampDutyPercentCategory) {
            this.stampDutyPercentCategory = stampDutyPercentCategory;
            return this;
        }

        public Builder feesAmount(BigDecimal feesAmount) {
            this.feesAmount = feesAmount;
            return this;
        }

        public Builder feesPercentCategory(FeesPercentCategory feesPercentCategory) {
            this.feesPercentCategory = feesPercentCategory;
            return this;
        }

        public Builder otherTaxesPercentCategory(OtherTaxesPercentCategory otherTaxesPercentCategory) {
            this.otherTaxesPercentCategory = otherTaxesPercentCategory;
            return this;
        }

        public Builder otherTaxesAmount(BigDecimal otherTaxesAmount) {
            this.otherTaxesAmount = otherTaxesAmount;
            return this;
        }

        public Builder deductionsAmount(BigDecimal deductionsAmount) {
            this.deductionsAmount = deductionsAmount;
            return this;
        }

        public Builder lineComments(String lineComments) {
            this.lineComments = lineComments;
            return this;
        }

        public Builder addIncomeClassification(IncomeClassification value) {
            Objects.requireNonNull(value, "value");
            if (incomeClassification == null) {
                incomeClassification = new ArrayList<>();
            }
            incomeClassification.add(value);
            return this;
        }

        public Builder incomeClassification(List<IncomeClassification> values) {
            this.incomeClassification =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        public Builder addExpenseClassification(ExpenseClassification value) {
            Objects.requireNonNull(value, "value");
            if (expensesClassification == null) {
                expensesClassification = new ArrayList<>();
            }
            expensesClassification.add(value);
            return this;
        }

        public Builder expensesClassification(List<ExpenseClassification> values) {
            this.expensesClassification =
                    new ArrayList<>(Objects.requireNonNull(values, "values"));
            return this;
        }

        public Builder quantity15(BigDecimal quantity15) {
            this.quantity15 = quantity15;
            return this;
        }

        public Builder otherMeasurementUnitQuantity(Integer otherMeasurementUnitQuantity) {
            this.otherMeasurementUnitQuantity = otherMeasurementUnitQuantity;
            return this;
        }

        public Builder otherMeasurementUnitTitle(String otherMeasurementUnitTitle) {
            this.otherMeasurementUnitTitle = otherMeasurementUnitTitle;
            return this;
        }

        public Builder notVat195(Boolean notVAT195) {
            this.notVAT195 = notVAT195;
            return this;
        }

        public Builder movePurposeLine(MovePurpose movePurposeLine) {
            this.movePurposeLine = movePurposeLine;
            return this;
        }

        public Builder otherMovePurposeLineTitle(String otherMovePurposeLineTitle) {
            this.otherMovePurposeLineTitle = otherMovePurposeLineTitle;
            return this;
        }

        /**
         * Builds an immutable {@link InvoiceDetails}.
         *
         * @return the invoice line
         */
        public InvoiceDetails build() {
            return new InvoiceDetails(lineNumber, recType, TaricNo, itemCode,
                    itemDescr, fuelCode, quantity, measurementUnit,
                    invoiceDetailType, netValue, vatCategory, vatAmount,
                    vatExemptionCategory, dienergia, discountOption,
                    withheldAmount, withheldPercentCategory, stampDutyAmount,
                    stampDutyPercentCategory, feesAmount, feesPercentCategory,
                    otherTaxesPercentCategory, otherTaxesAmount, deductionsAmount,
                    lineComments, incomeClassification, expensesClassification,
                    quantity15, otherMeasurementUnitQuantity,
                    otherMeasurementUnitTitle, notVAT195, movePurposeLine,
                    otherMovePurposeLineTitle);
        }
    }
}
