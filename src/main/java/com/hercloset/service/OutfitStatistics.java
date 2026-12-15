package com.hercloset.service;

import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Color;
import com.hercloset.model.Occasion;
import com.hercloset.model.Outfit;
import com.hercloset.model.Season;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class OutfitStatistics {

    private final OutfitManager outfitManager;

    public OutfitStatistics(OutfitManager outfitManager) {

        this.outfitManager = Objects.requireNonNull(
                outfitManager
        );
    }

    /**
     * Returns the total number of outfits.
     */
    public int getTotalOutfits() {
        return outfitManager.size();
    }

    /**
     * Returns the number of favorite outfits.
     */
    public int getFavoriteCount() {
        return outfitManager.getFavorites().size();
    }

    /**
     * Calculates the percentage of favorite outfits.
     */
    public double getFavoritePercentage() {

        if (outfitManager.isEmpty()) {
            return 0.0;
        }

        return getFavoriteCount() * 100.0
                / getTotalOutfits();
    }

    /**
     * Calculates the sum of all outfit prices.
     * Shared items are counted in each outfit.
     */
    public BigDecimal getTotalOutfitValue() {

        return outfitManager.getAllOutfits()
                .stream()
                .map(Outfit::getTotalPrice)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    /**
     * Calculates the average outfit price.
     */
    public BigDecimal getAverageOutfitPrice() {

        if (outfitManager.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return getTotalOutfitValue().divide(
                BigDecimal.valueOf(getTotalOutfits()),
                2,
                RoundingMode.HALF_UP
        );
    }

    /**
     * Returns the most expensive outfit.
     */
    public Optional<Outfit> getMostExpensiveOutfit() {

        return outfitManager.getMostExpensiveOutfit();
    }

    /**
     * Returns the cheapest outfit.
     */
    public Optional<Outfit> getCheapestOutfit() {

        return outfitManager.getCheapestOutfit();
    }

    /**
     * Calculates the average number of items
     * contained in an outfit.
     */
    public double getAverageItemsPerOutfit() {

        return outfitManager.getAllOutfits()
                .stream()
                .mapToInt(Outfit::size)
                .average()
                .orElse(0.0);
    }

    /**
     * Returns the outfit containing the most items.
     */
    public Optional<Outfit> getLargestOutfit() {

        return outfitManager.getAllOutfits()
                .stream()
                .max(Comparator.comparingInt(
                        Outfit::size
                ));
    }

    /**
     * Returns the outfit containing the fewest items.
     */
    public Optional<Outfit> getSmallestOutfit() {

        return outfitManager.getAllOutfits()
                .stream()
                .min(Comparator.comparingInt(
                        Outfit::size
                ));
    }

    /**
     * Groups outfits by occasion.
     */
    public Map<Occasion, Long> getOccasionDistribution() {

        return Map.copyOf(
                outfitManager.getAllOutfits()
                        .stream()
                        .collect(Collectors.groupingBy(
                                Outfit::getOccasion,
                                Collectors.counting()
                        ))
        );
    }

    /**
     * Returns the most frequent occasion.
     */
    public Optional<Occasion> getDominantOccasion() {

        return getOccasionDistribution()
                .entrySet()
                .stream()
                .max(Map.Entry.<Occasion, Long>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey);
    }

    /**
     * Counts compatible outfits for each season.
     */
    public Map<Season, Long> getSeasonDistribution() {

        Map<Season, Long> distribution =
                new EnumMap<>(Season.class);

        for (Season season : Season.values()) {

            if (season == Season.ALL_SEASONS) {
                continue;
            }

            long count = outfitManager.getAllOutfits()
                    .stream()
                    .filter(outfit ->
                            outfit.isSuitableFor(season)
                    )
                    .count();

            distribution.put(season, count);
        }

        return Map.copyOf(distribution);
    }

    /**
     * Returns every item occurrence across outfits.
     */
    private List<ClothingItem> getAllItemOccurrences() {

        return outfitManager.getAllOutfits()
                .stream()
                .flatMap(outfit ->
                        outfit.getItems().stream()
                )
                .toList();
    }

    /**
     * Returns distinct clothing items across outfits.
     */
    public List<ClothingItem> getDistinctItems() {

        return getAllItemOccurrences()
                .stream()
                .distinct()
                .toList();
    }

    /**
     * Counts distinct clothing items.
     */
    public int getDistinctItemCount() {

        return getDistinctItems().size();
    }

    /**
     * Calculates the total value of distinct items.
     */
    public BigDecimal getDistinctItemsValue() {

        return getDistinctItems()
                .stream()
                .map(ClothingItem::getPrice)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    /**
     * Counts how many outfits contain each item.
     */
    public Map<ClothingItem, Long> getItemFrequency() {

        return Map.copyOf(
                getAllItemOccurrences()
                        .stream()
                        .collect(Collectors.groupingBy(
                                Function.identity(),
                                Collectors.counting()
                        ))
        );
    }

    /**
     * Returns the item appearing in the most outfits.
     */
    public Optional<ClothingItem> getMostUsedItem() {

        return getItemFrequency()
                .entrySet()
                .stream()
                .max(Map.Entry.<ClothingItem, Long>comparingByValue()
                        .thenComparing(entry ->
                                entry.getKey().getId()
                        ))
                .map(Map.Entry::getKey);
    }

    /**
     * Counts color occurrences across outfits.
     */
    public Map<Color, Long> getColorDistribution() {

        return Map.copyOf(
                getAllItemOccurrences()
                        .stream()
                        .collect(Collectors.groupingBy(
                                ClothingItem::getColor,
                                Collectors.counting()
                        ))
        );
    }

    /**
     * Returns the most frequent color.
     */
    public Optional<Color> getDominantColor() {

        return getColorDistribution()
                .entrySet()
                .stream()
                .max(Map.Entry.<Color, Long>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey);
    }

    /**
     * Counts clothing categories across outfits.
     */
    public Map<Category, Long> getCategoryDistribution() {

        return Map.copyOf(
                getAllItemOccurrences()
                        .stream()
                        .collect(Collectors.groupingBy(
                                ClothingItem::getCategory,
                                Collectors.counting()
                        ))
        );
    }

    /**
     * Returns outfits sorted by descending price.
     */
    public List<Outfit> getTopExpensiveOutfits(int limit) {

        if (limit < 0) {
            throw new IllegalArgumentException(
                    "Limit cannot be negative"
            );
        }

        return outfitManager.getAllOutfits()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Outfit::getTotalPrice
                        ).reversed()
                )
                .limit(limit)
                .toList();
    }

    /**
     * Returns the most recently created outfits.
     */
    public List<Outfit> getRecentOutfits(int limit) {

        if (limit < 0) {
            throw new IllegalArgumentException(
                    "Limit cannot be negative"
            );
        }

        return outfitManager.getAllOutfits()
                .stream()
                .sorted(
                        Comparator.comparing(
                                Outfit::getCreatedAt
                        ).reversed()
                )
                .limit(limit)
                .toList();
    }
}