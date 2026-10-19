package io.github.marinosagap.aade.mydata.model;

import io.github.marinosagap.aade.mydata.model.enums.PaymentMethodType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentMethodsTest {

    @Test
    void detailComponentNamesMatchXsdOrder() {
        assertArrayEquals(new String[]{
                "type", "amount", "paymentMethodInfo", "tipAmount", "transactionId", "tid",
                "ProvidersSignature", "ECRToken"},
                AddressTest.names(PaymentMethodDetail.class));
    }

    @Test
    void wrapperUsesSingularElementName() {
        assertArrayEquals(new String[]{"paymentMethodDetails"},
                AddressTest.names(PaymentMethods.class));
        assertArrayEquals(new Class<?>[]{List.class},
                AddressTest.types(PaymentMethods.class));
    }

    @Test
    void detailComponentTypesMatchXsd() {
        assertArrayEquals(new Class<?>[]{
                PaymentMethodType.class, BigDecimal.class, String.class,
                BigDecimal.class, String.class, String.class,
                ProvidersSignature.class, ECRToken.class},
                AddressTest.types(PaymentMethodDetail.class));
    }

    @Test
    void wrapperDefensivelyCopies() {
        var list = new ArrayList<>(List.of(new PaymentMethodDetail(
                PaymentMethodType.CASH, new BigDecimal("10.00"), null, null, null, null,
                null, null)));
        var w = new PaymentMethods(list);
        list.clear();
        assertEquals(1, w.paymentMethodDetails().size());
        assertThrows(UnsupportedOperationException.class,
                () -> w.paymentMethodDetails().clear());
    }

    @Test
    void wrapperKeepsNullAsNull() {
        assertNull(new PaymentMethods(null).paymentMethodDetails());
    }
}
