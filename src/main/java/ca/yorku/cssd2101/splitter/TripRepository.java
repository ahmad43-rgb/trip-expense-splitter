package ca.yorku.cssd2101.splitter;

import java.io.IOException;

/**
 * Defines operations for saving and loading a trip.
 */
public interface TripRepository {

    /**
     * Saves a trip.
     *
     * @param trip the trip to save
     * @throws IOException if saving fails
     */
    void save(TripLedger trip) throws IOException;

    /**
     * Loads a trip.
     *
     * @return the loaded trip
     * @throws IOException if loading fails
     */
    TripLedger load() throws IOException;
}