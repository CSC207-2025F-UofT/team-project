package use_case.food_bank.search_food;

import entity.FoodItem;
import entity.NutritionTotals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Search Food interactor.
 *
 * <p>Uses fake data access and output boundary implementations
 * to test the Search Food use case independently of concrete
 * storage, presenters, controllers, and Swing components.
 *
 * <p>Tests cover partial-name matching, case-insensitive
 * searching, whitespace handling, alphabetical ordering,
 * empty queries, unsuccessful matches, data integrity,
 * and repository failures.
 */
public class SearchFoodInteractorTest {

    /** Fake repository providing controllable food data. */
    private FakeFoodDataAccess foodDataAccess;

    /** Fake output boundary recording search results. */
    private FakeOutputBoundary outputBoundary;

    /** Interactor being tested. */
    private SearchFoodInteractor interactor;

    /**
     * Creates fresh dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        foodDataAccess = new FakeFoodDataAccess();
        outputBoundary = new FakeOutputBoundary();

        interactor = new SearchFoodInteractor(
                foodDataAccess,
                outputBoundary);
    }

    /**
     * Verifies that searching by part of a food name
     * returns every matching food.
     */
    @Test
    void testPartialNameMatching() {
        foodDataAccess.foods.add(
                createFood("1", "Chicken Breast"));
        foodDataAccess.foods.add(
                createFood("2", "Chicken Thigh"));
        foodDataAccess.foods.add(
                createFood("3", "Rice"));

        interactor.execute(new SearchFoodInputData("chick"));

        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);

        List<SearchFoodOutputData.FoodData> results =
                outputBoundary.outputData.getFoods();

