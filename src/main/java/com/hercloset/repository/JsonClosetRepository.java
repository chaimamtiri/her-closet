package com.hercloset.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

import com.hercloset.exception.StorageException;
import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Closet;
import com.hercloset.model.Color;
import com.hercloset.model.Season;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class JsonClosetRepository implements ClosetRepository {

    private final Path filePath;
    private final Gson gson;

    public JsonClosetRepository(Path filePath) {

        this.filePath = Objects.requireNonNull(filePath)
                .toAbsolutePath();

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .setStrictness(Strictness.STRICT)
                .create();
    }

    @Override
    public void save(Closet closet) {

        Objects.requireNonNull(closet);

        Path temporaryFile = null;

        try {
            Files.createDirectories(filePath.getParent());

            List<ClothingItemData> data = closet.getAllItems()
                    .stream()
                    .map(ClothingItemData::fromItem)
                    .toList();

            String json = gson.toJson(data);

            temporaryFile = Files.createTempFile(
                    filePath.getParent(),
                    "closet-",
                    ".tmp"
            );

            Files.writeString(
                    temporaryFile,
                    json,
                    StandardCharsets.UTF_8
            );

            try {
                Files.move(
                        temporaryFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        temporaryFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {

            throw new StorageException(
                    "Unable to save closet",
                    e
            );

        } finally {

            if (temporaryFile != null) {
                try {
                    Files.deleteIfExists(temporaryFile);
                } catch (IOException ignored) {
                    // Temporary file cleanup failed.
                }
            }
        }
    }

    @Override
    public Closet load() {

        Closet closet = new Closet();

        if (Files.notExists(filePath)) {
            return closet;
        }

        try {
            String json = Files.readString(
                    filePath,
                    StandardCharsets.UTF_8
            );

            ClothingItemData[] data = gson.fromJson(
                    json,
                    ClothingItemData[].class
            );

            if (data == null) {
                throw new StorageException(
                        "Empty or invalid JSON file"
                );
            }

            for (ClothingItemData itemData : data) {

                ClothingItem item = itemData.toItem();

                if (!closet.addItem(item)) {
                    throw new StorageException(
                            "Duplicate clothing item ID"
                    );
                }
            }

            return closet;

        } catch (IOException e) {

            throw new StorageException(
                    "Unable to read closet",
                    e
            );

        } catch (JsonParseException
                 | IllegalArgumentException
                 | NullPointerException e) {

            throw new StorageException(
                    "Invalid closet data",
                    e
            );
        }
    }

    @Override
    public boolean exists() {
        return Files.isRegularFile(filePath);
    }

    private record ClothingItemData(
            UUID id,
            String name,
            Category category,
            Color color,
            Set<Season> seasons,
            String brand,
            BigDecimal price,
            String imagePath,
            Integer wearCount
    ) {

        static ClothingItemData fromItem(ClothingItem item) {

            return new ClothingItemData(
                    item.getId(),
                    item.getName(),
                    item.getCategory(),
                    item.getColor(),
                    item.getSeasons(),
                    item.getBrand(),
                    item.getPrice(),
                    item.getImagePath(),
                    item.getWearCount()
            );
        }

        ClothingItem toItem() {

            return new ClothingItem(
                    Objects.requireNonNull(id),
                    name,
                    category,
                    color,
                    seasons,
                    brand,
                    price,
                    imagePath,
                    Objects.requireNonNull(wearCount)
            );
        }
    }
}