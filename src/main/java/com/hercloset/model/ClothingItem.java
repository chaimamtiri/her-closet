package com.hercloset.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class ClothingItem {

    private final UUID id;
    private final String name;
    private final Category category;
    private final Color color;
    private final Set<Season> seasons;
    private final String brand;
    private final BigDecimal price;
    private final String imagePath;

    private int wearCount;

    /**
     * Creates a new clothing item.
     */
    public ClothingItem(String name,
                        Category category,
                        Color color,
                        Set<Season> seasons,
                        String brand,
                        BigDecimal price,
                        String imagePath) {

        this(
                UUID.randomUUID(),
                name,
                category,
                color,
                seasons,
                brand,
                price,
                imagePath,
                0
        );
    }

    /**
     * Restores a previously saved clothing item.
     */
    public ClothingItem(UUID id,
                        String name,
                        Category category,
                        Color color,
                        Set<Season> seasons,
                        String brand,
                        BigDecimal price,
                        String imagePath,
                        int wearCount) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid clothing name"
            );
        }

        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException(
                    "Invalid price"
            );
        }

        if (seasons == null || seasons.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one season is required"
            );
        }

        if (wearCount < 0) {
            throw new IllegalArgumentException(
                    "Wear count cannot be negative"
            );
        }

        this.id = Objects.requireNonNull(id);
        this.name = name.trim();
        this.category = Objects.requireNonNull(category);
        this.color = Objects.requireNonNull(color);
        this.seasons = Set.copyOf(seasons);
        this.brand = Objects.requireNonNull(brand);
        this.price = price;
        this.imagePath = Objects.requireNonNull(imagePath);
        this.wearCount = wearCount;
    }


    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public Color getColor() {
        return color;
    }

    public Set<Season> getSeasons() {
        return seasons;
    }

    public String getBrand() {
        return brand;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getImagePath() {
        return imagePath;
    }

    public int getWearCount() {
        return wearCount;
    }

    public void wear() {
        wearCount++;
    }

    public boolean isSuitableFor(Season season) {
        Objects.requireNonNull(season);

        for (Season itemSeason : seasons) {
            if (itemSeason.isSuitableFor(season)) {
                return true;
            }
        }

        return false;
    }

    public Optional<BigDecimal> getCostPerWear() {

        if (wearCount == 0) {
            return Optional.empty();
        }

        return Optional.of(
            price.divide(
                BigDecimal.valueOf(wearCount),
                2,
                RoundingMode.HALF_UP
            )
        );
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof ClothingItem other)) {
            return false;
        }

        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "ClothingItem{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category=" + category +
                ", color=" + color +
                ", seasons=" + seasons +
                ", brand='" + brand + '\'' +
                ", price=" + price +
                ", wearCount=" + wearCount +
                '}';
    }
}