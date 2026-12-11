package com.parking.management.Factory;

import com.parking.management.Enums.PaymentMethod;

import java.util.UUID;

/**
 * Handles what differs between payment methods. Each method (cash, GCash, card)
 * has its own subclass; PaymentProcessorFactory picks the right one.
 */
public abstract class PaymentProcessor {

    /** The payment method this processor handles. */
    public abstract PaymentMethod getMethod();

    /** Short code printed on the receipt number, e.g. "CSH" for cash. */
    protected abstract String getReceiptCode();

    /** A receipt number that shows how the fee was paid, e.g. RCT-CSH-1A2B3C4D. */
    public String generateReceiptNumber() {
        String random = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "RCT-" + getReceiptCode() + "-" + random;
    }
}
