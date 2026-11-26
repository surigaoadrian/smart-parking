package com.parking.management.Service;

import com.parking.management.Entity.Vehicle;
import com.parking.management.Enums.VehicleType;
import com.parking.management.Repository.VehicleRepository;
import org.springframework.stereotype.Service;

@Service
public class VehicleService {
    private final VehicleRepository vehicleRepository;

    public VehicleService(
            VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    // Locks the vehicle row (call inside a transaction). A brand-new plate entered twice at
    // once hits the unique plate constraint instead, which is reported as a 409.
    // The type follows the latest entry, so a plate first entered with the wrong type is corrected.
    public Vehicle getOrCreateVehicle(
            String plateNumber,
            VehicleType vehicleType) {

        return vehicleRepository
                .lockByPlateNumber(plateNumber)
                .map(vehicle -> {
                    vehicle.setVehicleType(vehicleType);
                    return vehicle;
                })
                .orElseGet(() -> {
                    Vehicle vehicle = new Vehicle();

                    vehicle.setPlateNumber(plateNumber);
                    vehicle.setVehicleType(vehicleType);

                    return vehicleRepository.saveAndFlush(vehicle);
                });
    }
}
