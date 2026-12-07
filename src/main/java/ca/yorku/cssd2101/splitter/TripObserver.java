package ca.yorku.cssd2101.splitter;

import java.util.List;

/**
 * Receives notifications when a trip is finished.
 */
public interface TripObserver {

    /**
     * Notifies the observer of the settlement plan.
     *
     * @param plan the transfers required to settle the trip
     */
    void tripFinished(List<Transfer> plan);
}
