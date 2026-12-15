package com.hercloset;

import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Closet;
import com.hercloset.model.Color;
import com.hercloset.model.Season;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ClosetTest {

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

    private static ClothingItem createCoat() {
        return new ClothingItem(
                "Manteau noir",
                Category.OUTERWEAR,
                Color.BLACK,
                Set.of(Season.WINTER, Season.AUTUMN),
                "Mango",
                new BigDecimal("120.00"),
                "coat.png"
        );
    }

    private static Closet createCloset() {
        Closet closet = new Closet();

        closet.addItem(createShirt());
        closet.addItem(createJeans());
        closet.addItem(createCoat());

        return closet;
    }

    public static void testEmptyCloset() {
        Closet closet = new Closet();

        assert closet.isEmpty();
        assert closet.size() == 0;

        System.out.println("[PASS] Empty closet");
    }

    public static void testAddItem() {
        Closet closet = new Closet();
        ClothingItem shirt = createShirt();

        boolean added = closet.addItem(shirt);

        assert added;
        assert closet.size() == 1;
        assert !closet.isEmpty();

        System.out.println("[PASS] Add item");
    }

    public static void testDuplicateItem() {
        Closet closet = new Closet();
        ClothingItem shirt = createShirt();

        closet.addItem(shirt);

        boolean added = closet.addItem(shirt);

        assert !added;
        assert closet.size() == 1;

        System.out.println("[PASS] Duplicate item");
    }

    public static void testRemoveItem() {
        Closet closet = new Closet();
        ClothingItem shirt = createShirt();

        closet.addItem(shirt);

        boolean removed = closet.removeItem(shirt.getId());

        assert removed;
        assert closet.isEmpty();
        assert closet.size() == 0;

        System.out.println("[PASS] Remove item");
    }

    public static void testRemoveUnknownItem() {
        Closet closet = createCloset();

        boolean removed = closet.removeItem(UUID.randomUUID());

        assert !removed;
        assert closet.size() == 3;

        System.out.println("[PASS] Remove unknown item");
    }

    public static void testFindById() {
        Closet closet = new Closet();
        ClothingItem shirt = createShirt();

        closet.addItem(shirt);

        assert closet.findById(shirt.getId()).isPresent();

        assert closet.findById(shirt.getId())
                .orElseThrow()
                .equals(shirt);

        System.out.println("[PASS] Find by ID");
    }

    public static void testUnknownId() {
        Closet closet = createCloset();

        assert closet.findById(UUID.randomUUID()).isEmpty();

        System.out.println("[PASS] Unknown ID");
    }

    public static void testFindByName() {
        Closet closet = createCloset();

        List<ClothingItem> result =
                closet.findByName("Chemise");

        assert result.size() == 1;
        assert result.get(0).getName().equals("Chemise blanche");
        assert closet.findByName("Robe").isEmpty();

        System.out.println("[PASS] Find by name");
    }

    public static void testCaseInsensitiveSearch() {
        Closet closet = createCloset();

        assert closet.findByName("CHEMISE").size() == 1;
        assert closet.findByName("chemise").size() == 1;
        assert closet.findByName("ChEmIsE").size() == 1;

        System.out.println("[PASS] Case insensitive search");
    }

    public static void testFilterByCategory() {
        Closet closet = createCloset();

        List<ClothingItem> result =
                closet.filterByCategory(Category.TOP);

        assert result.size() == 1;
        assert result.get(0).getCategory() == Category.TOP;

        assert closet.filterByCategory(Category.DRESS).isEmpty();

        System.out.println("[PASS] Filter by category");
    }

    public static void testFilterByColor() {
        Closet closet = createCloset();

        List<ClothingItem> result =
                closet.filterByColor(Color.BLACK);

        assert result.size() == 1;
        assert result.get(0).getColor() == Color.BLACK;

        assert closet.filterByColor(Color.WHITE).size() == 1;

        System.out.println("[PASS] Filter by color");
    }

    public static void testFilterBySeason() {
        Closet closet = createCloset();

        List<ClothingItem> winterItems =
                closet.filterBySeason(Season.WINTER);

        assert winterItems.size() == 2;

        for (ClothingItem item : winterItems) {
            assert item.isSuitableFor(Season.WINTER);
        }

        assert closet.filterBySeason(Season.SUMMER).size() == 2;

        System.out.println("[PASS] Filter by season");
    }

    public static void testAllSeasons() {
        Closet closet = new Closet();
        ClothingItem jeans = createJeans();

        closet.addItem(jeans);

        assert closet.filterBySeason(Season.SUMMER).contains(jeans);
        assert closet.filterBySeason(Season.WINTER).contains(jeans);
        assert closet.filterBySeason(Season.SPRING).contains(jeans);
        assert closet.filterBySeason(Season.AUTUMN).contains(jeans);

        System.out.println("[PASS] All seasons");
    }

    public static void testEncapsulation() {
        Closet closet = createCloset();

        try {
            closet.getAllItems().clear();

            throw new AssertionError("Collection is mutable");

        } catch (UnsupportedOperationException e) {
            assert closet.size() == 3;

            System.out.println("[PASS] Encapsulation");
        }
    }

    public static void testNullItem() {
        Closet closet = new Closet();

        try {
            closet.addItem(null);

            throw new AssertionError("Null item accepted");

        } catch (NullPointerException e) {
            assert closet.isEmpty();

            System.out.println("[PASS] Null item rejected");
        }
    }

    public static void testInsertionOrder() {
        Closet closet = new Closet();

        ClothingItem shirt = createShirt();
        ClothingItem jeans = createJeans();
        ClothingItem coat = createCoat();

        closet.addItem(shirt);
        closet.addItem(jeans);
        closet.addItem(coat);

        List<ClothingItem> items = closet.getAllItems();

        assert items.get(0).equals(shirt);
        assert items.get(1).equals(jeans);
        assert items.get(2).equals(coat);

        System.out.println("[PASS] Insertion order");
    }

    public static void main(String[] args) {

        if (!ClosetTest.class.desiredAssertionStatus()) {
            throw new IllegalStateException(
                    "Enable assertions with -ea"
            );
        }

        testEmptyCloset();
        testAddItem();
        testDuplicateItem();
        testRemoveItem();
        testRemoveUnknownItem();
        testFindById();
        testUnknownId();
        testFindByName();
        testCaseInsensitiveSearch();
        testFilterByCategory();
        testFilterByColor();
        testFilterBySeason();
        testAllSeasons();
        testEncapsulation();
        testNullItem();
        testInsertionOrder();

        System.out.println("------------------------------");
        System.out.println("ALL 16 CLOSET TESTS PASSED");
        System.out.println("------------------------------");
    }
}