package ca.yorku.cssd2101.splitter;

/**
 * Represents the current state of a trip.
 */
public enum TripStatus {
    /** The trip is ongoing. */
    ACTIVE,

    /** The trip has finished but is not fully settled. */
    FINISHED,

    /** All balances have been settled. */
    SETTLED
}