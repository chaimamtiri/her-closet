package com.hercloset;

import com.hercloset.exception.StorageException;
import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Closet;
import com.hercloset.model.Color;
import com.hercloset.model.Season;
import com.hercloset.repository.JsonClosetRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

public class JsonClosetRepositoryTest {

    private static Path directory;
    private static Path file;
    private static JsonClosetRepository repository;

    private static void setUp() throws IOException {
        Files.deleteIfExists(file);
        repository = new JsonClosetRepository(file);
    }

    private static ClothingItem createShirt() {
        return new ClothingItem(
                "Chemise blanche",
                Category.TOP,
                Color.WHITE,
                Set.of(Season.SPRING, Season.SUMMER),
                "Zara",
                new BigDecimal("30.00"),
                "shirt.png"
        );
    }

    private static ClothingItem createJeans() {
        return new ClothingItem(
                "Jean bleu",
                Category.BOTTOM,
                Color.BLUE,
                Set.of(Season.ALL_SEASONS),
                "Levis",
                new BigDecimal("60.00"),
                "jeans.png"
        );
    }

    private static Closet createCloset() {
        Closet closet = new Closet();

        closet.addItem(createShirt());
        closet.addItem(createJeans());

        return closet;
    }

    private static ClothingItem saveAndRestore(
            ClothingItem item) {

        Closet closet = new Closet();

        closet.addItem(item);
        repository.save(closet);

        JsonClosetRepository newRepository =
                new JsonClosetRepository(file);

        return newRepository.load()
                .findById(item.getId())
                .orElseThrow();
    }

    private static void expectStorageException(
            String json) throws IOException {

        Files.writeString(file, json);

        try {
            repository.load();

            throw new AssertionError(
                    "StorageException expected"
            );

        } catch (StorageException expected) {
            // Expected exception.
        }
    }

    public static void testMissingFile() throws IOException {
        setUp();

        Closet closet = repository.load();

        assert closet.isEmpty();

        System.out.println("[PASS] Missing file");
    }

    public static void testExistsBeforeSave() throws IOException {
        setUp();

        assert !repository.exists();

        System.out.println("[PASS] File does not exist");
    }

    public static void testFileCreation() throws IOException {
        setUp();

        repository.save(createCloset());

        assert repository.exists();
        assert Files.isRegularFile(file);

        System.out.println("[PASS] File creation");
    }

    public static void testEmptyCloset() throws IOException {
        setUp();

        repository.save(new Closet());

        Closet restored = repository.load();

        assert restored.isEmpty();

        System.out.println("[PASS] Empty closet");
    }

    public static void testSingleItem() throws IOException {
        setUp();

        ClothingItem item = createShirt();

        ClothingItem restored = saveAndRestore(item);

        assert restored.getName().equals(item.getName());
        assert repository.load().size() == 1;

        System.out.println("[PASS] Single item");
    }

    public static void testMultipleItems() throws IOException {
        setUp();

        Closet closet = createCloset();

        repository.save(closet);

        Closet restored = repository.load();

        assert restored.size() == 2;

        for (ClothingItem item : closet.getAllItems()) {
            assert restored.findById(item.getId()).isPresent();
        }

        System.out.println("[PASS] Multiple items");
    }

    public static void testIdPreservation() throws IOException {
        setUp();

        ClothingItem item = createShirt();

        ClothingItem restored = saveAndRestore(item);

        assert item.getId().equals(restored.getId());

        System.out.println("[PASS] UUID preservation");
    }

    public static void testWearCount() throws IOException {
        setUp();

        ClothingItem item = createShirt();

        item.wear();
        item.wear();
        item.wear();

        ClothingItem restored = saveAndRestore(item);

        assert restored.getWearCount() == 3;

        assert restored.getCostPerWear()
                .orElseThrow()
                .compareTo(new BigDecimal("10.00")) == 0;

        System.out.println("[PASS] Wear count preservation");
    }

    public static void testPrice() throws IOException {
        setUp();

        ClothingItem item = createShirt();

        ClothingItem restored = saveAndRestore(item);

        assert restored.getPrice()
                .compareTo(item.getPrice()) == 0;

        System.out.println("[PASS] Price preservation");
    }

