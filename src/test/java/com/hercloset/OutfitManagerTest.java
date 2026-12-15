package com.hercloset;

import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Color;
import com.hercloset.model.Occasion;
import com.hercloset.model.Outfit;
import com.hercloset.model.Season;
import com.hercloset.service.OutfitManager;
import com.hercloset.service.OutfitValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class OutfitManagerTest {

    private static ClothingItem createItem(
            Category category,
            String price,
            Set<Season> seasons) {

        return new ClothingItem(
                category.getLabel(),
                category,
                Color.BEIGE,
                seasons,
                "Zara",
                new BigDecimal(price),
                "image.png"
        );
    }

    private static Outfit createUniversityOutfit() {

        Outfit outfit = new Outfit(
                "University Look",
                Occasion.UNIVERSITY
        );

        outfit.addItem(
                createItem(
                        Category.TOP,
                        "30.00",
                        Set.of(Season.SPRING, Season.SUMMER)
                )
        );

        outfit.addItem(
                createItem(
                        Category.BOTTOM,
                        "50.00",
                        Set.of(Season.ALL_SEASONS)
                )
        );

        return outfit;
    }

    private static Outfit createFormalOutfit() {

        Outfit outfit = new Outfit(
                "Italian Old Money",
                Occasion.FORMAL
        );

        outfit.addItem(
                createItem(
                        Category.DRESS,
                        "150.00",
                        Set.of(Season.ALL_SEASONS)
                )
        );

        outfit.addItem(
                createItem(
                        Category.BAG,
                        "50.00",
                        Set.of(Season.ALL_SEASONS)
                )
        );

        return outfit;
    }

    private static OutfitManager createManager() {

        OutfitManager manager = new OutfitManager();

        manager.addOutfit(createUniversityOutfit());
        manager.addOutfit(createFormalOutfit());

        return manager;
    }

    public static void testCreation() {

        OutfitManager manager = new OutfitManager();

        assert manager.isEmpty();
        assert manager.size() == 0;
        assert manager.getAllOutfits().isEmpty();

        System.out.println("[PASS] Manager creation");
    }

    public static void testAddOutfit() {

        OutfitManager manager = new OutfitManager();

        Outfit outfit = createUniversityOutfit();

        boolean added = manager.addOutfit(outfit);

        assert added;
        assert manager.size() == 1;
        assert !manager.isEmpty();

        System.out.println("[PASS] Add outfit");
    }

    public static void testDuplicateOutfit() {

        OutfitManager manager = new OutfitManager();

        Outfit outfit = createUniversityOutfit();

        manager.addOutfit(outfit);

        boolean added = manager.addOutfit(outfit);

        assert !added;
        assert manager.size() == 1;

        System.out.println("[PASS] Duplicate rejected");
    }

    public static void testInvalidOutfit() {

        OutfitManager manager = new OutfitManager();

        Outfit invalid = new Outfit(
                "Invalid Outfit",
                Occasion.CASUAL
        );

        try {
            manager.addOutfit(invalid);

            throw new AssertionError(
                    "Invalid outfit accepted"
            );

        } catch (IllegalArgumentException expected) {

            assert manager.isEmpty();

            System.out.println("[PASS] Invalid outfit rejected");
        }
    }

    public static void testRemoveOutfit() {

        OutfitManager manager = new OutfitManager();

        Outfit outfit = createUniversityOutfit();

        manager.addOutfit(outfit);

        boolean removed =
                manager.removeOutfit(outfit.getId());

        assert removed;
        assert manager.isEmpty();

        System.out.println("[PASS] Remove outfit");
    }

    public static void testRemoveUnknownOutfit() {

        OutfitManager manager = createManager();

        boolean removed =
                manager.removeOutfit(UUID.randomUUID());

        assert !removed;
        assert manager.size() == 2;

        System.out.println("[PASS] Unknown outfit removal");
    }

    public static void testFindById() {

        OutfitManager manager = new OutfitManager();

        Outfit outfit = createUniversityOutfit();

        manager.addOutfit(outfit);

        Outfit result = manager.findById(outfit.getId())
                .orElseThrow();

        assert result.equals(outfit);

        System.out.println("[PASS] Find by ID");
    }

    public static void testUnknownId() {

        OutfitManager manager = createManager();

        assert manager.findById(UUID.randomUUID())
                .isEmpty();

        System.out.println("[PASS] Unknown ID");
    }

    public static void testFindByName() {

        OutfitManager manager = createManager();

        List<Outfit> result =
                manager.findByName("University");

        assert result.size() == 1;

        assert result.get(0).getName()
                .equals("University Look");

        assert manager.findByName("Unknown").isEmpty();

        System.out.println("[PASS] Find by name");
    }

    public static void testCaseInsensitiveSearch() {

        OutfitManager manager = createManager();

        assert manager.findByName("UNIVERSITY").size() == 1;
        assert manager.findByName("university").size() == 1;
        assert manager.findByName("UnIvErSiTy").size() == 1;

        System.out.println("[PASS] Case insensitive search");
    }

    public static void testFilterByOccasion() {

        OutfitManager manager = createManager();

        List<Outfit> result =
                manager.filterByOccasion(Occasion.FORMAL);

        assert result.size() == 1;
        assert result.get(0).getOccasion() == Occasion.FORMAL;

        assert manager.filterByOccasion(Occasion.SPORT)
                .isEmpty();

        System.out.println("[PASS] Filter by occasion");
    }

    public static void testFilterBySeason() {

        OutfitManager manager = createManager();

        assert manager.filterBySeason(Season.SUMMER)
                .size() == 2;

        assert manager.filterBySeason(Season.WINTER)
                .size() == 1;

        assert manager.filterBySeason(Season.SPRING)
                .size() == 2;

        assert manager.filterBySeason(Season.AUTUMN)
                .size() == 1;

        System.out.println("[PASS] Filter by season");
    }

    public static void testAddFavorite() {

        OutfitManager manager = new OutfitManager();

        Outfit outfit = createUniversityOutfit();

        manager.addOutfit(outfit);

        boolean changed =
                manager.toggleFavorite(outfit.getId());

        assert changed;
        assert outfit.isFavorite();
        assert manager.getFavorites().size() == 1;
        assert manager.getFavorites().contains(outfit);

        System.out.println("[PASS] Add favorite");
    }

    public static void testRemoveFavorite() {

        OutfitManager manager = new OutfitManager();

        Outfit outfit = createFormalOutfit();

        manager.addOutfit(outfit);

        manager.toggleFavorite(outfit.getId());
        manager.toggleFavorite(outfit.getId());

        assert !outfit.isFavorite();
        assert manager.getFavorites().isEmpty();

        System.out.println("[PASS] Remove favorite");
    }

    public static void testWearOutfit() {

        OutfitManager manager = new OutfitManager();

        Outfit outfit = createUniversityOutfit();

        manager.addOutfit(outfit);

        boolean worn = manager.wearOutfit(outfit.getId());

        assert worn;

        for (ClothingItem item : outfit.getItems()) {
            assert item.getWearCount() == 1;
        }

        assert !manager.wearOutfit(UUID.randomUUID());

        System.out.println("[PASS] Wear outfit");
    }

    public static void testMostExpensiveOutfit() {

        OutfitManager manager = createManager();

        Outfit result = manager.getMostExpensiveOutfit()
                .orElseThrow();

        assert result.getName()
                .equals("Italian Old Money");

        assert result.getTotalPrice()
                .compareTo(new BigDecimal("200.00")) == 0;

        System.out.println("[PASS] Most expensive outfit");
    }

    public static void testCheapestOutfit() {

        OutfitManager manager = createManager();

        Outfit result = manager.getCheapestOutfit()
                .orElseThrow();

        assert result.getName()
                .equals("University Look");

        assert result.getTotalPrice()
                .compareTo(new BigDecimal("80.00")) == 0;

        System.out.println("[PASS] Cheapest outfit");
    }

    public static void testEmptyCollection() {

        OutfitManager manager = new OutfitManager();

        assert manager.getMostExpensiveOutfit().isEmpty();
        assert manager.getCheapestOutfit().isEmpty();
        assert manager.getFavorites().isEmpty();
        assert manager.getAllOutfits().isEmpty();

        System.out.println("[PASS] Empty collection");
    }

    public static void testEncapsulation() {

        OutfitManager manager = createManager();

        try {

            manager.getAllOutfits().clear();

            throw new AssertionError(
                    "Collection should be immutable"
            );

        } catch (UnsupportedOperationException expected) {

            assert manager.size() == 2;

            System.out.println("[PASS] Encapsulation");
        }
    }

    public static void testDependencyInjection() {

        OutfitValidator validator = new OutfitValidator() {

            @Override
            public void validate(Outfit outfit) {
                throw new IllegalArgumentException(
                        "Rejected by custom validator"
                );
            }
        };

        OutfitManager manager =
                new OutfitManager(validator);

        try {

            manager.addOutfit(createUniversityOutfit());

            throw new AssertionError(
                    "Injected validator was not used"
            );

        } catch (IllegalArgumentException expected) {

            assert expected.getMessage()
                    .equals("Rejected by custom validator");

            assert manager.isEmpty();

            System.out.println("[PASS] Dependency injection");
        }
    }

    public static void main(String[] args) {

        if (!OutfitManagerTest.class
                .desiredAssertionStatus()) {

            throw new IllegalStateException(
                    "Enable assertions with -ea"
            );
        }

        testCreation();
        testAddOutfit();
        testDuplicateOutfit();
        testInvalidOutfit();
        testRemoveOutfit();
        testRemoveUnknownOutfit();
        testFindById();
        testUnknownId();
        testFindByName();
        testCaseInsensitiveSearch();
        testFilterByOccasion();
        testFilterBySeason();
        testAddFavorite();
        testRemoveFavorite();
        testWearOutfit();
        testMostExpensiveOutfit();
        testCheapestOutfit();
        testEmptyCollection();
        testEncapsulation();
        testDependencyInjection();

        System.out.println("--------------------------------");
        System.out.println("ALL 20 MANAGER TESTS PASSED");
        System.out.println("--------------------------------");
    }
}