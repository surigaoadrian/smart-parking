package com.parking.management.Repository;

import com.parking.management.Entity.ParkingSlot;
import com.parking.management.Enums.SlotStatus;
import com.parking.management.Enums.SlotType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ParkingSlotRepository extends JpaRepository<ParkingSlot, Long> {
    List<ParkingSlot> findByStatus(SlotStatus status);
    List<ParkingSlot> findBySlotType(SlotType slotType);

    List<ParkingSlot> findByActiveTrue();

    List<ParkingSlot> findByStatusAndActiveTrue(SlotStatus status);

    Optional<ParkingSlot> findFirstByStatusAndSlotType(
            SlotStatus status,
            SlotType slotType
    );

    Optional<ParkingSlot> findBySlotNumber(String slotNumber);

    // Locking reads (SELECT ... FOR UPDATE) used when a slot is about to change, so two
    // concurrent entries, or an entry and a layout save, can never act on the same slot.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ParkingSlot> findFirstByStatusAndSlotTypeAndActiveTrueOrderByIdAsc(
            SlotStatus status,
            SlotType slotType
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ParkingSlot s where s.slotNumber = :slotNumber")
    Optional<ParkingSlot> lockBySlotNumber(String slotNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from ParkingSlot s")
    List<ParkingSlot> lockAll();
}