    public static void testSeasons() throws IOException {
        setUp();

        ClothingItem item = createShirt();

        ClothingItem restored = saveAndRestore(item);

        assert restored.getSeasons().equals(item.getSeasons());

        assert restored.isSuitableFor(Season.SUMMER);
        assert !restored.isSuitableFor(Season.WINTER);

        System.out.println("[PASS] Seasons preservation");
    }

    public static void testAttributes() throws IOException {
        setUp();

        ClothingItem item = createShirt();

        ClothingItem restored = saveAndRestore(item);

        assert restored.getName().equals(item.getName());
        assert restored.getBrand().equals(item.getBrand());
        assert restored.getColor() == item.getColor();
        assert restored.getCategory() == item.getCategory();
        assert restored.getImagePath().equals(item.getImagePath());

        System.out.println("[PASS] Attributes preservation");
    }

    public static void testOverwrite() throws IOException {
        setUp();

        Closet closet = createCloset();

        repository.save(closet);

        assert repository.load().size() == 2;

        Closet newCloset = new Closet();

        newCloset.addItem(createShirt());

        repository.save(newCloset);

        assert repository.load().size() == 1;

        System.out.println("[PASS] File overwrite");
    }

    public static void testPersistentRemoval() throws IOException {
        setUp();

        Closet closet = createCloset();

        repository.save(closet);

        ClothingItem removed = closet.getAllItems().get(0);

        closet.removeItem(removed.getId());

        repository.save(closet);

        Closet restored = repository.load();

        assert restored.size() == 1;
        assert restored.findById(removed.getId()).isEmpty();

        System.out.println("[PASS] Persistent removal");
    }

    public static void testCorruptedJson() throws IOException {
        setUp();

        expectStorageException("{ invalid json ");

        System.out.println("[PASS] Corrupted JSON");
    }

    public static void testEmptyFile() throws IOException {
        setUp();

        expectStorageException("");

        System.out.println("[PASS] Empty file");
    }

    public static void testDuplicateId() throws IOException {
        setUp();

        Closet closet = new Closet();

        closet.addItem(createShirt());

        repository.save(closet);

        String json = Files.readString(file).trim();

        String item = json.substring(
                1,
                json.length() - 1
        );

        String duplicateJson =
                "[" + item + "," + item + "]";

        expectStorageException(duplicateJson);

        System.out.println("[PASS] Duplicate UUID rejected");
    }

    public static void testNegativePrice() throws IOException {
        setUp();

        String json = """
                [
                  {
                    "id": "550e8400-e29b-41d4-a716-446655440000",
                    "name": "Shirt",
                    "category": "TOP",
                    "color": "WHITE",
                    "seasons": ["SUMMER"],
                    "brand": "Zara",
                    "price": -30.00,
                    "imagePath": "shirt.png",
                    "wearCount": 0
                  }
                ]
                """;

        expectStorageException(json);

        System.out.println("[PASS] Negative price rejected");
    }

    public static void testSpecialCharacters() throws IOException {
        setUp();

        ClothingItem item = new ClothingItem(
                "Écharpe d'été",
                Category.ACCESSORY,
                Color.BEIGE,
                Set.of(Season.SUMMER),
                "Création française",
                new BigDecimal("25.50"),
                "echarpe.png"
        );

        ClothingItem restored = saveAndRestore(item);

        assert restored.getName().equals(item.getName());
        assert restored.getBrand().equals(item.getBrand());

        System.out.println("[PASS] UTF-8 characters");
    }

    public static void main(String[] args) throws IOException {

        if (!JsonClosetRepositoryTest.class
                .desiredAssertionStatus()) {

            throw new IllegalStateException(
                    "Enable assertions with -ea"
            );
        }

        directory = Files.createTempDirectory(
                "her-closet-tests-"
        );

        file = directory.resolve("test-closet.json");

        try {
            testMissingFile();
            testExistsBeforeSave();
            testFileCreation();
            testEmptyCloset();
            testSingleItem();
            testMultipleItems();
            testIdPreservation();
            testWearCount();
            testPrice();
            testSeasons();
            testAttributes();
            testOverwrite();
            testPersistentRemoval();
            testCorruptedJson();
            testEmptyFile();
            testDuplicateId();
            testNegativePrice();
            testSpecialCharacters();

            System.out.println("------------------------------");
            System.out.println("ALL 18 STORAGE TESTS PASSED");
            System.out.println("------------------------------");

        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(directory);
        }
    }
}