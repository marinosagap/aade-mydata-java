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
import java.util.List;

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
}
