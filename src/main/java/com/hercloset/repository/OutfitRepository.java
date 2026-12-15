package com.hercloset.repository;

import com.hercloset.model.Closet;
import com.hercloset.service.OutfitManager;

/**
 * Defines persistence operations for outfits.
 *
 * Implementations are responsible for storing
 * and restoring outfits and their associated
 * clothing item references.
 */
public interface OutfitRepository {

    /**
     * Saves all outfits managed by the given manager.
     *
     * @param outfitManager the outfit manager to save
     */
    void save(OutfitManager outfitManager);

    /**
     * Restores previously saved outfits.
     *
     * Clothing items are retrieved from the existing
     * closet using their unique identifiers.
     *
     * If no saved data exists, an empty manager
     * is returned.
     *
     * @param closet the existing wardrobe
     * @return the restored outfit manager
     */
    OutfitManager load(Closet closet);

    /**
     * Checks whether saved outfit data exists.
     *
     * @return true if saved data exists
     */
    boolean exists();
}