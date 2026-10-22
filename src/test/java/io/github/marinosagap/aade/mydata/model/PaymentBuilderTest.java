package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.PaymentMethodType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentBuilderTest {

    private static final ProvidersSignature PROVIDERS_SIGNATURE =
            new ProvidersSignature("Author", "Signature", "E2E-1");
    private static final ECRToken ECR_TOKEN = new ECRToken("Author", "Session-1");
    private static final PaymentMethodDetail PAYMENT_DETAIL = new PaymentMethodDetail(
            PaymentMethodType.POS, BigDecimal.TEN, "Info", BigDecimal.ONE,
            "TX-1", "TID-1", PROVIDERS_SIGNATURE, ECR_TOKEN);
    private static final PaymentMethods PAYMENT_METHODS =
            new PaymentMethods(List.of(PAYMENT_DETAIL));
    private static final InvoicePaymentMethod INVOICE_PAYMENT_METHOD =
            new InvoicePaymentMethod(100L, 99L, "123456789", List.of(PAYMENT_DETAIL));
    private static final PaymentMethodsDoc PAYMENT_DOC =
            new PaymentMethodsDoc(List.of(INVOICE_PAYMENT_METHOD));

    private static PaymentMethodDetail.Builder fullPaymentDetailBuilder() {
        return PaymentMethodDetail.builder()
                .type(PaymentMethodType.POS)
                .amount(BigDecimal.TEN)
                .paymentMethodInfo("Info")
                .tipAmount(BigDecimal.ONE)
                .transactionId("TX-1")
                .tid("TID-1")
                .providersSignature(PROVIDERS_SIGNATURE)
                .ecrToken(ECR_TOKEN);
    }

    @Test
    void providersSignatureMapsAllComponents() {
        ProvidersSignature built = ProvidersSignature.builder()
                .signingAuthor("Author")
                .signature("Signature")
                .endToEndReferenceId("E2E-1")
                .build();

        assertEquals(PROVIDERS_SIGNATURE, built);
    }

    @Test
    void ecrTokenMapsAllComponents() {
        ECRToken built = ECRToken.builder()
                .signingAuthor("Author")
                .sessionNumber("Session-1")
                .build();

        assertEquals(ECR_TOKEN, built);
    }

    @Test
    void paymentMethodDetailMapsAllComponents() {
        assertEquals(PAYMENT_DETAIL, fullPaymentDetailBuilder().build());
    }

    @Test
    void paymentMethodsMapsAllComponents() {
        PaymentMethods built = PaymentMethods.builder()
                .addPaymentMethodDetail(PAYMENT_DETAIL)
                .build();

        assertEquals(PAYMENT_METHODS, built);
    }

    @Test
    void invoicePaymentMethodMapsAllComponents() {
        InvoicePaymentMethod built = InvoicePaymentMethod.builder()
                .invoiceMark(100L)
                .paymentMethodMark(99L)
                .entityVatNumber("123456789")
                .addPaymentMethodDetail(PAYMENT_DETAIL)
                .build();

        assertEquals(INVOICE_PAYMENT_METHOD, built);
    }

    @Test
    void paymentDocumentMapsAllComponents() {
        PaymentMethodsDoc built = PaymentMethodsDoc.builder()
                .addPaymentMethod(INVOICE_PAYMENT_METHOD)
                .build();

        assertEquals(PAYMENT_DOC, built);
    }

    @Test
    void paymentMethodDetailUsesLowerCamelForXsdNames() {
        PaymentMethodDetail built = fullPaymentDetailBuilder().build();

        assertEquals(PROVIDERS_SIGNATURE, built.ProvidersSignature());
        assertEquals(ECR_TOKEN, built.ECRToken());
    }

    @Test
    void paymentListSettersCopyTheirInputs() {
        var details = new ArrayList<>(List.of(PAYMENT_DETAIL));
        var invoiceDetails = new ArrayList<>(List.of(PAYMENT_DETAIL));
        var invoices = new ArrayList<>(List.of(INVOICE_PAYMENT_METHOD));

        PaymentMethods paymentMethods = PaymentMethods.builder()
                .paymentMethodDetails(details).build();
        InvoicePaymentMethod invoicePaymentMethod = InvoicePaymentMethod.builder()
                .paymentMethodDetails(invoiceDetails).build();
        PaymentMethodsDoc doc = PaymentMethodsDoc.builder()
                .paymentMethods(invoices).build();

        details.clear();
        invoiceDetails.clear();
        invoices.clear();

        assertEquals(List.of(PAYMENT_DETAIL), paymentMethods.paymentMethodDetails());
        assertEquals(List.of(PAYMENT_DETAIL),
                invoicePaymentMethod.paymentMethodDetails());
        assertEquals(List.of(INVOICE_PAYMENT_METHOD), doc.paymentMethods());
    }

    @Test
    void paymentListSettersRejectNullLists() {
        assertThrows(NullPointerException.class,
                () -> PaymentMethods.builder().paymentMethodDetails(null));
        assertThrows(NullPointerException.class,
                () -> InvoicePaymentMethod.builder().paymentMethodDetails(null));
        assertThrows(NullPointerException.class,
                () -> PaymentMethodsDoc.builder().paymentMethods(null));
    }

    @Test
    void paymentAddMethodsRejectNullElements() {
        assertThrows(NullPointerException.class,
                () -> PaymentMethods.builder().addPaymentMethodDetail(null));
        assertThrows(NullPointerException.class,
                () -> InvoicePaymentMethod.builder().addPaymentMethodDetail(null));
        assertThrows(NullPointerException.class,
                () -> PaymentMethodsDoc.builder().addPaymentMethod(null));
    }

    @Test
    void emptyBuildersLeaveAllComponentsNull() {
        assertEquals(new ProvidersSignature(null, null, null),
                ProvidersSignature.builder().build());
        assertEquals(new ECRToken(null, null), ECRToken.builder().build());
        assertEquals(new PaymentMethodDetail(null, null, null, null, null, null, null, null),
                PaymentMethodDetail.builder().build());
        assertEquals(new PaymentMethods(null), PaymentMethods.builder().build());
        assertEquals(new InvoicePaymentMethod(null, null, null, null),
                InvoicePaymentMethod.builder().build());
        assertEquals(new PaymentMethodsDoc(null), PaymentMethodsDoc.builder().build());
    }

    @Test
    void buildTwiceProducesEqualRecords() {
        var providersSignature = ProvidersSignature.builder()
                .signingAuthor("Author").signature("Signature")
                .endToEndReferenceId("E2E-1");
        assertEquals(providersSignature.build(), providersSignature.build());

        var ecrToken = ECRToken.builder()
                .signingAuthor("Author").sessionNumber("Session-1");
        assertEquals(ecrToken.build(), ecrToken.build());

        var detail = fullPaymentDetailBuilder();
        assertEquals(detail.build(), detail.build());

        var methods = PaymentMethods.builder().addPaymentMethodDetail(PAYMENT_DETAIL);
        assertEquals(methods.build(), methods.build());

        var invoiceMethod = InvoicePaymentMethod.builder()
                .invoiceMark(100L).paymentMethodMark(99L)
                .entityVatNumber("123456789").addPaymentMethodDetail(PAYMENT_DETAIL);
        assertEquals(invoiceMethod.build(), invoiceMethod.build());

        var doc = PaymentMethodsDoc.builder().addPaymentMethod(INVOICE_PAYMENT_METHOD);
        assertEquals(doc.build(), doc.build());
    }

    @Test
    void paymentBuildersCanBeReusedWithoutChangingEarlierResults() {
        var providersSignature = ProvidersSignature.builder()
                .signingAuthor("Author").signature("Signature")
                .endToEndReferenceId("E2E-1");
        ProvidersSignature firstProvidersSignature = providersSignature.build();
        providersSignature.signature("Other");
        assertEquals(PROVIDERS_SIGNATURE, firstProvidersSignature);

        var ecrToken = ECRToken.builder()
                .signingAuthor("Author").sessionNumber("Session-1");
        ECRToken firstEcrToken = ecrToken.build();
        ecrToken.sessionNumber("Session-2");
        assertEquals(ECR_TOKEN, firstEcrToken);

        var detail = fullPaymentDetailBuilder();
        PaymentMethodDetail firstDetail = detail.build();
        detail.tid("TID-2");
        assertEquals(PAYMENT_DETAIL, firstDetail);

        var methods = PaymentMethods.builder().addPaymentMethodDetail(PAYMENT_DETAIL);
        PaymentMethods firstMethods = methods.build();
        methods.addPaymentMethodDetail(PAYMENT_DETAIL);
        assertEquals(PAYMENT_METHODS, firstMethods);

        var invoiceMethod = InvoicePaymentMethod.builder()
                .invoiceMark(100L).paymentMethodMark(99L)
                .entityVatNumber("123456789").addPaymentMethodDetail(PAYMENT_DETAIL);
        InvoicePaymentMethod firstInvoiceMethod = invoiceMethod.build();
        invoiceMethod.invoiceMark(101L);
        assertEquals(INVOICE_PAYMENT_METHOD, firstInvoiceMethod);

        var doc = PaymentMethodsDoc.builder().addPaymentMethod(INVOICE_PAYMENT_METHOD);
        PaymentMethodsDoc firstDoc = doc.build();
        doc.addPaymentMethod(INVOICE_PAYMENT_METHOD);
        assertEquals(PAYMENT_DOC, firstDoc);
    }
}