package com.parking.management.Strategy;

import com.parking.management.Entity.ParkingLot;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Strategy pattern: one way of turning a parking stay into a fee.
 * PaymentService only knows this interface, so a different pricing rule
 * (flat rate, daily maximum, per vehicle type...) can be added as a new class
 * without changing the payment code.
 */
public interface FeeCalculationStrategy {

    /** The fee for a stay from entryTime until exitTime, using the lot's rates. */
    BigDecimal calculateFee(LocalDateTime entryTime, LocalDateTime exitTime, ParkingLot parkingLot);
}
