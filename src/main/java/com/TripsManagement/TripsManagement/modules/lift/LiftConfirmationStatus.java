package com.TripsManagement.TripsManagement.modules.lift;

/**
 * Status of a daily lift confirmation
 */
public enum LiftConfirmationStatus {
    /**
     * Awaiting client response
     */
    PENDING,

    /**
     * Client confirmed they need the lift
     */
    CONFIRMED,

    /**
     * Client cancelled after confirming
     */
    CANCELLED,

    /**
     * Client confirmed but didn't show up
     */
    NO_SHOW,

    /**
     * Lift was completed successfully
     */
    COMPLETED
}
