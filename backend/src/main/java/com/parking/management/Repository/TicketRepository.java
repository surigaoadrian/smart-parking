package com.parking.management.Repository;

import com.parking.management.Entity.Staff;
import com.parking.management.Entity.Ticket;
import com.parking.management.Enums.TicketStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findByTicketNumber(String ticketNumber);

    // Used by payment and void so the two can't both succeed on one ticket.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Ticket t where t.ticketNumber = :ticketNumber")
    Optional<Ticket> lockByTicketNumber(String ticketNumber);

    List<Ticket> findByStatus(TicketStatus status);

    boolean existsByVehicle_PlateNumberAndStatus(String plateNumber, TicketStatus status);

    long countByIssuedByOrVoidedBy(Staff issuedBy, Staff voidedBy);

    // Tickets issued in a period (start inclusive, end exclusive).
    List<Ticket> findByEntryTimeGreaterThanEqualAndEntryTimeLessThan(LocalDateTime start, LocalDateTime end);

    // Voided tickets store the void time in exitTime.
    List<Ticket> findByStatusAndExitTimeGreaterThanEqualAndExitTimeLessThanOrderByExitTimeDesc(
            TicketStatus status, LocalDateTime start, LocalDateTime end);
}
