package com.parking.management.Enums;

/**
 * The life of a parking ticket:
 * ACTIVE (car is parked) -> COMPLETED (paid and left) or VOIDED (cancelled with a reason).
 */
public enum TicketStatus {
    ACTIVE,
    COMPLETED,
    VOIDED
}
