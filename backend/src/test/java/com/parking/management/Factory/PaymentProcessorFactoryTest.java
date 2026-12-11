package com.parking.management.Factory;

import com.parking.management.Enums.PaymentMethod;
import com.parking.management.Exceptions.BadRequestException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentProcessorFactoryTest {
    private final PaymentProcessorFactory factory = new PaymentProcessorFactory(List.of(
            new CashPaymentProcessor(), new GCashPaymentProcessor(), new CardPaymentProcessor()));

    @Test
    void returnsTheProcessorForEachMethod() {
        for (PaymentMethod method : PaymentMethod.values()) {
            assertEquals(method, factory.getProcessor(method).getMethod());
        }
    }

    @Test
    void receiptNumberShowsThePaymentMethod() {
        assertTrue(factory.getProcessor(PaymentMethod.CASH).generateReceiptNumber().matches("RCT-CSH-[0-9A-F]{8}"));
        assertTrue(factory.getProcessor(PaymentMethod.GCASH).generateReceiptNumber().matches("RCT-GCS-[0-9A-F]{8}"));
        assertTrue(factory.getProcessor(PaymentMethod.CARD).generateReceiptNumber().matches("RCT-CRD-[0-9A-F]{8}"));
    }

    @Test
    void unsupportedMethodIsRejected() {
        PaymentProcessorFactory cashOnly = new PaymentProcessorFactory(List.of(new CashPaymentProcessor()));
        assertThrows(BadRequestException.class, () -> cashOnly.getProcessor(PaymentMethod.CARD));
    }
}
