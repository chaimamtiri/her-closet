package com.hercloset.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Closet {

    private final Map<UUID, ClothingItem> items;

    public Closet() {
        this.items = new LinkedHashMap<>();
    }

    public boolean addItem(ClothingItem item) {
        Objects.requireNonNull(item);

        return items.putIfAbsent(
                item.getId(),
                item
        ) == null;
    }

    public boolean removeItem(UUID id) {
        Objects.requireNonNull(id);

        return items.remove(id) != null;
    }

    public Optional<ClothingItem> findById(UUID id) {
        Objects.requireNonNull(id);

        return Optional.ofNullable(items.get(id));
    }

    public List<ClothingItem> findByName(String name) {
        Objects.requireNonNull(name);

        String keyword = name.trim()
                .toLowerCase(Locale.ROOT);

        return items.values()
                .stream()
                .filter(item -> item.getName()
                        .toLowerCase(Locale.ROOT)
                        .contains(keyword))
                .toList();
    }

    public List<ClothingItem> filterByCategory(Category category) {
        Objects.requireNonNull(category);

        return items.values()
                .stream()
                .filter(item -> item.getCategory() == category)
                .toList();
    }

    public List<ClothingItem> filterByColor(Color color) {
        Objects.requireNonNull(color);

        return items.values()
                .stream()
                .filter(item -> item.getColor() == color)
                .toList();
    }

    public List<ClothingItem> filterBySeason(Season season) {
        Objects.requireNonNull(season);

        return items.values()
                .stream()
                .filter(item -> item.isSuitableFor(season))
                .toList();
    }

    public List<ClothingItem> getAllItems() {
        return List.copyOf(items.values());
    }

    public int size() {
        return items.size();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}