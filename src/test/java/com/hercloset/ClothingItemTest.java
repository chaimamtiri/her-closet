package com.hercloset;

import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Color;
import com.hercloset.model.Season;

import java.math.BigDecimal;
import java.util.Set;

public class ClothingItemTest {

    private static ClothingItem createItem() {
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

    public static void testCreation() {
        ClothingItem item = createItem();

        assert item.getId() != null;
        assert item.getName().equals("Chemise blanche");
        assert item.getCategory() == Category.TOP;
        assert item.getColor() == Color.WHITE;
        assert item.getBrand().equals("Zara");
        assert item.getPrice().equals(new BigDecimal("30.00"));
        assert item.getWearCount() == 0;
        assert item.getImagePath().equals("shirt.png");

        System.out.println("[PASS] Creation");
    }

    public static void testUniqueId() {
        ClothingItem item1 = createItem();
        ClothingItem item2 = createItem();

        assert !item1.getId().equals(item2.getId());

        System.out.println("[PASS] Unique ID");
    }

    public static void testWear() {
        ClothingItem item = createItem();

        item.wear();
        item.wear();
        item.wear();

        assert item.getWearCount() == 3;

        System.out.println("[PASS] Wear count");
    }

    public static void testSeasonCompatibility() {
        ClothingItem item = createItem();

        assert item.isSuitableFor(Season.SPRING);
        assert item.isSuitableFor(Season.SUMMER);
        assert !item.isSuitableFor(Season.WINTER);
        assert !item.isSuitableFor(Season.AUTUMN);

        System.out.println("[PASS] Season compatibility");
    }

    public static void testAllSeasons() {
        ClothingItem item = new ClothingItem(
                "Jean",
                Category.BOTTOM,
                Color.BLUE,
                Set.of(Season.ALL_SEASONS),
                "Levis",
                new BigDecimal("60.00"),
                "jeans.png"
        );

        assert item.isSuitableFor(Season.WINTER);
        assert item.isSuitableFor(Season.SUMMER);
        assert item.isSuitableFor(Season.AUTUMN);
        assert item.isSuitableFor(Season.SPRING);

        System.out.println("[PASS] All seasons");
    }

    public static void testCostPerWear() {
        ClothingItem item = createItem();

        item.wear();
        item.wear();
        item.wear();

        BigDecimal expected = new BigDecimal("10.00");

        assert item.getCostPerWear()
                .orElseThrow()
                .compareTo(expected) == 0;

        System.out.println("[PASS] Cost per wear");
    }

    public static void testNeverWorn() {
        ClothingItem item = createItem();

        assert item.getCostPerWear().isEmpty();

        System.out.println("[PASS] Never worn");
    }

    public static void testNegativePrice() {
        try {
            new ClothingItem(
                    "Shirt",
                    Category.TOP,
                    Color.WHITE,
                    Set.of(Season.SUMMER),
                    "Zara",
                    new BigDecimal("-10"),
                    "shirt.png"
            );

            throw new AssertionError("Negative price accepted");

        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Negative price");
        }
    }

    public static void testEmptyName() {
        try {
            new ClothingItem(
                    " ",
                    Category.TOP,
                    Color.WHITE,
                    Set.of(Season.SUMMER),
                    "Zara",
                    new BigDecimal("20"),
                    "shirt.png"
            );

            throw new AssertionError("Empty name accepted");

        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Empty name");
        }
    }

    public static void testEmptySeasons() {
        try {
            new ClothingItem(
                    "Shirt",
                    Category.TOP,
                    Color.WHITE,
                    Set.of(),
                    "Zara",
                    new BigDecimal("20"),
                    "shirt.png"
            );

            throw new AssertionError("Empty seasons accepted");

        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] Empty seasons");
        }
    }

    public static void testSeasonEncapsulation() {
        ClothingItem item = createItem();

        try {
            item.getSeasons().add(Season.WINTER);

            throw new AssertionError("Seasons are mutable");

        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] Encapsulation");
        }
    }

    public static void testEquality() {
        ClothingItem item1 = createItem();
        ClothingItem item2 = createItem();

        assert item1.equals(item1);
        assert !item1.equals(item2);
        assert !item1.equals(null);

        System.out.println("[PASS] Equality");
    }

    public static void main(String[] args) {

        if (!ClothingItemTest.class.desiredAssertionStatus()) {
            throw new IllegalStateException("Enable assertions with -ea");
        }

        testCreation();
        testUniqueId();
        testWear();
        testSeasonCompatibility();
        testAllSeasons();
        testCostPerWear();
        testNeverWorn();
        testNegativePrice();
        testEmptyName();
        testEmptySeasons();
        testSeasonEncapsulation();
        testEquality();

        System.out.println("------------------------------");
        System.out.println("ALL 12 TESTS PASSED");
        System.out.println("------------------------------");
    }
}