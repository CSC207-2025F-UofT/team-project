package use_case.food_bank.delete_food;

import entity.FoodItem;
import entity.NutritionTotals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Delete Food interactor.
 *
 * <p>Uses a fake data access implementation and presenter
 * to verify business rules independently of Swing and
 * persistent storage.</p>
 *
 * <p>Tests successful deletion, input validation,
 * nonexistent foods, persistence failures, and preservation
 * of unrelated food entries.</p>
 */
class DeleteFoodInteractorTest {

    private static final String CHICKEN_ID = "food-1";
    private static final String RICE_ID = "food-2";

    private static final String STORAGE_ERROR =
            "Unable to delete the food. "
                    + "Please check your storage and try again.";

    private FakeFoodDataAccess dataAccess;
    private FakePresenter presenter;
    private DeleteFoodInteractor interactor;

    /**
     * Creates fresh dependencies before each test.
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

        interactor = new DeleteFoodInteractor(
                dataAccess, presenter);
    }

    /**
     * Verifies that an existing food can be deleted.
     */
    @Test
    void deletesExistingFoodSuccessfully() {
        interactor.execute(
                new DeleteFoodInputData(CHICKEN_ID));

        assertTrue(presenter.success);
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);

        assertNull(dataAccess.getFoodById(CHICKEN_ID));
        assertEquals(1, dataAccess.deleteCount);
        assertEquals(1, dataAccess.foods.size());
    }

    /**
     * Verifies that the success output contains
     * the deleted food's ID and name.
     */
    @Test
    void successOutputContainsDeletedFoodInformation() {
        interactor.execute(
                new DeleteFoodInputData(CHICKEN_ID));

        DeleteFoodOutputData output = presenter.outputData;

        assertNotNull(output);
        assertEquals(CHICKEN_ID, output.getFoodId());
        assertEquals("Chicken Breast", output.getName());
    }

    /**
     * Verifies that deleting one food does not
     * modify unrelated foods.
     */
    @Test
    void doesNotChangeOtherFoods() {
        FoodItem originalRice =
                dataAccess.getFoodById(RICE_ID);

        interactor.execute(
                new DeleteFoodInputData(CHICKEN_ID));

        assertTrue(presenter.success);

        assertSame(
                originalRice,
                dataAccess.getFoodById(RICE_ID));

        assertEquals(
                "Brown Rice",
                dataAccess.getFoodById(RICE_ID).getName());

        assertEquals(1, dataAccess.foods.size());
    }

    /**
     * Verifies that null input is rejected.
     */
    @Test
    void rejectsNullInput() {
        interactor.execute(null);

        assertFalse(presenter.success);
        assertNotNull(presenter.errorMessage);
        assertNull(presenter.outputData);

        assertEquals(0, dataAccess.deleteCount);
        assertEquals(2, dataAccess.foods.size());
    }

    /**
     * Verifies that invalid food IDs are rejected.
     */
    @Test
    void rejectsInvalidFoodIds() {
        String[] invalidIds = {
                null,
                "",
                "   "
        };

        for (String foodId : invalidIds) {
            presenter.reset();

            interactor.execute(
                    new DeleteFoodInputData(foodId));

            assertFalse(presenter.success);
            assertNotNull(presenter.errorMessage);
            assertNull(presenter.outputData);
        }

        assertEquals(0, dataAccess.deleteCount);
        assertEquals(2, dataAccess.foods.size());
    }

    /**
     * Verifies that nonexistent foods cannot be deleted.
     */
    @Test
    void rejectsNonexistentFood() {
        interactor.execute(
                new DeleteFoodInputData("missing-id"));

        assertFalse(presenter.success);
        assertNotNull(presenter.errorMessage);
        assertNull(presenter.outputData);

        assertEquals(0, dataAccess.deleteCount);
        assertEquals(2, dataAccess.foods.size());
    }

    /**
     * Verifies that failed persistence preserves the
     * original food and reports a user-friendly error.
     */
    @Test
    void failedDeletionPreservesOriginalFood() {
        FoodItem original =
                dataAccess.getFoodById(CHICKEN_ID);

        dataAccess.failDeletes = true;

        interactor.execute(
                new DeleteFoodInputData(CHICKEN_ID));

        assertFalse(presenter.success);
        assertEquals(STORAGE_ERROR, presenter.errorMessage);
        assertNull(presenter.outputData);

        assertSame(
                original,
                dataAccess.getFoodById(CHICKEN_ID));

        assertEquals(0, dataAccess.deleteCount);
        assertEquals(2, dataAccess.foods.size());
    }

    /**
     * Verifies that a storage failure during retrieval
     * is reported through the presenter.
     */
    @Test
    void failedRetrievalReportsFailure() {
        dataAccess.failRetrievals = true;

        interactor.execute(
                new DeleteFoodInputData(CHICKEN_ID));

        assertFalse(presenter.success);
        assertEquals(STORAGE_ERROR, presenter.errorMessage);
        assertNull(presenter.outputData);

        assertEquals(0, dataAccess.deleteCount);
        assertEquals(2, dataAccess.foods.size());
    }

    /**
     * Verifies that null constructor dependencies
     * are rejected.
     */
    @Test
    void rejectsNullDependencies() {
        assertThrows(
                NullPointerException.class,
                () -> new DeleteFoodInteractor(
                        null, presenter));

        assertThrows(
                NullPointerException.class,
                () -> new DeleteFoodInteractor(
                        dataAccess, null));
    }

    /**
     * Fake repository implementing the Delete Food
     * data access interface.
     */
    private static class FakeFoodDataAccess
            implements DeleteFoodDataAccessInterface {

        private final Map<String, FoodItem> foods =
                new HashMap<>();

        private boolean failDeletes;
        private boolean failRetrievals;
        private int deleteCount;

        /**
         * Inserts a food for test setup.
         *
         * @param food food item to insert
         */
        void addInitialFood(FoodItem food) {
            foods.put(food.getId(), food);
        }

        /**
         * Retrieves a food by ID.
         *
         * @param foodId identifier to look up
         * @return matching food or null
         */
        @Override
        public FoodItem getFoodById(String foodId) {
            if (failRetrievals) {
                throw new UncheckedIOException(
                        new IOException(
                                "Simulated retrieval failure."));
            }

            return foods.get(foodId);
        }

        /**
         * Deletes a food from the fake repository.
         *
         * @param foodId identifier of food to delete
         */
        @Override
        public void deleteFood(String foodId) {
            if (failDeletes) {
                throw new UncheckedIOException(
                        new IOException(
                                "Simulated deletion failure."));
            }

            if (foodId == null
                    || !foods.containsKey(foodId)) {
                throw new IllegalArgumentException(
                        "Food does not exist.");
            }

            foods.remove(foodId);
            deleteCount++;
        }
    }

    /**
     * Fake presenter recording success and failure results.
     */
    private static class FakePresenter
            implements DeleteFoodOutputBoundary {

        private boolean success;
        private DeleteFoodOutputData outputData;
        private String errorMessage;

        /**
         * Records successful deletion.
         *
         * @param outputData deleted food information
         */
        @Override
        public void prepareSuccessView(
                DeleteFoodOutputData outputData) {

            success = true;
            this.outputData = outputData;
            errorMessage = null;
        }

        /**
         * Records a failed deletion.
         *
         * @param errorMessage failure description
         */
        @Override
        public void prepareFailView(String errorMessage) {

            success = false;
            outputData = null;
            this.errorMessage = errorMessage;
        }

        /**
         * Resets the captured result.
         */
        void reset() {
            success = false;
            outputData = null;
            errorMessage = null;
        }
    }
}