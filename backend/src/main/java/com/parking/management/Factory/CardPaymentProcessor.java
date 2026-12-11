package com.parking.management.Factory;

import com.parking.management.Enums.PaymentMethod;
import org.springframework.stereotype.Component;

/** Paid by debit or credit card. */
@Component
public class CardPaymentProcessor extends PaymentProcessor {

    @Override
    public PaymentMethod getMethod() {
        return PaymentMethod.CARD;
    }

    @Override
    protected String getReceiptCode() {
        return "CRD";
    }
}
