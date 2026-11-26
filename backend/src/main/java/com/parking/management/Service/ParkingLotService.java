package com.parking.management.Service;

import com.parking.management.Exceptions.BadRequestException;
import com.parking.management.Exceptions.ConflictException;
import com.parking.management.Exceptions.NotFoundException;
import com.parking.management.Entity.ParkingLot;
import com.parking.management.Repository.ParkingLotRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ParkingLotService {
    private static final String DEFAULT_NAME = "Smart Parking";

    private final ParkingLotRepository parkingLotRepository;

    public ParkingLotService(
            ParkingLotRepository parkingLotRepository) {

        this.parkingLotRepository =
                parkingLotRepository;
    }

    public List<ParkingLot> getAllParkingLots() {
        return parkingLotRepository.findAll();
    }

    public ParkingLot getParkingLot(Long id) {

        return parkingLotRepository
                .findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Parking lot " + id + " not found"
                        )
                );
    }

    // The system runs a single parking lot; a second one is refused so the
    // frontend never has to guess which lot is the current one.
    public ParkingLot createParkingLot(ParkingLot newParkingLot) {
        if (parkingLotRepository.count() > 0) {
            throw new ConflictException("A parking lot is already set up");
        }

        ParkingLot parkingLot = new ParkingLot();
        String name = newParkingLot.getName();
        parkingLot.setName(name == null || name.isBlank() ? DEFAULT_NAME : name.trim());
        parkingLot.setLocation(newParkingLot.getLocation());
        applyRates(parkingLot, newParkingLot);

        return parkingLotRepository.save(parkingLot);
    }

    public ParkingLot updateParkingLot(
            Long id,
            ParkingLot updatedParkingLot) {

        ParkingLot parkingLot =
                getParkingLot(id);

        String name = updatedParkingLot.getName();
        if (name != null && !name.isBlank()) {
            parkingLot.setName(name.trim());
        }

        parkingLot.setLocation(
                updatedParkingLot.getLocation()
        );

        applyRates(parkingLot, updatedParkingLot);

        return parkingLotRepository
                .save(parkingLot);
    }

    private void applyRates(ParkingLot target, ParkingLot source) {
        BigDecimal firstHourRate = source.getFirstHourRate();
        if (firstHourRate == null || firstHourRate.signum() < 0) {
            throw new BadRequestException("First hour rate must be 0 or more");
        }

        BigDecimal succeedingHourRate = source.getSucceedingHourRate();
        if (succeedingHourRate == null || succeedingHourRate.signum() < 0) {
            throw new BadRequestException("Succeeding hour rate must be 0 or more");
        }

        Integer overstayAfterHours = source.getOverstayAfterHours();
        if (overstayAfterHours == null || overstayAfterHours < 1) {
            throw new BadRequestException("Overstay limit must be at least 1 hour");
        }

        // getVoidWindowMinutes() falls back to the default when the field was left out.
        int voidWindow = source.getVoidWindowMinutes();
        if (voidWindow < 0 || voidWindow > 1440) {
            throw new BadRequestException(
                    "Attendant void window must be between 0 and 1440 minutes"
            );
        }

        target.setFirstHourRate(firstHourRate);
        target.setSucceedingHourRate(succeedingHourRate);
        target.setOverstayAfterHours(overstayAfterHours);
        target.setVoidWindowMinutes(voidWindow);
    }
}
