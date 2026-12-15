package com.hercloset;

import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Color;
import com.hercloset.model.Occasion;
import com.hercloset.model.Outfit;
import com.hercloset.model.Season;

import com.hercloset.service.OutfitManager;
import com.hercloset.service.OutfitStatistics;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class OutfitStatisticsTest {

    private static ClothingItem createItem(
            String name,
            Category category,
            Color color,
            String price,
            Set<Season> seasons) {

        return new ClothingItem(
                name,
                category,
                color,
                seasons,
                "Zara",
                new BigDecimal(price),
                "image.png"
        );
    }

    private static OutfitManager createManager() {

        OutfitManager manager = new OutfitManager();

        ClothingItem shirt = createItem(
                "Chemise",
                Category.TOP,
                Color.WHITE,
                "30.00",
                Set.of(Season.SPRING, Season.SUMMER)
        );

        ClothingItem jeans = createItem(
                "Jean",
                Category.BOTTOM,
                Color.BLUE,
                "50.00",
                Set.of(Season.ALL_SEASONS)
        );

        ClothingItem skirt = createItem(
                "Jupe",
                Category.BOTTOM,
                Color.BLACK,
                "40.00",
                Set.of(Season.SPRING)
        );

        ClothingItem bag = createItem(
                "Sac",
                Category.BAG,
                Color.BROWN,
                "20.00",
                Set.of(Season.ALL_SEASONS)
        );

        ClothingItem dress = createItem(
                "Robe",
                Category.DRESS,
                Color.BURGUNDY,
                "100.00",
                Set.of(Season.ALL_SEASONS)
        );

        Outfit outfit1 = new Outfit(
                "University Look",
                Occasion.UNIVERSITY
        );

        outfit1.addItem(shirt);
        outfit1.addItem(jeans);
        outfit1.toggleFavorite();

        Outfit outfit2 = new Outfit(
                "Vintage Academia",
                Occasion.UNIVERSITY
        );

        outfit2.addItem(shirt);
        outfit2.addItem(skirt);
        outfit2.addItem(bag);
        outfit2.toggleFavorite();

        Outfit outfit3 = new Outfit(
                "Italian Old Money",
                Occasion.FORMAL
        );

        outfit3.addItem(dress);

        manager.addOutfit(outfit1);
        manager.addOutfit(outfit2);
        manager.addOutfit(outfit3);

        return manager;
    }

    private static OutfitStatistics createStatistics() {

        return new OutfitStatistics(createManager());
    }

    public static void testTotalOutfits() {

        OutfitStatistics stats = createStatistics();

        assert stats.getTotalOutfits() == 3;

        System.out.println("[PASS] Total outfits");
    }

    public static void testFavoriteCount() {

        OutfitStatistics stats = createStatistics();

        assert stats.getFavoriteCount() == 2;

        System.out.println("[PASS] Favorite count");
    }

    public static void testFavoritePercentage() {

        OutfitStatistics stats = createStatistics();

        double expected = 200.0 / 3.0;

        assert Math.abs(
                stats.getFavoritePercentage() - expected
        ) < 0.0001;

        System.out.println("[PASS] Favorite percentage");
    }

    public static void testTotalOutfitValue() {

        OutfitStatistics stats = createStatistics();

        assert stats.getTotalOutfitValue()
                .compareTo(new BigDecimal("270.00")) == 0;

        System.out.println("[PASS] Total outfit value");
    }

    public static void testAverageOutfitPrice() {

        OutfitStatistics stats = createStatistics();

        assert stats.getAverageOutfitPrice()
                .compareTo(new BigDecimal("90.00")) == 0;

        System.out.println("[PASS] Average outfit price");
    }

    public static void testMostExpensiveOutfit() {

        OutfitStatistics stats = createStatistics();

        Outfit outfit = stats.getMostExpensiveOutfit()
                .orElseThrow();

        assert outfit.getName()
                .equals("Italian Old Money");

        System.out.println("[PASS] Most expensive outfit");
    }

    public static void testCheapestOutfit() {

        OutfitStatistics stats = createStatistics();

        Outfit outfit = stats.getCheapestOutfit()
                .orElseThrow();

        assert outfit.getName()
                .equals("University Look");

        System.out.println("[PASS] Cheapest outfit");
    }

    public static void testAverageItemsPerOutfit() {

        OutfitStatistics stats = createStatistics();

        assert Math.abs(
                stats.getAverageItemsPerOutfit() - 2.0
        ) < 0.0001;

        System.out.println("[PASS] Average items per outfit");
    }

    public static void testLargestOutfit() {

        OutfitStatistics stats = createStatistics();

        Outfit outfit = stats.getLargestOutfit()
                .orElseThrow();

        assert outfit.size() == 3;

        assert outfit.getName()
                .equals("Vintage Academia");

        System.out.println("[PASS] Largest outfit");
    }

    public static void testSmallestOutfit() {

        OutfitStatistics stats = createStatistics();

        Outfit outfit = stats.getSmallestOutfit()
                .orElseThrow();

        assert outfit.size() == 1;

        assert outfit.getName()
                .equals("Italian Old Money");

        System.out.println("[PASS] Smallest outfit");
    }

    public static void testOccasionDistribution() {

        OutfitStatistics stats = createStatistics();

        Map<Occasion, Long> result =
                stats.getOccasionDistribution();

        assert result.size() == 2;
        assert result.get(Occasion.UNIVERSITY) == 2L;
        assert result.get(Occasion.FORMAL) == 1L;

        System.out.println("[PASS] Occasion distribution");
    }

    public static void testDominantOccasion() {

        OutfitStatistics stats = createStatistics();

        assert stats.getDominantOccasion()
                .orElseThrow() == Occasion.UNIVERSITY;

        System.out.println("[PASS] Dominant occasion");
    }

    public static void testSeasonDistribution() {

        OutfitStatistics stats = createStatistics();

        Map<Season, Long> result =
                stats.getSeasonDistribution();

        assert result.get(Season.SPRING) == 3L;
        assert result.get(Season.SUMMER) == 2L;
        assert result.get(Season.AUTUMN) == 1L;
        assert result.get(Season.WINTER) == 1L;

        System.out.println("[PASS] Season distribution");
    }

    public static void testDistinctItems() {

        OutfitStatistics stats = createStatistics();

        List<ClothingItem> items =
                stats.getDistinctItems();

        assert items.size() == 5;

        long shirts = items.stream()
                .filter(item ->
                        item.getName().equals("Chemise")
                )
                .count();

        assert shirts == 1;

        System.out.println("[PASS] Distinct items");
    }

    public static void testDistinctItemCount() {

        OutfitStatistics stats = createStatistics();

        assert stats.getDistinctItemCount() == 5;

        System.out.println("[PASS] Distinct item count");
    }

    public static void testDistinctItemsValue() {

        OutfitStatistics stats = createStatistics();

        assert stats.getDistinctItemsValue()
                .compareTo(new BigDecimal("240.00")) == 0;

        System.out.println("[PASS] Distinct items value");
    }

    public static void testItemFrequency() {

        OutfitStatistics stats = createStatistics();

        Map<ClothingItem, Long> frequencies =
                stats.getItemFrequency();

        assert frequencies.size() == 5;

        for (Map.Entry<ClothingItem, Long> entry
                : frequencies.entrySet()) {

            if (entry.getKey().getName().equals("Chemise")) {

                assert entry.getValue() == 2L;

            } else {

                assert entry.getValue() == 1L;
            }
        }

        System.out.println("[PASS] Item frequency");
    }

    public static void testMostUsedItem() {

        OutfitStatistics stats = createStatistics();

        ClothingItem item = stats.getMostUsedItem()
                .orElseThrow();

        assert item.getName().equals("Chemise");

        System.out.println("[PASS] Most used item");
    }

    public static void testColorDistribution() {

        OutfitStatistics stats = createStatistics();

        Map<Color, Long> distribution =
                stats.getColorDistribution();

        assert distribution.get(Color.WHITE) == 2L;
        assert distribution.get(Color.BLUE) == 1L;
        assert distribution.get(Color.BLACK) == 1L;
        assert distribution.get(Color.BROWN) == 1L;
        assert distribution.get(Color.BURGUNDY) == 1L;

        System.out.println("[PASS] Color distribution");
    }

    public static void testDominantColor() {

        OutfitStatistics stats = createStatistics();

        assert stats.getDominantColor()
                .orElseThrow() == Color.WHITE;

        System.out.println("[PASS] Dominant color");
    }

    public static void testCategoryDistribution() {

        OutfitStatistics stats = createStatistics();

        Map<Category, Long> distribution =
                stats.getCategoryDistribution();

        assert distribution.get(Category.TOP) == 2L;
        assert distribution.get(Category.BOTTOM) == 2L;
        assert distribution.get(Category.BAG) == 1L;
        assert distribution.get(Category.DRESS) == 1L;

        System.out.println("[PASS] Category distribution");
    }

    public static void testTopExpensiveOutfits() {

        OutfitStatistics stats = createStatistics();

        List<Outfit> outfits =
                stats.getTopExpensiveOutfits(2);

        assert outfits.size() == 2;

        assert outfits.get(0).getName()
                .equals("Italian Old Money");

        assert outfits.get(1).getName()
                .equals("Vintage Academia");

        assert stats.getTopExpensiveOutfits(0).isEmpty();

        try {

            stats.getTopExpensiveOutfits(-1);

            throw new AssertionError(
                    "Negative limit accepted"
            );

        } catch (IllegalArgumentException expected) {
            // Expected exception.
        }

        System.out.println("[PASS] Top expensive outfits");
    }

    public static void testRecentOutfits() {

        OutfitStatistics stats = createStatistics();

        List<Outfit> outfits =
                stats.getRecentOutfits(2);

        assert outfits.size() == 2;

        assert !outfits.get(0)
                .getCreatedAt()
                .isBefore(outfits.get(1).getCreatedAt());

        assert stats.getRecentOutfits(0).isEmpty();

        assert stats.getRecentOutfits(10).size() == 3;

        try {

            stats.getRecentOutfits(-1);

            throw new AssertionError(
                    "Negative limit accepted"
            );

        } catch (IllegalArgumentException expected) {
            // Expected exception.
        }

        System.out.println("[PASS] Recent outfits");
    }

    public static void testEmptyManager() {

        OutfitStatistics stats =
                new OutfitStatistics(new OutfitManager());

        assert stats.getTotalOutfits() == 0;
        assert stats.getFavoriteCount() == 0;
        assert stats.getFavoritePercentage() == 0.0;
        assert stats.getAverageItemsPerOutfit() == 0.0;

        assert stats.getTotalOutfitValue()
                .compareTo(BigDecimal.ZERO) == 0;

        assert stats.getAverageOutfitPrice()
                .compareTo(BigDecimal.ZERO) == 0;

        assert stats.getDistinctItemsValue()
                .compareTo(BigDecimal.ZERO) == 0;

        assert stats.getCheapestOutfit().isEmpty();
        assert stats.getMostExpensiveOutfit().isEmpty();
        assert stats.getLargestOutfit().isEmpty();
        assert stats.getSmallestOutfit().isEmpty();
        assert stats.getDominantColor().isEmpty();
        assert stats.getDominantOccasion().isEmpty();
        assert stats.getMostUsedItem().isEmpty();
        assert stats.getDistinctItems().isEmpty();
        assert stats.getRecentOutfits(5).isEmpty();

        System.out.println("[PASS] Empty manager");
    }

    public static void main(String[] args) {

        if (!OutfitStatisticsTest.class
                .desiredAssertionStatus()) {

            throw new IllegalStateException(
                    "Enable assertions with -ea"
            );
        }

        testTotalOutfits();
        testFavoriteCount();
        testFavoritePercentage();
        testTotalOutfitValue();
        testAverageOutfitPrice();
        testMostExpensiveOutfit();
        testCheapestOutfit();
        testAverageItemsPerOutfit();
        testLargestOutfit();
        testSmallestOutfit();
        testOccasionDistribution();
        testDominantOccasion();
        testSeasonDistribution();
        testDistinctItems();
        testDistinctItemCount();
        testDistinctItemsValue();
        testItemFrequency();
        testMostUsedItem();
        testColorDistribution();
        testDominantColor();
        testCategoryDistribution();
        testTopExpensiveOutfits();
        testRecentOutfits();
        testEmptyManager();

        System.out.println("----------------------------------");
        System.out.println("ALL 24 OUTFIT STATISTICS TESTS PASSED");
        System.out.println("----------------------------------");
    }
}