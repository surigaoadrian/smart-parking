package com.parking.management.Factory;

import com.parking.management.Enums.PaymentMethod;
import org.springframework.stereotype.Component;

/** Cash paid at the exit booth. */
@Component
public class CashPaymentProcessor extends PaymentProcessor {

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.CASH;
    }

    @Override
    protected String getReceiptCode() {
        return "CSH";
    }
}
