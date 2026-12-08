package use_case.food_bank.edit_food;

import entity.FoodItem;
import entity.NutritionTotals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Edit Food interactor.
 *
 * Uses fake implementations of the data access and output
 * boundaries to test business rules independently of Swing
 * and persistent storage.
 *
 * Tests successful editing, ID preservation, duplicate-name
 * detection, nutritional validation, and storage failures.
 */
class EditFoodInteractorTest {

    private static final String CHICKEN_ID = "food-1";
    private static final String RICE_ID = "food-2";
    private static final double DELTA = 0.0001;

    private FakeFoodDataAccess dataAccess;
    private FakePresenter presenter;
    private EditFoodInteractor interactor;

    /**
     * Initializes fresh dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        dataAccess = new FakeFoodDataAccess();
        presenter = new FakePresenter();

        dataAccess.addInitialFood(new FoodItem(
                CHICKEN_ID,
                "Chicken Breast",
                new NutritionTotals(165, 31, 0, 3.6)
        ));

        dataAccess.addInitialFood(new FoodItem(
                RICE_ID,
                "Brown Rice",
                new NutritionTotals(111, 2.6, 23, 0.9)
        ));

        interactor = new EditFoodInteractor(
                dataAccess, presenter);
    }

    /**
     * Verifies that a food can be renamed and updated.
     */
    @Test
    void editsExistingFoodSuccessfully() {
        interactor.execute(new EditFoodInputData(
                CHICKEN_ID, "Grilled Chicken",
                180, 32, 1, 4
        ));

        assertTrue(presenter.success);
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);

        FoodItem updated = dataAccess.getFoodById(CHICKEN_ID);

        assertEquals("Grilled Chicken", updated.getName());
        assertNutrition(
                updated.getNutritionPer100g(),
                180, 32, 1, 4);

