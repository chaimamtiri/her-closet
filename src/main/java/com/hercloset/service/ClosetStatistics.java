package com.hercloset.service;

import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Closet;
import com.hercloset.model.Color;
import com.hercloset.model.Season;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Computes statistics about the user's wardrobe.
 */
public class ClosetStatistics {

    private final Closet closet;

    public ClosetStatistics(Closet closet) {
        this.closet = Objects.requireNonNull(closet);
    }

    /**
     * Returns the total number of clothing items.
     */
    public int getTotalItems() {
        return closet.size();
    }

    /**
     * Calculates the total value of the wardrobe.
     */
    public BigDecimal getTotalValue() {

        return closet.getAllItems()
                .stream()
                .map(ClothingItem::getPrice)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    /**
     * Calculates the average clothing price.
     */
    public BigDecimal getAveragePrice() {

        if (closet.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return getTotalValue().divide(
                BigDecimal.valueOf(closet.size()),
                2,
                RoundingMode.HALF_UP
        );
    }

    /**
     * Returns the most expensive clothing item.
     */
    public Optional<ClothingItem> getMostExpensiveItem() {

        return closet.getAllItems()
                .stream()
                .max(Comparator.comparing(
                        ClothingItem::getPrice
                ));
    }

    /**
     * Returns the least expensive clothing item.
     */
    public Optional<ClothingItem> getCheapestItem() {

        return closet.getAllItems()
                .stream()
                .min(Comparator.comparing(
                        ClothingItem::getPrice
                ));
    }

    /**
     * Returns the most frequently worn item.
     */
    public Optional<ClothingItem> getMostWornItem() {

        return closet.getAllItems()
                .stream()
                .filter(item -> item.getWearCount() > 0)
                .max(Comparator.comparingInt(
                        ClothingItem::getWearCount
                ));
    }

    /**
     * Returns the least frequently worn item.
     * Never-worn items are included.
     */
    public Optional<ClothingItem> getLeastWornItem() {

        return closet.getAllItems()
                .stream()
                .min(Comparator.comparingInt(
                        ClothingItem::getWearCount
                ));
    }

    /**
     * Returns clothing items that have never been worn.
     */
    public List<ClothingItem> getNeverWornItems() {

        return closet.getAllItems()
                .stream()
                .filter(item -> item.getWearCount() == 0)
                .toList();
    }

    /**
     * Returns the number of never-worn items.
     */
    public int getNeverWornCount() {
        return getNeverWornItems().size();
    }

    /**
     * Returns the total number of individual item wears.
     */
    public long getTotalWearCount() {

        return closet.getAllItems()
                .stream()
                .mapToLong(ClothingItem::getWearCount)
                .sum();
    }

    /**
     * Calculates the percentage of items worn at least once.
     */
    public double getUsagePercentage() {

        if (closet.isEmpty()) {
            return 0.0;
        }

        long wornItems = closet.getAllItems()
                .stream()
                .filter(item -> item.getWearCount() > 0)
                .count();

        return (wornItems * 100.0) / closet.size();
    }

    /**
     * Calculates the overall wardrobe cost per item wear.
     */
    public Optional<BigDecimal> getGlobalCostPerWear() {

        long totalWearCount = getTotalWearCount();

        if (totalWearCount == 0) {
            return Optional.empty();
        }

        return Optional.of(
                getTotalValue().divide(
                        BigDecimal.valueOf(totalWearCount),
                        2,
                        RoundingMode.HALF_UP
                )
        );
    }

    /**
     * Groups clothing items by color.
     */
    public Map<Color, Long> getColorDistribution() {

        return Map.copyOf(
                closet.getAllItems()
                        .stream()
                        .collect(Collectors.groupingBy(
                                ClothingItem::getColor,
                                Collectors.counting()
                        ))
        );
    }

    /**
     * Groups clothing items by category.
     */
    public Map<Category, Long> getCategoryDistribution() {

        return Map.copyOf(
                closet.getAllItems()
                        .stream()
                        .collect(Collectors.groupingBy(
                                ClothingItem::getCategory,
                                Collectors.counting()
                        ))
        );
    }

    /**
     * Groups clothing items by brand.
     */
    public Map<String, Long> getBrandDistribution() {

        return Map.copyOf(
                closet.getAllItems()
                        .stream()
                        .collect(Collectors.groupingBy(
                                ClothingItem::getBrand,
                                Collectors.counting()
                        ))
        );
    }

    /**
     * Counts compatible items for each season.
     */
    public Map<Season, Long> getSeasonDistribution() {

        Map<Season, Long> distribution =
                new EnumMap<>(Season.class);

        for (Season season : Season.values()) {

            if (season == Season.ALL_SEASONS) {
                continue;
            }

            long count = closet.getAllItems()
                    .stream()
                    .filter(item ->
                            item.isSuitableFor(season)
                    )
                    .count();

            distribution.put(season, count);
        }

        return Map.copyOf(distribution);
    }

    /**
     * Returns the most common color.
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
     * Returns the most common category.
     */
    public Optional<Category> getDominantCategory() {

        return getCategoryDistribution()
                .entrySet()
                .stream()
                .max(Map.Entry.<Category, Long>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey);
    }

    /**
     * Returns the most common brand.
     */
    public Optional<String> getDominantBrand() {

        return getBrandDistribution()
                .entrySet()
                .stream()
                .max(Map.Entry.<String, Long>comparingByValue()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(Map.Entry::getKey);
    }

    /**
     * Returns the most frequently worn items.
     */
    public List<ClothingItem> getTopWornItems(int limit) {

        if (limit < 0) {
            throw new IllegalArgumentException(
                    "Limit cannot be negative"
            );
        }

        return closet.getAllItems()
                .stream()
                .filter(item -> item.getWearCount() > 0)
                .sorted(
                        Comparator.comparingInt(
                                ClothingItem::getWearCount
                        ).reversed()
                )
                .limit(limit)
                .toList();
    }

    /**
     * Calculates the value of never-worn clothing items.
     */
    public BigDecimal getNeverWornValue() {

        return getNeverWornItems()
                .stream()
                .map(ClothingItem::getPrice)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }
}