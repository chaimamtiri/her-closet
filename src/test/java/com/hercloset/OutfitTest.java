package com.hercloset;

import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Color;
import com.hercloset.model.Occasion;
import com.hercloset.model.Outfit;
import com.hercloset.model.Season;

import java.math.BigDecimal;
import java.util.Set;

public class OutfitTest {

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
                Set.of(Season.WINTER),
                "Mango",
                new BigDecimal("120.00"),
                "coat.png"
        );
    }

    private static Outfit createOutfit() {

        Outfit outfit = new Outfit(
                "University Look",
                Occasion.UNIVERSITY
        );

        outfit.addItem(createShirt());
        outfit.addItem(createJeans());

        return outfit;
    }

    public static void testCreation() {

        Outfit outfit = new Outfit(
                "Vintage Academia",
                Occasion.UNIVERSITY
        );

        assert outfit.getId() != null;
        assert outfit.getName().equals("Vintage Academia");
        assert outfit.getOccasion() == Occasion.UNIVERSITY;
        assert outfit.getCreatedAt() != null;
        assert !outfit.isFavorite();

        System.out.println("[PASS] Outfit creation");
    }

    public static void testUniqueId() {

        Outfit outfit1 = createOutfit();
        Outfit outfit2 = createOutfit();

        assert !outfit1.getId().equals(outfit2.getId());
        assert !outfit1.equals(outfit2);
        assert outfit1.equals(outfit1);

        System.out.println("[PASS] Unique ID");
    }

    public static void testEmptyOutfit() {

        Outfit outfit = new Outfit(
                "Empty outfit",
                Occasion.CASUAL
        );

        assert outfit.isEmpty();
        assert outfit.size() == 0;
        assert outfit.getItems().isEmpty();

        System.out.println("[PASS] Empty outfit");
    }

    public static void testAddItem() {

        Outfit outfit = new Outfit(
                "Casual Look",
                Occasion.CASUAL
        );

        ClothingItem shirt = createShirt();

        boolean added = outfit.addItem(shirt);

        assert added;
        assert outfit.size() == 1;
        assert !outfit.isEmpty();

        System.out.println("[PASS] Add item");
    }

    public static void testDuplicateItem() {

        Outfit outfit = new Outfit(
                "Casual Look",
                Occasion.CASUAL
        );

        ClothingItem shirt = createShirt();

        outfit.addItem(shirt);

        boolean added = outfit.addItem(shirt);

        assert !added;
        assert outfit.size() == 1;

        System.out.println("[PASS] Duplicate item rejected");
    }

    public static void testRemoveItem() {

        Outfit outfit = new Outfit(
                "Casual Look",
                Occasion.CASUAL
        );

        ClothingItem shirt = createShirt();

        outfit.addItem(shirt);

        boolean removed = outfit.removeItem(shirt);

        assert removed;
        assert outfit.isEmpty();
        assert !outfit.containsItem(shirt);

        boolean removedAgain = outfit.removeItem(shirt);

        assert !removedAgain;

        System.out.println("[PASS] Remove item");
    }

    public static void testContainsItem() {

        Outfit outfit = createOutfit();

        ClothingItem coat = createCoat();

        assert !outfit.containsItem(coat);

        outfit.addItem(coat);

        assert outfit.containsItem(coat);

        System.out.println("[PASS] Contains item");
    }

    public static void testHasCategory() {

        Outfit outfit = createOutfit();

        assert outfit.hasCategory(Category.TOP);
        assert outfit.hasCategory(Category.BOTTOM);
        assert !outfit.hasCategory(Category.DRESS);
        assert !outfit.hasCategory(Category.HIJAB);

        System.out.println("[PASS] Category verification");
    }

    public static void testTotalPrice() {

        Outfit outfit = createOutfit();

        BigDecimal expected = new BigDecimal("90.00");

        assert outfit.getTotalPrice()
                .compareTo(expected) == 0;

        outfit.addItem(createCoat());

        expected = new BigDecimal("210.00");

        assert outfit.getTotalPrice()
                .compareTo(expected) == 0;

        System.out.println("[PASS] Total price");
    }

    public static void testEmptyOutfitPrice() {

        Outfit outfit = new Outfit(
                "Empty",
                Occasion.CASUAL
        );

        assert outfit.getTotalPrice()
                .compareTo(BigDecimal.ZERO) == 0;

        System.out.println("[PASS] Empty outfit price");
    }

    public static void testSeasonCompatibility() {

        Outfit outfit = createOutfit();

        assert outfit.isSuitableFor(Season.SPRING);
        assert outfit.isSuitableFor(Season.SUMMER);

        assert !outfit.isSuitableFor(Season.WINTER);
        assert !outfit.isSuitableFor(Season.AUTUMN);

        System.out.println("[PASS] Season compatibility");
    }

    public static void testSeasonIncompatibility() {

        Outfit outfit = createOutfit();

        outfit.addItem(createCoat());

        assert !outfit.isSuitableFor(Season.SPRING);
        assert !outfit.isSuitableFor(Season.SUMMER);
        assert !outfit.isSuitableFor(Season.WINTER);
        assert !outfit.isSuitableFor(Season.AUTUMN);

        System.out.println("[PASS] Incompatible seasons");
    }

    public static void testFavorite() {

        Outfit outfit = createOutfit();

        assert !outfit.isFavorite();

        outfit.toggleFavorite();

        assert outfit.isFavorite();

        outfit.toggleFavorite();

        assert !outfit.isFavorite();

        System.out.println("[PASS] Favorite management");
    }

    public static void testRename() {

        Outfit outfit = createOutfit();

        outfit.rename("Italian Old Money");

        assert outfit.getName().equals("Italian Old Money");

        outfit.rename("  Vintage Academia  ");

        assert outfit.getName().equals("Vintage Academia");

        System.out.println("[PASS] Rename outfit");
    }

    public static void testChangeOccasion() {

        Outfit outfit = createOutfit();

        outfit.setOccasion(Occasion.WORK);

        assert outfit.getOccasion() == Occasion.WORK;

        outfit.setOccasion(Occasion.INTERVIEW);

        assert outfit.getOccasion() == Occasion.INTERVIEW;

        System.out.println("[PASS] Change occasion");
    }

    public static void testWearOutfit() {

        Outfit outfit = createOutfit();

        outfit.wear();
        outfit.wear();
        outfit.wear();

        for (ClothingItem item : outfit.getItems()) {

            assert item.getWearCount() == 3;
        }

        System.out.println("[PASS] Wear count increment");
    }

    public static void testClearOutfit() {

        Outfit outfit = createOutfit();

        assert outfit.size() == 2;

        outfit.clear();

        assert outfit.isEmpty();
        assert outfit.size() == 0;

        assert outfit.getTotalPrice()
                .compareTo(BigDecimal.ZERO) == 0;

        System.out.println("[PASS] Clear outfit");
    }

    public static void testEncapsulation() {

        Outfit outfit = createOutfit();

        try {

            outfit.getItems().clear();

            throw new AssertionError(
                    "Collection should be immutable"
            );

        } catch (UnsupportedOperationException expected) {

            assert outfit.size() == 2;

            System.out.println("[PASS] Encapsulation");
        }
    }

    public static void testInvalidName() {

        try {

            new Outfit(
                    "   ",
                    Occasion.CASUAL
            );

            throw new AssertionError(
                    "Empty name accepted"
            );

        } catch (IllegalArgumentException expected) {

            System.out.println("[PASS] Invalid name rejected");
        }
    }

    public static void testNullItem() {

        Outfit outfit = createOutfit();

        try {

            outfit.addItem(null);

            throw new AssertionError(
                    "Null item accepted"
            );

        } catch (NullPointerException expected) {

            assert outfit.size() == 2;

            System.out.println("[PASS] Null item rejected");
        }
    }

    public static void main(String[] args) {

        if (!OutfitTest.class.desiredAssertionStatus()) {

            throw new IllegalStateException(
                    "Enable assertions with -ea"
            );
        }

        testCreation();
        testUniqueId();
        testEmptyOutfit();
        testAddItem();
        testDuplicateItem();
        testRemoveItem();
        testContainsItem();
        testHasCategory();
        testTotalPrice();
        testEmptyOutfitPrice();
        testSeasonCompatibility();
        testSeasonIncompatibility();
        testFavorite();
        testRename();
        testChangeOccasion();
        testWearOutfit();
        testClearOutfit();
        testEncapsulation();
        testInvalidName();
        testNullItem();

        System.out.println("------------------------------");
        System.out.println("ALL 20 OUTFIT TESTS PASSED");
        System.out.println("------------------------------");
    }
}