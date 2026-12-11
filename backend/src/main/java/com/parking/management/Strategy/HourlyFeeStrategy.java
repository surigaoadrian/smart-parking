package com.parking.management.Strategy;

import com.parking.management.Entity.ParkingLot;
import com.parking.management.Exceptions.ConflictException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * The lot's pricing rule: the first hour at the first-hour rate, every hour after
 * that at the succeeding-hour rate. Any partial hour counts as a full hour, and the
 * minimum charge is always the first hour.
 */
@Component
public class HourlyFeeStrategy implements FeeCalculationStrategy {

    @Override
    public BigDecimal calculateFee(LocalDateTime entryTime, LocalDateTime exitTime, ParkingLot parkingLot) {
        BigDecimal firstHourRate = parkingLot.getFirstHourRate();
        BigDecimal succeedingHourRate = parkingLot.getSucceedingHourRate();

        if (firstHourRate == null || succeedingHourRate == null) {
            throw new ConflictException("Parking rates are not configured. Set them in Settings");
        }

        long minutes = Duration.between(entryTime, exitTime).toMinutes();
        long hours = (long) Math.ceil(minutes / 60.0);

        if (hours <= 1) {
            return firstHourRate;
        }

        BigDecimal succeedingCharge = succeedingHourRate.multiply(BigDecimal.valueOf(hours - 1));
        return firstHourRate.add(succeedingCharge);
    }
}
