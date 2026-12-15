package com.hercloset.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Represents an outfit composed of clothing items.
 */
public class Outfit {

    private final UUID id;
    private String name;
    private Occasion occasion;
    private final Set<ClothingItem> items;
    private boolean favorite;
    private final LocalDateTime createdAt;

    public Outfit(String name, Occasion occasion) {

        this.id = UUID.randomUUID();
        this.items = new LinkedHashSet<>();
        this.favorite = false;
        this.createdAt = LocalDateTime.now();

        rename(name);
        setOccasion(occasion);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Occasion getOccasion() {
        return occasion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public Set<ClothingItem> getItems() {
        return Collections.unmodifiableSet(
                new LinkedHashSet<>(items)
        );
    }

    public final void rename(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Outfit name cannot be empty"
            );
        }

        this.name = name.trim();
    }

    public final void setOccasion(Occasion occasion) {
        this.occasion = Objects.requireNonNull(
                occasion,
                "Occasion cannot be null"
        );
    }

    public boolean addItem(ClothingItem item) {

        Objects.requireNonNull(
                item,
                "Clothing item cannot be null"
        );

        return items.add(item);
    }

    public boolean removeItem(ClothingItem item) {

        Objects.requireNonNull(item);

        return items.remove(item);
    }

    public boolean containsItem(ClothingItem item) {
        return items.contains(item);
    }

    public boolean hasCategory(Category category) {

        Objects.requireNonNull(category);

        return items.stream()
                .anyMatch(item ->
                        item.getCategory() == category
                );
    }

    public BigDecimal getTotalPrice() {

        return items.stream()
                .map(ClothingItem::getPrice)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );
    }

    public boolean isSuitableFor(Season season) {

        Objects.requireNonNull(season);

        return !items.isEmpty()
                && items.stream()
                .allMatch(item ->
                        item.isSuitableFor(season)
                );
    }

    public void toggleFavorite() {
        favorite = !favorite;
    }

    public void wear() {

        for (ClothingItem item : items) {
            item.wear();
        }
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public void clear() {
        items.clear();
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Outfit other)) {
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

        return "Outfit{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", occasion=" + occasion +
                ", itemCount=" + items.size() +
                ", favorite=" + favorite +
                ", totalPrice=" + getTotalPrice() +
                ", createdAt=" + createdAt +
                '}';
    }
}