        assertEquals(1, dataAccess.updateCount);
    }

    /**
     * Verifies that editing preserves the existing food ID.
     */
    @Test
    void preservesFoodIdAndRepositorySize() {
        int originalSize = dataAccess.foods.size();

        interactor.execute(new EditFoodInputData(
                CHICKEN_ID, "Updated Chicken",
                170, 30, 0, 4
        ));

        assertTrue(presenter.success);
        assertEquals(
                CHICKEN_ID,
                presenter.outputData.getFoodId());

        assertEquals(
                CHICKEN_ID,
                dataAccess.getFoodById(CHICKEN_ID).getId());

        assertEquals(
                originalSize,
                dataAccess.foods.size());
    }

    /**
     * Verifies that editing one food leaves others unchanged.
     */
    @Test
    void doesNotChangeOtherFoods() {
        FoodItem originalRice =
                dataAccess.getFoodById(RICE_ID);

        interactor.execute(new EditFoodInputData(
                CHICKEN_ID, "Chicken",
                200, 35, 0, 5
        ));

        assertTrue(presenter.success);

        assertSame(
                originalRice,
                dataAccess.getFoodById(RICE_ID));

        assertEquals(
                "Brown Rice",
                dataAccess.getFoodById(RICE_ID).getName());
    }

    /**
     * Verifies that surrounding whitespace is removed.
     */
    @Test
    void trimsUpdatedFoodName() {
        interactor.execute(new EditFoodInputData(
                CHICKEN_ID, "  Grilled Chicken  ",
                180, 32, 0, 4
        ));

        assertTrue(presenter.success);

        assertEquals(
                "Grilled Chicken",
                dataAccess.getFoodById(CHICKEN_ID).getName());
    }

    /**
     * Verifies that capitalization-only changes are allowed.
     */
    @Test
    void allowsCaseOnlyNameChanges() {
        interactor.execute(new EditFoodInputData(
                CHICKEN_ID, "chicken breast",
                165, 31, 0, 3.6
        ));

        assertTrue(presenter.success);

        assertEquals(
                "chicken breast",
                dataAccess.getFoodById(CHICKEN_ID).getName());
    }

    /**
     * Verifies that duplicate names are rejected.
     */
    @Test
    void rejectsDuplicateNamesIgnoringCase() {
        FoodItem original =
                dataAccess.getFoodById(CHICKEN_ID);

        interactor.execute(new EditFoodInputData(
                CHICKEN_ID, "brown rice",
                180, 32, 0, 4
        ));

        assertFalse(presenter.success);
        assertNotNull(presenter.errorMessage);
        assertNull(presenter.outputData);

        assertSame(
                original,
                dataAccess.getFoodById(CHICKEN_ID));

        assertEquals(0, dataAccess.updateCount);
    }

    /**
     * Verifies that null input is rejected.
     */
    @Test
    void rejectsNullInput() {
        interactor.execute(null);

        assertFalse(presenter.success);
        assertNotNull(presenter.errorMessage);
        assertEquals(0, dataAccess.updateCount);
    }

    /**
     * Verifies that missing identifiers and names are rejected.
     */
    @Test
    void rejectsInvalidIdentifiersAndNames() {
        EditFoodInputData[] invalidRequests = {
                new EditFoodInputData(
                        null, "Chicken", 100, 10, 0, 1),
                new EditFoodInputData(
                        " ", "Chicken", 100, 10, 0, 1),
                new EditFoodInputData(
                        CHICKEN_ID, null, 100, 10, 0, 1),
                new EditFoodInputData(
                        CHICKEN_ID, "   ", 100, 10, 0, 1)
        };

        for (EditFoodInputData request : invalidRequests) {
            presenter.reset();
            interactor.execute(request);

            assertFalse(presenter.success);
            assertNotNull(presenter.errorMessage);
            assertEquals(0, dataAccess.updateCount);
        }
    }

    /**
     * Verifies that nonexistent foods cannot be edited.
     */
    @Test
    void rejectsNonexistentFood() {
        interactor.execute(new EditFoodInputData(
                "missing-id", "Unknown Food",
                100, 10, 10, 2
        ));

        assertFalse(presenter.success);
        assertNotNull(presenter.errorMessage);
        assertEquals(2, dataAccess.foods.size());
        assertEquals(0, dataAccess.updateCount);
    }

    /**
     * Verifies that negative nutritional values are rejected.
     */
    @Test
    void rejectsNegativeNutrition() {
        double[][] invalidValues = {
                {-1, 10, 10, 5},
                {100, -1, 10, 5},
                {100, 10, -1, 5},
                {100, 10, 10, -1}
        };

        for (double[] values : invalidValues) {
            presenter.reset();

            interactor.execute(new EditFoodInputData(
                    CHICKEN_ID,
                    "Chicken",
                    values[0],
                    values[1],
                    values[2],
                    values[3]
            ));

            assertFalse(presenter.success);
            assertNotNull(presenter.errorMessage);
        }

        assertEquals(0, dataAccess.updateCount);
    }

    /**
     * Verifies that NaN and infinite values are rejected.
     */
    @Test
    void rejectsNonFiniteNutrition() {
        double[][] invalidValues = {
                {Double.NaN, 10, 10, 5},
                {100, Double.POSITIVE_INFINITY, 10, 5},
                {100, 10, Double.NEGATIVE_INFINITY, 5},
                {100, 10, 10, Double.NaN}
        };

        for (double[] values : invalidValues) {
            presenter.reset();

            interactor.execute(new EditFoodInputData(
                    CHICKEN_ID,
                    "Chicken",
                    values[0],
                    values[1],
                    values[2],
                    values[3]
            ));

            assertFalse(presenter.success);
            assertNotNull(presenter.errorMessage);
        }

        assertEquals(0, dataAccess.updateCount);
    }

    /**
     * Verifies that zero nutritional values are allowed.
     */
    @Test
    void allowsZeroNutrition() {
        interactor.execute(new EditFoodInputData(
                CHICKEN_ID, "Zero Food",
                0, 0, 0, 0
        ));

        assertTrue(presenter.success);

        assertNutrition(
                dataAccess.getFoodById(CHICKEN_ID)
                        .getNutritionPer100g(),
                0, 0, 0, 0);
    }

    /**
     * Verifies that an I/O failure does not modify the
     * original food and is reported through the presenter.
     */
    @Test
    void failedUpdatePreservesOriginalFood() {
        FoodItem original =
                dataAccess.getFoodById(CHICKEN_ID);

        dataAccess.failUpdates = true;

        interactor.execute(new EditFoodInputData(
                CHICKEN_ID, "Updated Chicken",
                200, 40, 0, 5
        ));

        assertFalse(presenter.success);
        assertNotNull(presenter.errorMessage);
        assertNull(presenter.outputData);

        assertEquals(
                "Unable to update the food. "
                        + "Please check your storage and try again.",
                presenter.errorMessage);

        assertSame(
                original,
                dataAccess.getFoodById(CHICKEN_ID));

        assertEquals("Chicken Breast", original.getName());
        assertEquals(0, dataAccess.updateCount);
    }

    /**
     * Verifies that successful output contains updated values.
     */
    @Test
    void successOutputContainsUpdatedValues() {
        interactor.execute(new EditFoodInputData(
                CHICKEN_ID, "Roasted Chicken",
                190, 34, 2, 5
        ));

        EditFoodOutputData output = presenter.outputData;

        assertNotNull(output);
        assertEquals(CHICKEN_ID, output.getFoodId());
        assertEquals("Roasted Chicken", output.getName());
        assertEquals(190, output.getCalories(), DELTA);
        assertEquals(34, output.getProtein(), DELTA);
        assertEquals(2, output.getCarbs(), DELTA);
        assertEquals(5, output.getFat(), DELTA);
    }

    /**
     * Verifies that null dependencies are rejected.
     */
    @Test
    void rejectsNullDependencies() {
        assertThrows(
                NullPointerException.class,
                () -> new EditFoodInteractor(null, presenter));

        assertThrows(
                NullPointerException.class,
                () -> new EditFoodInteractor(dataAccess, null));
    }

    /**
     * Compares nutritional values with a small tolerance.
     *
     * @param totals actual nutrition
     * @param calories expected calories
     * @param protein expected protein
     * @param carbs expected carbohydrates
     * @param fat expected fat
     */
    private static void assertNutrition(
            NutritionTotals totals,
            double calories,
            double protein,
            double carbs,
            double fat) {

        assertEquals(calories, totals.getCalories(), DELTA);
        assertEquals(protein, totals.getProtein(), DELTA);
        assertEquals(carbs, totals.getCarbs(), DELTA);
        assertEquals(fat, totals.getFat(), DELTA);
    }

    /**
     * Fake repository for Edit Food tests.
     */
    private static class FakeFoodDataAccess
            implements EditFoodDataAccessInterface {

        private final Map<String, FoodItem> foods =
                new HashMap<>();

        private boolean failUpdates;
        private int updateCount;

        /**
         * Inserts a food as test setup.
         *
         * @param food initial food
         */
        void addInitialFood(FoodItem food) {
            foods.put(food.getId(), food);
        }

        /**
         * Finds a food by its ID.
         *
         * @param foodId food identifier
         * @return matching food or null
         */
        @Override
        public FoodItem getFoodById(String foodId) {
            return foods.get(foodId);
        }

        /**
         * Checks for a duplicate name, excluding the
         * food currently being edited.
         *
         * @param name proposed food name
         * @param excludedFoodId food ID to exclude
         * @return true when another food has the name
         */
        @Override
        public boolean existsByNameExcludingId(
                String name, String excludedFoodId) {

            String normalizedName =
                    name.trim().toLowerCase(Locale.ROOT);

            return foods.values().stream()
                    .filter(food ->
                            !food.getId().equals(excludedFoodId))
                    .anyMatch(food ->
                            food.getName().trim()
                                    .toLowerCase(Locale.ROOT)
                                    .equals(normalizedName));
        }

        /**
         * Updates an existing food.
         *
         * Simulates the same unchecked I/O failure used
         * by JsonFoodDataAccessObject when saving fails.
         *
         * @param updatedFood replacement food
         */
        @Override
        public void updateFood(FoodItem updatedFood) {
            if (failUpdates) {
                throw new UncheckedIOException(
                        new IOException(
                                "Simulated persistence failure."));
            }

            if (updatedFood == null
                    || !foods.containsKey(updatedFood.getId())) {
                throw new IllegalArgumentException(
                        "Food does not exist.");
            }

            foods.put(updatedFood.getId(), updatedFood);
            updateCount++;
        }
    }

    /**
     * Fake presenter capturing success and failure.
     */
    private static class FakePresenter
            implements EditFoodOutputBoundary {

        private boolean success;
        private EditFoodOutputData outputData;
        private String errorMessage;

        /**
         * Captures successful output.
         *
         * @param outputData updated food information
         */
        @Override
        public void prepareSuccessView(
                EditFoodOutputData outputData) {

            this.success = true;
            this.outputData = outputData;
            this.errorMessage = null;
        }

        /**
         * Captures a failed operation.
         *
         * @param errorMessage failure description
         */
        @Override
        public void prepareFailView(String errorMessage) {

            this.success = false;
            this.outputData = null;
            this.errorMessage = errorMessage;
        }

        /**
         * Resets presenter state between requests.
         */
        void reset() {
            success = false;
            outputData = null;
            errorMessage = null;
        }
    }
}