package com.parking.management.Factory;

import com.parking.management.Enums.PaymentMethod;
import org.springframework.stereotype.Component;

/** Paid through the GCash e-wallet. */
@Component
public class GCashPaymentProcessor extends PaymentProcessor {

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.GCASH;
    }

    @Override
    protected String getReceiptCode() {
        return "GCS";
    }
}
