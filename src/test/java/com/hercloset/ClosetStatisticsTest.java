package com.hercloset;

import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Closet;
import com.hercloset.model.Color;
import com.hercloset.model.Season;
import com.hercloset.service.ClosetStatistics;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ClosetStatisticsTest {

    private static ClothingItem createItem(
            String name,
            Category category,
            Color color,
            String brand,
            String price,
            int wearCount,
            Set<Season> seasons) {

        ClothingItem item = new ClothingItem(
                name,
                category,
                color,
                seasons,
                brand,
                new BigDecimal(price),
                "image.png"
        );

        for (int i = 0; i < wearCount; i++) {
            item.wear();
        }

        return item;
    }

    private static Closet createCloset() {

        Closet closet = new Closet();

        closet.addItem(
                createItem(
                        "Chemise",
                        Category.TOP,
                        Color.WHITE,
                        "Zara",
                        "30.00",
                        5,
                        Set.of(Season.SPRING, Season.SUMMER)
                )
        );

        closet.addItem(
                createItem(
                        "Jean",
                        Category.BOTTOM,
                        Color.BLUE,
                        "Levis",
                        "60.00",
                        3,
                        Set.of(Season.ALL_SEASONS)
                )
        );

        closet.addItem(
                createItem(
                        "Hijab",
                        Category.HIJAB,
                        Color.BEIGE,
                        "Zara",
                        "10.00",
                        0,
                        Set.of(Season.ALL_SEASONS)
                )
        );

        closet.addItem(
                createItem(
                        "Blouse",
                        Category.TOP,
                        Color.WHITE,
                        "Zara",
                        "20.00",
                        2,
                        Set.of(Season.SPRING)
                )
        );

        return closet;
    }

    private static ClosetStatistics createStatistics() {

        return new ClosetStatistics(createCloset());
    }

    public static void testTotalItems() {

        ClosetStatistics stats = createStatistics();

        assert stats.getTotalItems() == 4;

        System.out.println("[PASS] Total items");
    }

    public static void testTotalValue() {

        ClosetStatistics stats = createStatistics();

        assert stats.getTotalValue()
                .compareTo(new BigDecimal("120.00")) == 0;

        System.out.println("[PASS] Total value");
    }

    public static void testAveragePrice() {

        ClosetStatistics stats = createStatistics();

        assert stats.getAveragePrice()
                .compareTo(new BigDecimal("30.00")) == 0;

        System.out.println("[PASS] Average price");
    }

    public static void testMostExpensiveItem() {

        ClosetStatistics stats = createStatistics();

        ClothingItem item = stats.getMostExpensiveItem()
                .orElseThrow();

        assert item.getName().equals("Jean");

        assert item.getPrice()
                .compareTo(new BigDecimal("60.00")) == 0;

        System.out.println("[PASS] Most expensive item");
    }

    public static void testCheapestItem() {

        ClosetStatistics stats = createStatistics();

        ClothingItem item = stats.getCheapestItem()
                .orElseThrow();

        assert item.getName().equals("Hijab");

        assert item.getPrice()
                .compareTo(new BigDecimal("10.00")) == 0;

        System.out.println("[PASS] Cheapest item");
    }

    public static void testMostWornItem() {

        ClosetStatistics stats = createStatistics();

        ClothingItem item = stats.getMostWornItem()
                .orElseThrow();

        assert item.getName().equals("Chemise");
        assert item.getWearCount() == 5;

        System.out.println("[PASS] Most worn item");
    }

    public static void testLeastWornItem() {

        ClosetStatistics stats = createStatistics();

        ClothingItem item = stats.getLeastWornItem()
                .orElseThrow();

        assert item.getName().equals("Hijab");
        assert item.getWearCount() == 0;

        System.out.println("[PASS] Least worn item");
    }

    public static void testNeverWornItems() {

        ClosetStatistics stats = createStatistics();

        List<ClothingItem> items =
                stats.getNeverWornItems();

        assert items.size() == 1;
        assert items.get(0).getName().equals("Hijab");

        System.out.println("[PASS] Never worn items");
    }

    public static void testNeverWornCount() {

        ClosetStatistics stats = createStatistics();

        assert stats.getNeverWornCount() == 1;

        System.out.println("[PASS] Never worn count");
    }

    public static void testTotalWearCount() {

        ClosetStatistics stats = createStatistics();

        assert stats.getTotalWearCount() == 10;

        System.out.println("[PASS] Total wear count");
    }

    public static void testUsagePercentage() {

        ClosetStatistics stats = createStatistics();

        assert Math.abs(
                stats.getUsagePercentage() - 75.0
        ) < 0.0001;

        System.out.println("[PASS] Usage percentage");
    }

    public static void testGlobalCostPerWear() {

        ClosetStatistics stats = createStatistics();

        BigDecimal result = stats.getGlobalCostPerWear()
                .orElseThrow();

        assert result.compareTo(
                new BigDecimal("12.00")
        ) == 0;

        System.out.println("[PASS] Global cost per wear");
    }

    public static void testColorDistribution() {

        ClosetStatistics stats = createStatistics();

        Map<Color, Long> result =
                stats.getColorDistribution();

        assert result.size() == 3;
        assert result.get(Color.WHITE) == 2L;
        assert result.get(Color.BLUE) == 1L;
        assert result.get(Color.BEIGE) == 1L;

        System.out.println("[PASS] Color distribution");
    }

    public static void testCategoryDistribution() {

        ClosetStatistics stats = createStatistics();

        Map<Category, Long> result =
                stats.getCategoryDistribution();

        assert result.get(Category.TOP) == 2L;
        assert result.get(Category.BOTTOM) == 1L;
        assert result.get(Category.HIJAB) == 1L;

        System.out.println("[PASS] Category distribution");
    }

    public static void testBrandDistribution() {

        ClosetStatistics stats = createStatistics();

        Map<String, Long> result =
                stats.getBrandDistribution();

        assert result.get("Zara") == 3L;
        assert result.get("Levis") == 1L;

        System.out.println("[PASS] Brand distribution");
    }

    public static void testSeasonDistribution() {

        ClosetStatistics stats = createStatistics();

        Map<Season, Long> result =
                stats.getSeasonDistribution();

        assert result.size() == 4;
        assert result.get(Season.SPRING) == 4L;
        assert result.get(Season.SUMMER) == 3L;
        assert result.get(Season.WINTER) == 2L;
        assert result.get(Season.AUTUMN) == 2L;

        System.out.println("[PASS] Season distribution");
    }

    public static void testDominantColor() {

        ClosetStatistics stats = createStatistics();

        assert stats.getDominantColor()
                .orElseThrow() == Color.WHITE;

        System.out.println("[PASS] Dominant color");
    }

    public static void testDominantCategory() {

        ClosetStatistics stats = createStatistics();

        assert stats.getDominantCategory()
                .orElseThrow() == Category.TOP;

        System.out.println("[PASS] Dominant category");
    }

    public static void testDominantBrand() {

        ClosetStatistics stats = createStatistics();

        assert stats.getDominantBrand()
                .orElseThrow()
                .equals("Zara");

        System.out.println("[PASS] Dominant brand");
    }

    public static void testTopWornItems() {

        ClosetStatistics stats = createStatistics();

        List<ClothingItem> items =
                stats.getTopWornItems(2);

        assert items.size() == 2;

        assert items.get(0).getName().equals("Chemise");
        assert items.get(1).getName().equals("Jean");

        assert stats.getTopWornItems(0).isEmpty();

        assert stats.getTopWornItems(100).size() == 3;

        System.out.println("[PASS] Top worn items");
    }

    public static void testNeverWornValue() {

        ClosetStatistics stats = createStatistics();

        assert stats.getNeverWornValue()
                .compareTo(new BigDecimal("10.00")) == 0;

        System.out.println("[PASS] Never worn value");
    }

    public static void testEmptyCloset() {

        ClosetStatistics stats =
                new ClosetStatistics(new Closet());

        assert stats.getTotalItems() == 0;

        assert stats.getTotalValue()
                .compareTo(BigDecimal.ZERO) == 0;

        assert stats.getAveragePrice()
                .compareTo(BigDecimal.ZERO) == 0;

        assert stats.getUsagePercentage() == 0.0;

        assert stats.getMostExpensiveItem().isEmpty();
        assert stats.getCheapestItem().isEmpty();
        assert stats.getMostWornItem().isEmpty();
        assert stats.getLeastWornItem().isEmpty();
        assert stats.getGlobalCostPerWear().isEmpty();
        assert stats.getDominantColor().isEmpty();
        assert stats.getDominantBrand().isEmpty();
        assert stats.getDominantCategory().isEmpty();

        System.out.println("[PASS] Empty closet");
    }

    public static void testNegativeLimit() {

        ClosetStatistics stats = createStatistics();

        try {

            stats.getTopWornItems(-1);

            throw new AssertionError(
                    "Negative limit accepted"
            );

        } catch (IllegalArgumentException expected) {

            System.out.println("[PASS] Negative limit rejected");
        }
    }

    public static void testDynamicStatistics() {

        Closet closet = createCloset();

        ClosetStatistics stats =
                new ClosetStatistics(closet);

        assert stats.getTotalItems() == 4;

        closet.addItem(
                createItem(
                        "Blazer",
                        Category.OUTERWEAR,
                        Color.BLACK,
                        "Mango",
                        "80.00",
                        4,
                        Set.of(Season.AUTUMN)
                )
        );

        assert stats.getTotalItems() == 5;

        assert stats.getTotalValue()
                .compareTo(new BigDecimal("200.00")) == 0;

        assert stats.getTotalWearCount() == 14;

        assert Math.abs(
                stats.getUsagePercentage() - 80.0
        ) < 0.0001;

        System.out.println("[PASS] Dynamic statistics");
    }

    public static void main(String[] args) {

        if (!ClosetStatisticsTest.class
                .desiredAssertionStatus()) {

            throw new IllegalStateException(
                    "Enable assertions with -ea"
            );
        }

        testTotalItems();
        testTotalValue();
        testAveragePrice();
        testMostExpensiveItem();
        testCheapestItem();
        testMostWornItem();
        testLeastWornItem();
        testNeverWornItems();
        testNeverWornCount();
        testTotalWearCount();
        testUsagePercentage();
        testGlobalCostPerWear();
        testColorDistribution();
        testCategoryDistribution();
        testBrandDistribution();
        testSeasonDistribution();
        testDominantColor();
        testDominantCategory();
        testDominantBrand();
        testTopWornItems();
        testNeverWornValue();
        testEmptyCloset();
        testNegativeLimit();
        testDynamicStatistics();

        System.out.println("----------------------------------");
        System.out.println("ALL 24 CLOSET STATISTICS TESTS PASSED");
        System.out.println("----------------------------------");
    }
}