package com.hercloset;

import com.hercloset.model.Category;
import com.hercloset.model.ClothingItem;
import com.hercloset.model.Color;
import com.hercloset.model.Occasion;
import com.hercloset.model.Outfit;
import com.hercloset.model.Season;
import com.hercloset.service.OutfitValidator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public class OutfitValidatorTest {

    private static final OutfitValidator validator =
            new OutfitValidator();

    private static ClothingItem createItem(
            Category category,
            Set<Season> seasons) {

        return new ClothingItem(
                category.getLabel(),
                category,
                Color.BEIGE,
                seasons,
                "Zara",
                new BigDecimal("30.00"),
                "image.png"
        );
    }

    private static ClothingItem createTop() {

        return createItem(
                Category.TOP,
                Set.of(Season.SPRING, Season.SUMMER)
        );
    }

    private static ClothingItem createBottom() {

        return createItem(
                Category.BOTTOM,
                Set.of(Season.ALL_SEASONS)
        );
    }

    private static ClothingItem createDress() {

        return createItem(
                Category.DRESS,
                Set.of(Season.SPRING, Season.SUMMER)
        );
    }

    private static ClothingItem createCoat() {

        return createItem(
                Category.OUTERWEAR,
                Set.of(Season.WINTER)
        );
    }

    private static Outfit createValidOutfit() {

        Outfit outfit = new Outfit(
                "University Look",
                Occasion.UNIVERSITY
        );

        outfit.addItem(createTop());
        outfit.addItem(createBottom());

        return outfit;
    }

    public static void testEmptyOutfit() {

        Outfit outfit = new Outfit(
                "Empty",
                Occasion.CASUAL
        );

        assert !validator.isValid(outfit);
        assert !validator.hasRequiredItems(outfit);
        assert !validator.hasCompatibleSeasons(outfit);

        System.out.println("[PASS] Empty outfit rejected");
    }

    public static void testTopAndBottom() {

        Outfit outfit = createValidOutfit();

        assert validator.hasRequiredItems(outfit);
        assert validator.isValid(outfit);

        System.out.println("[PASS] Top and bottom");
    }

    public static void testDressOnly() {

        Outfit outfit = new Outfit(
                "Summer Dress",
                Occasion.CASUAL
        );

        outfit.addItem(createDress());

        assert validator.hasRequiredItems(outfit);
        assert validator.isValid(outfit);

        System.out.println("[PASS] Dress only");
    }

    public static void testTopOnly() {

        Outfit outfit = new Outfit(
                "Top Only",
                Occasion.CASUAL
        );

        outfit.addItem(createTop());

        assert !validator.hasRequiredItems(outfit);
        assert !validator.isValid(outfit);

        System.out.println("[PASS] Top only rejected");
    }

    public static void testBottomOnly() {

        Outfit outfit = new Outfit(
                "Bottom Only",
                Occasion.CASUAL
        );

        outfit.addItem(createBottom());

        assert !validator.hasRequiredItems(outfit);
        assert !validator.isValid(outfit);

        System.out.println("[PASS] Bottom only rejected");
    }

    public static void testAccessoryOnly() {

        Outfit outfit = new Outfit(
                "Accessories",
                Occasion.CASUAL
        );

        outfit.addItem(
                createItem(
                        Category.ACCESSORY,
                        Set.of(Season.ALL_SEASONS)
                )
        );

        assert !validator.isValid(outfit);

        System.out.println("[PASS] Accessory only rejected");
    }

    public static void testLayering() {

        Outfit outfit = new Outfit(
                "Layering Look",
                Occasion.UNIVERSITY
        );

        outfit.addItem(createDress());
        outfit.addItem(createBottom());

        assert validator.isValid(outfit);

        System.out.println("[PASS] Layering outfit");
    }

    public static void testOutfitWithHijab() {

        Outfit outfit = createValidOutfit();

        outfit.addItem(
                createItem(
                        Category.HIJAB,
                        Set.of(Season.ALL_SEASONS)
                )
        );

        assert validator.isValid(outfit);
        assert outfit.hasCategory(Category.HIJAB);

        System.out.println("[PASS] Outfit with hijab");
    }

    public static void testCompatibleSeasons() {

        Outfit outfit = createValidOutfit();

        assert validator.hasCompatibleSeasons(outfit);

        assert validator.getCompatibleSeasons(outfit)
                .contains(Season.SPRING);

        assert validator.getCompatibleSeasons(outfit)
                .contains(Season.SUMMER);

        System.out.println("[PASS] Compatible seasons");
    }

    public static void testIncompatibleSeasons() {

        Outfit outfit = createValidOutfit();

        outfit.addItem(createCoat());

        assert !validator.hasCompatibleSeasons(outfit);
        assert !validator.isValid(outfit);

        System.out.println("[PASS] Incompatible seasons");
    }

    public static void testAllSeasons() {

        Outfit outfit = new Outfit(
                "All Seasons",
                Occasion.CASUAL
        );

        outfit.addItem(
                createItem(
                        Category.TOP,
                        Set.of(Season.ALL_SEASONS)
                )
        );

        outfit.addItem(createBottom());

        Set<Season> seasons =
                validator.getCompatibleSeasons(outfit);

        assert seasons.size() == 4;
        assert seasons.contains(Season.WINTER);
        assert seasons.contains(Season.SUMMER);
        assert seasons.contains(Season.SPRING);
        assert seasons.contains(Season.AUTUMN);
        assert validator.isValid(outfit);

        System.out.println("[PASS] All seasons");
    }

    public static void testSeasonIntersection() {

        Outfit outfit = createValidOutfit();

        outfit.addItem(
                createItem(
                        Category.OUTERWEAR,
                        Set.of(Season.SPRING, Season.AUTUMN)
                )
        );

        Set<Season> seasons =
                validator.getCompatibleSeasons(outfit);

        assert seasons.equals(Set.of(Season.SPRING));

        System.out.println("[PASS] Season intersection");
    }

    public static void testNoCommonSeason() {

        Outfit outfit = createValidOutfit();

        outfit.addItem(createCoat());

        Set<Season> seasons =
                validator.getCompatibleSeasons(outfit);

        assert seasons.isEmpty();

        System.out.println("[PASS] No common season");
    }

    public static void testValidationErrors() {

        Outfit outfit = new Outfit(
                "Invalid Outfit",
                Occasion.CASUAL
        );

        outfit.addItem(createTop());

        List<String> errors =
                validator.getValidationErrors(outfit);

        assert !errors.isEmpty();
        assert errors.size() == 1;
        assert errors.get(0).contains("dress");

        System.out.println("[PASS] Validation errors");
    }

    public static void testMultipleErrors() {

        Outfit outfit = new Outfit(
                "Multiple Errors",
                Occasion.CASUAL
        );

        outfit.addItem(createTop());
        outfit.addItem(createCoat());

        List<String> errors =
                validator.getValidationErrors(outfit);

        assert errors.size() == 2;

        System.out.println("[PASS] Multiple errors");
    }

    public static void testValidOutfitValidation() {

        Outfit outfit = createValidOutfit();

        validator.validate(outfit);

        assert validator.getValidationErrors(outfit)
                .isEmpty();

        System.out.println("[PASS] Valid outfit validation");
    }

    public static void testInvalidOutfitValidation() {

        Outfit outfit = new Outfit(
                "Invalid",
                Occasion.CASUAL
        );

        try {

            validator.validate(outfit);

            throw new AssertionError(
                    "Invalid outfit accepted"
            );

        } catch (IllegalArgumentException expected) {

            assert !expected.getMessage().isBlank();

            System.out.println("[PASS] Invalid outfit rejected");
        }
    }

    public static void testNullOutfit() {

        try {

            validator.isValid(null);

            throw new AssertionError(
                    "Null outfit accepted"
            );

        } catch (NullPointerException expected) {

            System.out.println("[PASS] Null outfit rejected");
        }
    }

    public static void main(String[] args) {

        if (!OutfitValidatorTest.class
                .desiredAssertionStatus()) {

            throw new IllegalStateException(
                    "Enable assertions with -ea"
            );
        }

        testEmptyOutfit();
        testTopAndBottom();
        testDressOnly();
        testTopOnly();
        testBottomOnly();
        testAccessoryOnly();
        testLayering();
        testOutfitWithHijab();
        testCompatibleSeasons();
        testIncompatibleSeasons();
        testAllSeasons();
        testSeasonIntersection();
        testNoCommonSeason();
        testValidationErrors();
        testMultipleErrors();
        testValidOutfitValidation();
        testInvalidOutfitValidation();
        testNullOutfit();

        System.out.println("--------------------------------");
        System.out.println("ALL 18 VALIDATOR TESTS PASSED");
        System.out.println("--------------------------------");
    }
}