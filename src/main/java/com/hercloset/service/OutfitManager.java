package com.hercloset.service;

import com.hercloset.model.Occasion;
import com.hercloset.model.Outfit;
import com.hercloset.model.Season;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Manages the user's collection of outfits.
 */
public class OutfitManager {

    private final Map<UUID, Outfit> outfits;
    private final OutfitValidator validator;

    /**
     * Creates a manager with the default validator.
     */
    public OutfitManager() {
        this(new OutfitValidator());
    }

    /**
     * Creates a manager with an injected validator.
     */
    public OutfitManager(OutfitValidator validator) {

        this.validator = Objects.requireNonNull(validator);
        this.outfits = new LinkedHashMap<>();
    }

    /**
     * Validates and adds an outfit.
     */
    public boolean addOutfit(Outfit outfit) {

        Objects.requireNonNull(outfit);

        validator.validate(outfit);

        return outfits.putIfAbsent(
                outfit.getId(),
                outfit
        ) == null;
    }

    /**
     * Removes an outfit using its identifier.
     */
    public boolean removeOutfit(UUID id) {

        Objects.requireNonNull(id);

        return outfits.remove(id) != null;
    }

    /**
     * Finds an outfit by its identifier.
     */
    public Optional<Outfit> findById(UUID id) {

        Objects.requireNonNull(id);

        return Optional.ofNullable(outfits.get(id));
    }

    /**
     * Searches outfits by name.
     * The search is case insensitive.
     */
    public List<Outfit> findByName(String name) {

        Objects.requireNonNull(name);

        String keyword = name.trim()
                .toLowerCase(Locale.ROOT);

        return outfits.values()
                .stream()
                .filter(outfit -> outfit.getName()
                        .toLowerCase(Locale.ROOT)
                        .contains(keyword))
                .toList();
    }

    /**
     * Returns outfits associated with an occasion.
     */
    public List<Outfit> filterByOccasion(Occasion occasion) {

        Objects.requireNonNull(occasion);

        return outfits.values()
                .stream()
                .filter(outfit ->
                        outfit.getOccasion() == occasion
                )
                .toList();
    }

    /**
     * Returns outfits compatible with a season.
     */
    public List<Outfit> filterBySeason(Season season) {

        Objects.requireNonNull(season);

        return outfits.values()
                .stream()
                .filter(outfit ->
                        outfit.isSuitableFor(season)
                )
                .toList();
    }

    /**
     * Returns all favorite outfits.
     */
    public List<Outfit> getFavorites() {

        return outfits.values()
                .stream()
                .filter(Outfit::isFavorite)
                .toList();
    }

    /**
     * Changes the favorite status of an outfit.
     * Returns false if the outfit does not exist.
     */
    public boolean toggleFavorite(UUID id) {

        Objects.requireNonNull(id);

        Outfit outfit = outfits.get(id);

        if (outfit == null) {
            return false;
        }

        outfit.toggleFavorite();

        return true;
    }

    /**
     * Records the use of an outfit.
     */
    public boolean wearOutfit(UUID id) {

        Objects.requireNonNull(id);

        Outfit outfit = outfits.get(id);

        if (outfit == null) {
            return false;
        }

        validator.validate(outfit);

        outfit.wear();

        return true;
    }

    /**
     * Returns the most expensive outfit.
     */
    public Optional<Outfit> getMostExpensiveOutfit() {

        return outfits.values()
                .stream()
                .max(Comparator.comparing(
                        Outfit::getTotalPrice
                ));
    }

    /**
     * Returns the least expensive outfit.
     */
    public Optional<Outfit> getCheapestOutfit() {

        return outfits.values()
                .stream()
                .min(Comparator.comparing(
                        Outfit::getTotalPrice
                ));
    }

    /**
     * Returns an unmodifiable list of outfits.
     */
    public List<Outfit> getAllOutfits() {
        return List.copyOf(outfits.values());
    }

    /**
     * Returns the number of outfits.
     */
    public int size() {
        return outfits.size();
    }

    /**
     * Checks whether the collection is empty.
     */
    public boolean isEmpty() {
        return outfits.isEmpty();
    }
}