        assertEquals(2, results.size());
        assertEquals("Chicken Breast", results.get(0).getName());
        assertEquals("Chicken Thigh", results.get(1).getName());
    }

    /**
     * Verifies that search matching ignores capitalization.
     */
    @Test
    void testCaseInsensitiveMatching() {
        foodDataAccess.foods.add(
                createFood("1", "Chicken Breast"));

        interactor.execute(new SearchFoodInputData("CHICKEN"));

        assertTrue(outputBoundary.successCalled);
        assertEquals(1, outputBoundary.outputData.getFoods().size());

        assertEquals(
                "Chicken Breast",
                outputBoundary.outputData.getFoods()
                        .get(0).getName());
    }

    /**
     * Verifies that leading and trailing query whitespace
     * does not affect search results.
     */
    @Test
    void testQueryWhitespaceIgnored() {
        foodDataAccess.foods.add(
                createFood("1", "White Rice"));
        foodDataAccess.foods.add(
                createFood("2", "Brown Rice"));

        interactor.execute(
                new SearchFoodInputData("  RICE  "));

        assertTrue(outputBoundary.successCalled);
        assertEquals(2, outputBoundary.outputData.getFoods().size());
    }

    /**
     * Verifies that an empty query returns all stored foods.
     */
    @Test
    void testEmptyQueryReturnsAllFoods() {
        foodDataAccess.foods.add(
                createFood("1", "Apple"));
        foodDataAccess.foods.add(
                createFood("2", "Banana"));
        foodDataAccess.foods.add(
                createFood("3", "Carrot"));

        interactor.execute(new SearchFoodInputData(""));

        assertTrue(outputBoundary.successCalled);
        assertEquals(3, outputBoundary.outputData.getFoods().size());

        assertEquals(
                "3 foods in the food bank.",
                outputBoundary.outputData.getMessage());
    }

    /**
     * Verifies that whitespace-only queries return all foods.
     */
    @Test
    void testWhitespaceOnlyQueryReturnsAllFoods() {
        foodDataAccess.foods.add(
                createFood("1", "Apple"));
        foodDataAccess.foods.add(
                createFood("2", "Banana"));

        interactor.execute(
                new SearchFoodInputData("   "));

        assertTrue(outputBoundary.successCalled);
        assertEquals(2, outputBoundary.outputData.getFoods().size());
    }

    /**
     * Verifies that null queries are treated as empty queries
     * by SearchFoodInputData.
     */
    @Test
    void testNullQueryReturnsAllFoods() {
        foodDataAccess.foods.add(
                createFood("1", "Apple"));

        interactor.execute(
                new SearchFoodInputData(null));

        assertTrue(outputBoundary.successCalled);
        assertEquals(1, outputBoundary.outputData.getFoods().size());
    }

    /**
     * Verifies that no matching foods is a successful result,
     * not a use-case failure.
     */
    @Test
    void testNoMatchingFoods() {
        foodDataAccess.foods.add(
                createFood("1", "Apple"));
        foodDataAccess.foods.add(
                createFood("2", "Banana"));

        interactor.execute(
                new SearchFoodInputData("xyz123"));

        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);

        assertTrue(
                outputBoundary.outputData.getFoods().isEmpty());

        assertEquals(
                "No matching foods found.",
                outputBoundary.outputData.getMessage());
    }

    /**
     * Verifies that searching an empty repository
     * succeeds with an empty result.
     */
    @Test
    void testEmptyRepository() {
        interactor.execute(new SearchFoodInputData("apple"));

        assertTrue(outputBoundary.successCalled);
        assertFalse(outputBoundary.failureCalled);
        assertTrue(
                outputBoundary.outputData.getFoods().isEmpty());
    }

    /**
     * Verifies that search results are sorted alphabetically
     * rather than using repository iteration order.
     */
    @Test
    void testResultsSortedAlphabetically() {
        foodDataAccess.foods.add(
                createFood("1", "Carrot"));
        foodDataAccess.foods.add(
                createFood("2", "Apple"));
        foodDataAccess.foods.add(
                createFood("3", "Banana"));

        interactor.execute(new SearchFoodInputData(""));

        List<SearchFoodOutputData.FoodData> results =
                outputBoundary.outputData.getFoods();

        assertEquals("Apple", results.get(0).getName());
        assertEquals("Banana", results.get(1).getName());
        assertEquals("Carrot", results.get(2).getName());
    }

    /**
     * Verifies that alphabetical ordering ignores capitalization.
     */
    @Test
    void testSortingIsCaseInsensitive() {
        foodDataAccess.foods.add(
                createFood("1", "banana"));
        foodDataAccess.foods.add(
                createFood("2", "Apple"));
        foodDataAccess.foods.add(
                createFood("3", "carrot"));

        interactor.execute(new SearchFoodInputData(""));

        List<SearchFoodOutputData.FoodData> results =
                outputBoundary.outputData.getFoods();

        assertEquals("Apple", results.get(0).getName());
        assertEquals("banana", results.get(1).getName());
        assertEquals("carrot", results.get(2).getName());
    }

    /**
     * Verifies that searching does not change the original
     * repository order.
     */
    @Test
    void testRepositoryOrderUnchanged() {
        foodDataAccess.foods.add(
                createFood("1", "Carrot"));
        foodDataAccess.foods.add(
                createFood("2", "Apple"));
        foodDataAccess.foods.add(
                createFood("3", "Banana"));

        interactor.execute(new SearchFoodInputData(""));

        assertEquals(
                "Carrot", foodDataAccess.foods.get(0).getName());
        assertEquals(
                "Apple", foodDataAccess.foods.get(1).getName());
        assertEquals(
                "Banana", foodDataAccess.foods.get(2).getName());
    }

    /**
     * Verifies that the interactor can search an
     * unmodifiable repository list.
     */
    @Test
    void testUnmodifiableRepositoryList() {
        foodDataAccess.foods.add(
                createFood("1", "Banana"));
        foodDataAccess.foods.add(
                createFood("2", "Apple"));

        foodDataAccess.returnUnmodifiableList = true;

        assertDoesNotThrow(() ->
                interactor.execute(new SearchFoodInputData("")));

        assertTrue(outputBoundary.successCalled);
        assertEquals(2, outputBoundary.outputData.getFoods().size());
    }

    /**
     * Verifies that the search result preserves the food's
     * identifier and per-100g nutritional information.
     */
    @Test
    void testSearchResultPreservesFoodData() {
        FoodItem food = new FoodItem(
                "food-123",
                "Chicken Breast",
                new NutritionTotals(165, 31, 0, 3.6));

        foodDataAccess.foods.add(food);

        interactor.execute(
                new SearchFoodInputData("chicken"));

        SearchFoodOutputData.FoodData result =
                outputBoundary.outputData.getFoods().get(0);

        assertEquals("food-123", result.getId());
        assertEquals("Chicken Breast", result.getName());
        assertEquals(165, result.getCalories(), 0.0001);
        assertEquals(31, result.getProtein(), 0.0001);
        assertEquals(0, result.getCarbs(), 0.0001);
        assertEquals(3.6, result.getFat(), 0.0001);
    }

    /**
     * Verifies that the output list is unmodifiable
     * and does not change when the repository is updated.
     */
    @Test
    void testOutputDataIsImmutable() {
        foodDataAccess.foods.add(
                createFood("1", "Apple"));

        interactor.execute(new SearchFoodInputData(""));

        List<SearchFoodOutputData.FoodData> results =
                outputBoundary.outputData.getFoods();

        foodDataAccess.foods.add(
                createFood("2", "Banana"));

        assertEquals(1, results.size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> results.clear());
    }

    /**
     * Verifies that repository exceptions are reported
     * through the failure output boundary.
     */
    @Test
    void testRepositoryFailure() {
        foodDataAccess.throwException = true;

        interactor.execute(
                new SearchFoodInputData("apple"));

        assertFalse(outputBoundary.successCalled);
        assertTrue(outputBoundary.failureCalled);

        assertEquals(
                "Unable to search the food bank.",
                outputBoundary.errorMessage);
    }

    /**
     * Verifies that a null repository result
     * is treated as a retrieval failure.
     */
    @Test
    void testNullRepositoryResult() {
        foodDataAccess.returnNull = true;

        interactor.execute(
                new SearchFoodInputData("apple"));

        assertFalse(outputBoundary.successCalled);
        assertTrue(outputBoundary.failureCalled);

        assertEquals(
                "Unable to search the food bank.",
                outputBoundary.errorMessage);
    }

    /**
     * Verifies that missing constructor dependencies
     * are rejected.
     */
    @Test
    void testNullDependenciesRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SearchFoodInteractor(
                        null, outputBoundary));

        assertThrows(
                IllegalArgumentException.class,
                () -> new SearchFoodInteractor(
                        foodDataAccess, null));
    }

    /**
     * Verifies that null input data is rejected.
     */
    @Test
    void testNullInputDataRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> interactor.execute(null));
    }

    /**
     * Verifies that a successful search calls
     * the output boundary exactly once.
     */
    @Test
    void testPresenterCalledExactlyOnce() {
        foodDataAccess.foods.add(
                createFood("1", "Apple"));

        interactor.execute(
                new SearchFoodInputData("apple"));

        assertEquals(1, outputBoundary.successCount);
        assertEquals(0, outputBoundary.failureCount);
    }

    /**
     * Verifies that a failed search calls
     * the failure boundary exactly once.
     */
    @Test
    void testFailurePresenterCalledExactlyOnce() {
        foodDataAccess.throwException = true;

        interactor.execute(
                new SearchFoodInputData("apple"));

        assertEquals(0, outputBoundary.successCount);
        assertEquals(1, outputBoundary.failureCount);
    }

    /**
     * Creates a valid food item for testing.
     *
     * @param id unique food identifier
     * @param name food name
     * @return food item with sample nutritional information
     */
    private FoodItem createFood(String id, String name) {
        return new FoodItem(
                id,
                name,
                new NutritionTotals(100, 5, 15, 2));
    }

    /**
     * Fake food repository for Search Food unit tests.
     *
     * <p>Provides configurable retrieval behavior and
     * allows repository failures to be simulated.
     */
    private static class FakeFoodDataAccess
            implements SearchFoodDataAccessInterface {

        /** Foods returned by the fake repository. */
        private final List<FoodItem> foods = new ArrayList<>();

        /** Whether retrieval should throw an exception. */
        private boolean throwException;

        /** Whether retrieval should return null. */
        private boolean returnNull;

        /** Whether the returned list should be unmodifiable. */
        private boolean returnUnmodifiableList;

        /**
         * Retrieves foods or simulates a configured failure.
         *
         * @return stored foods, an unmodifiable list, or null
         */
        @Override
        public List<FoodItem> getAllFoods() {
            if (throwException) {
                throw new IllegalStateException(
                        "Simulated repository failure.");
            }

            if (returnNull) {
                return null;
            }

            if (returnUnmodifiableList) {
                return Collections.unmodifiableList(foods);
            }

            return foods;
        }
    }

    /**
     * Fake Search Food presenter for unit tests.
     *
     * <p>Records success and failure calls so tests can
     * verify the interactor's output without creating
     * concrete presentation components.
     */
    private static class FakeOutputBoundary
            implements SearchFoodOutputBoundary {

        /** Whether a success result was presented. */
        private boolean successCalled;

        /** Whether a failure result was presented. */
        private boolean failureCalled;

        /** Number of successful presentation calls. */
        private int successCount;

        /** Number of failure presentation calls. */
        private int failureCount;

        /** Most recent successful output data. */
        private SearchFoodOutputData outputData;

        /** Most recent failure message. */
        private String errorMessage;

        /**
         * Records a successful search result.
         *
         * @param outputData search output to record
         */
        @Override
        public void prepareSuccessView(
                SearchFoodOutputData outputData) {

            successCalled = true;
            successCount++;
            this.outputData = outputData;
        }

        /**
         * Records a search failure.
         *
         * @param errorMessage failure message to record
         */
        @Override
        public void prepareFailView(String errorMessage) {
            failureCalled = true;
            failureCount++;
            this.errorMessage = errorMessage;
        }
    }
}