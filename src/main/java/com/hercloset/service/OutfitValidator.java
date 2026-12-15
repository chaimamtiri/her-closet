package com.hercloset.service;

import com.hercloset.model.Category;
import com.hercloset.model.Outfit;
import com.hercloset.model.Season;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Validates outfit composition and seasonal compatibility.
 */
public class OutfitValidator {

    /**
     * Checks whether an outfit satisfies all validation rules.
     */
    public boolean isValid(Outfit outfit) {

        Objects.requireNonNull(outfit);

        return getValidationErrors(outfit).isEmpty();
    }

    /**
     * Checks whether an outfit contains a dress
     * or a combination of a top and a bottom.
     */
    public boolean hasRequiredItems(Outfit outfit) {

        Objects.requireNonNull(outfit);

        boolean hasDress =
                outfit.hasCategory(Category.DRESS);

        boolean hasTop =
                outfit.hasCategory(Category.TOP);

        boolean hasBottom =
                outfit.hasCategory(Category.BOTTOM);

        return hasDress || (hasTop && hasBottom);
    }

    /**
     * Returns the seasons shared by all clothing items.
     */
    public Set<Season> getCompatibleSeasons(Outfit outfit) {

        Objects.requireNonNull(outfit);

        Set<Season> compatibleSeasons =
                EnumSet.noneOf(Season.class);

        if (outfit.isEmpty()) {
            return Set.of();
        }

        for (Season season : Season.values()) {

            if (season == Season.ALL_SEASONS) {
                continue;
            }

            if (outfit.isSuitableFor(season)) {
                compatibleSeasons.add(season);
            }
        }

        return Set.copyOf(compatibleSeasons);
    }

    /**
     * Checks whether at least one season
     * is shared by all clothing items.
     */
    public boolean hasCompatibleSeasons(Outfit outfit) {

        Objects.requireNonNull(outfit);

        return !getCompatibleSeasons(outfit).isEmpty();
    }

    /**
     * Returns all validation errors for an outfit.
     */
    public List<String> getValidationErrors(Outfit outfit) {

        Objects.requireNonNull(outfit);

        List<String> errors = new ArrayList<>();

        if (outfit.isEmpty()) {
            errors.add("The outfit cannot be empty.");
            return List.copyOf(errors);
        }

        if (!hasRequiredItems(outfit)) {
            errors.add(
                    "The outfit must contain a dress "
                    + "or a top and a bottom."
            );
        }

        if (!hasCompatibleSeasons(outfit)) {
            errors.add(
                    "The clothing items must share "
                    + "at least one season."
            );
        }

        return List.copyOf(errors);
    }

    /**
     * Throws an exception if the outfit is invalid.
     */
    public void validate(Outfit outfit) {

        List<String> errors = getValidationErrors(outfit);

        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(
                    String.join(" ", errors)
            );
        }
    }
}