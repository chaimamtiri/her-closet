package com.hercloset.repository;

import com.hercloset.model.Closet;

/**
 * Defines the persistence operations for a closet.
 */
public interface ClosetRepository {

    /**
     * Saves the current state of the closet.
     *
     * @param closet the closet to save
     */
    void save(Closet closet);

    /**
     * Loads a previously saved closet.
     * Returns an empty closet if no saved data exists.
     *
     * @return the loaded closet
     */
    Closet load();

    /**
     * Checks whether saved data exists.
     *
     * @return true if saved data exists
     */
    boolean exists();
}