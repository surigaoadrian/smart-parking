package com.parking.management.Service;

import com.parking.management.Exceptions.ConflictException;
import com.parking.management.Exceptions.NotFoundException;
import com.parking.management.Entity.ParkingLot;
import com.parking.management.Entity.Payment;
import com.parking.management.Entity.Staff;
import com.parking.management.Entity.Ticket;
import com.parking.management.Enums.PaymentMethod;
import com.parking.management.Enums.PaymentStatus;
import com.parking.management.Enums.TicketStatus;
import com.parking.management.Repository.PaymentRepository;
import com.parking.management.Repository.TicketRepository;
import com.parking.management.Factory.PaymentProcessor;
import com.parking.management.Factory.PaymentProcessorFactory;
import com.parking.management.Strategy.FeeCalculationStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final TicketRepository ticketRepository;
    private final ParkingSlotService parkingSlotService;
    private final FeeCalculationStrategy feeCalculationStrategy;
    private final PaymentProcessorFactory paymentProcessorFactory;

    public PaymentService(
            PaymentRepository paymentRepository,
            TicketRepository ticketRepository,
            ParkingSlotService parkingSlotService,
            FeeCalculationStrategy feeCalculationStrategy,
            PaymentProcessorFactory paymentProcessorFactory) {

        this.paymentRepository = paymentRepository;
        this.ticketRepository = ticketRepository;
        this.parkingSlotService = parkingSlotService;
        this.feeCalculationStrategy = feeCalculationStrategy;
        this.paymentProcessorFactory = paymentProcessorFactory;
    }

    /**
     * Today's payments, newest first. The consoles poll this every few seconds, so it only
     * loads today's rows; older history is on the admin Reports page.
     */
    public List<Payment> getTodaysPayments() {
        LocalDateTime start = LocalDate.now().atStartOfDay();

        return paymentRepository
                .findByPaymentTimeGreaterThanEqualAndPaymentTimeLessThanOrderByPaymentTimeDesc(
                        start, start.plusDays(1));
    }

    @Transactional
    public Payment processPayment(
            String ticketNumber,
            PaymentMethod paymentMethod,
            Staff processedBy) {

        // 1. Find ticket
        Ticket ticket = ticketRepository
                .lockByTicketNumber(ticketNumber)
                .orElseThrow(() ->
                        new NotFoundException("Ticket " + ticketNumber + " not found")
                );

        // 2. Prevent paying completed tickets
        if (ticket.getStatus() == TicketStatus.COMPLETED) {
            throw new ConflictException(
                    "Ticket " + ticketNumber + " is already paid"
            );
        }

        // 3. Prevent paying voided tickets
        if (ticket.getStatus() == TicketStatus.VOIDED) {
            throw new ConflictException(
                    "Ticket " + ticketNumber + " was voided and cannot be paid"
            );
        }

        // 4. Prevent duplicate payments
        if (paymentRepository
                .findByTicket(ticket)
                .isPresent()) {

            throw new ConflictException(
                    "Payment already exists for ticket " + ticketNumber
            );
        }

        // 5. Get the parking lot
        ParkingLot parkingLot = ticket
                .getParkingSlot()
                .getParkingLot();

        if (parkingLot == null) {
            throw new ConflictException(
                    "This slot is not linked to a parking lot. Check the lot configuration"
            );
        }

        // 6. Use one timestamp for fee calculation,
        // payment time, and exit time
        LocalDateTime paymentTime = LocalDateTime.now();

        // 7. Calculate fee using the configured rates
        BigDecimal amount = calculateFee(
                ticket,
                paymentTime,
                parkingLot
        );

        // 8. Create payment. The factory gives the processor for the chosen
        // method, which makes the receipt number (e.g. RCT-GCS-1A2B3C4D).
        PaymentProcessor processor =
                paymentProcessorFactory.getProcessor(paymentMethod);

        Payment payment = new Payment();

        payment.setReceiptNumber(
                processor.generateReceiptNumber()
        );

        payment.setTicket(ticket);
        payment.setAmount(amount);
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaymentTime(paymentTime);
        payment.setProcessedBy(processedBy);

        Payment savedPayment =
                paymentRepository.save(payment);

        // 9. Complete the ticket
        ticket.setExitTime(paymentTime);
        ticket.setStatus(TicketStatus.COMPLETED);

        ticketRepository.save(ticket);

        // 10. Release the parking slot
        parkingSlotService.releaseSlot(
                ticket.getParkingSlot()
        );

        return savedPayment;
    }

    /**
     * The fee for a stay from entry until endTime (also used by reports for voided tickets).
     * The pricing rule itself lives in the FeeCalculationStrategy (Strategy pattern).
     */
    public BigDecimal calculateFee(
            Ticket ticket,
            LocalDateTime endTime,
            ParkingLot parkingLot) {

        return feeCalculationStrategy.calculateFee(
                ticket.getEntryTime(),
                endTime,
                parkingLot
        );
    }
}
