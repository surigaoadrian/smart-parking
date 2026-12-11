package com.parking.management.Strategy;

import com.parking.management.Entity.ParkingLot;
import com.parking.management.Exceptions.ConflictException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HourlyFeeStrategyTest {
    private final FeeCalculationStrategy strategy = new HourlyFeeStrategy();
    private final LocalDateTime entry = LocalDateTime.of(2026, 12, 1, 8, 0);

    private ParkingLot lot(String firstHour, String succeedingHour) {
        ParkingLot lot = new ParkingLot();
        lot.setFirstHourRate(firstHour == null ? null : new BigDecimal(firstHour));
        lot.setSucceedingHourRate(succeedingHour == null ? null : new BigDecimal(succeedingHour));
        return lot;
    }

    @Test
    void shortStayPaysTheFirstHourRate() {
        assertEquals(new BigDecimal("40"), strategy.calculateFee(entry, entry.plusMinutes(10), lot("40", "20")));
    }

    @Test
    void exactlyOneHourPaysTheFirstHourRate() {
        assertEquals(new BigDecimal("40"), strategy.calculateFee(entry, entry.plusHours(1), lot("40", "20")));
    }

    @Test
    void partialHourCountsAsAFullHour() {
        // 1 h 1 min = 2 hours: 40 + 20
        assertEquals(new BigDecimal("60"), strategy.calculateFee(entry, entry.plusMinutes(61), lot("40", "20")));
    }

    @Test
    void longStayAddsTheSucceedingRatePerHour() {
        // 3 h 30 min = 4 hours: 40 + 3 x 20
        assertEquals(new BigDecimal("100"), strategy.calculateFee(entry, entry.plusMinutes(210), lot("40", "20")));
    }

    @Test
    void missingRatesAreRejected() {
        assertThrows(ConflictException.class,
                () -> strategy.calculateFee(entry, entry.plusHours(2), lot(null, "20")));
    }
}
