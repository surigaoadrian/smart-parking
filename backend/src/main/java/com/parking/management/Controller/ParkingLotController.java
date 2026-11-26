package com.parking.management.Controller;

import com.parking.management.DTO.SlotLayoutRequest;
import com.parking.management.Entity.ParkingLot;
import com.parking.management.Entity.ParkingSlot;
import com.parking.management.Service.ParkingLotService;
import com.parking.management.Service.ParkingSlotService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parking-lots")
public class ParkingLotController {
    private final ParkingLotService parkingLotService;
    private final ParkingSlotService parkingSlotService;

    public ParkingLotController(
            ParkingLotService parkingLotService,
            ParkingSlotService parkingSlotService) {

        this.parkingLotService = parkingLotService;
        this.parkingSlotService = parkingSlotService;
    }

    // Empty list on a brand-new system: the lot is created from Settings on first save.
    @GetMapping
    public List<ParkingLot> getParkingLots() {
        return parkingLotService.getAllParkingLots();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParkingLot createParkingLot(
            @RequestBody ParkingLot parkingLot) {

        return parkingLotService.createParkingLot(parkingLot);
    }

    @GetMapping("/{id}")
    public ParkingLot getParkingLot(
            @PathVariable Long id) {

        return parkingLotService
                .getParkingLot(id);
    }

    @PutMapping("/{id}")
    public ParkingLot updateParkingLot(
            @PathVariable Long id,
            @RequestBody ParkingLot updatedParkingLot) {

        return parkingLotService
                .updateParkingLot(
                        id,
                        updatedParkingLot
                );
    }

    @PutMapping("/{id}/slots")
    public List<ParkingSlot> updateSlotLayout(
            @PathVariable Long id,
            @RequestBody List<SlotLayoutRequest> layout) {

        return parkingSlotService
                .updateLayout(
                        id,
                        layout
                );
    }
}
