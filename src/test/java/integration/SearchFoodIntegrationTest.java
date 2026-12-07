package integration;

import data_access.food_bank.InMemoryFoodBankDataAccessObject;

import entity.FoodItem;

import interface_adapter.food_bank.add_food.AddFoodController;
import interface_adapter.food_bank.add_food.AddFoodPresenter;
import interface_adapter.food_bank.add_food.AddFoodViewModel;

import interface_adapter.food_bank.search_food.SearchFoodController;
import interface_adapter.food_bank.search_food.SearchFoodPresenter;
import interface_adapter.food_bank.search_food.SearchFoodViewModel;
import interface_adapter.food_bank.search_food.SearchFoodViewModel.FoodData;

import interface_adapter.food_bank.view_food_bank.ViewFoodBankController;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankPresenter;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankViewModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import use_case.food_bank.add_food.AddFoodInteractor;
import use_case.food_bank.search_food.SearchFoodInteractor;
import use_case.food_bank.view_food_bank.ViewFoodBankInteractor;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Search Food workflow.
 *
 * <p>Tests the interaction between the Add Food,
 * View Food Bank, and Search Food use cases.
 *
 * <p>Uses real controllers, interactors, presenters,
 * view models, and an in-memory food repository.
 *
 * <p>All three use cases share the same repository,
 * ensuring that foods added through Add Food are
 * immediately available for viewing and searching.
 *
 * <p>Tests verify the complete application flow
 * without depending on Swing components.
 */
public class SearchFoodIntegrationTest {

    /** Shared in-memory food repository. */
    private InMemoryFoodBankDataAccessObject foodDataAccess;

    /** Controller for adding foods. */
    private AddFoodController addFoodController;

    /** View model for Add Food results. */
    private AddFoodViewModel addFoodViewModel;

    /** Controller for viewing all foods. */
    private ViewFoodBankController viewFoodBankController;

    /** View model for the complete food bank. */
    private ViewFoodBankViewModel viewFoodBankViewModel;

    /** Controller for searching foods. */
    private SearchFoodController searchFoodController;

    /** View model for search results. */
    private SearchFoodViewModel searchFoodViewModel;

    /**
     * Constructs the real application components
     * before each integration test.
     *
     * <p>Each test receives a fresh repository to
     * prevent data from leaking between tests.
     */
    @BeforeEach
    void setUp() {
        foodDataAccess = new InMemoryFoodBankDataAccessObject();

        // Build Add Food dependencies.
        addFoodViewModel = new AddFoodViewModel();

        addFoodController = new AddFoodController(
                new AddFoodInteractor(
                        foodDataAccess,
                        new AddFoodPresenter(addFoodViewModel)));

        // Build View Food Bank dependencies.
        viewFoodBankViewModel =
                new ViewFoodBankViewModel();

        viewFoodBankController =
                new ViewFoodBankController(
                        new ViewFoodBankInteractor(
                                foodDataAccess,
                                new ViewFoodBankPresenter(
                                        viewFoodBankViewModel)));

        // Build Search Food dependencies.
        searchFoodViewModel = new SearchFoodViewModel();

        searchFoodController = new SearchFoodController(
                new SearchFoodInteractor(
                        foodDataAccess,
                        new SearchFoodPresenter(
                                searchFoodViewModel)));
    }

    /**
     * Verifies the complete Add Food to Search Food workflow.
     *
     * <p>Foods created through the Add Food controller
     * must be retrievable through the Search Food controller.
     */
    @Test
    void testAddedFoodsCanBeSearched() {
        addSampleFoods();

        searchFoodController.execute("chicken");

        assertTrue(searchFoodViewModel.isSuccess());

        List<FoodData> results =
                searchFoodViewModel.getFoods();

        assertEquals(2, results.size());
        assertEquals(
                "Chicken Breast", results.get(0).getName());
        assertEquals(
                "Chicken Thigh", results.get(1).getName());

        assertEquals(
                "2 matching foods found.",
                searchFoodViewModel.getMessage());
    }

    /**
     * Verifies that search is case-insensitive
     * and ignores surrounding query whitespace.
     */
    @Test
    void testCaseInsensitiveSearchWithWhitespace() {
        addSampleFoods();

        searchFoodController.execute("  CHICK  ");

        assertTrue(searchFoodViewModel.isSuccess());
        assertEquals(
                2, searchFoodViewModel.getFoods().size());
    }

    /**
     * Verifies that empty and whitespace-only queries
     * return every food in the shared repository.
     */
    @Test
    void testEmptyQueryReturnsAllFoods() {
        addSampleFoods();

        searchFoodController.execute("");

        assertTrue(searchFoodViewModel.isSuccess());
        assertEquals(
                4, searchFoodViewModel.getFoods().size());

        searchFoodController.execute("   ");

        assertTrue(searchFoodViewModel.isSuccess());
        assertEquals(
                4, searchFoodViewModel.getFoods().size());
    }

    /**
     * Verifies that a search with no matching foods
     * succeeds and produces an empty result.
     */
    @Test
    void testNoMatchingFoods() {
        addSampleFoods();

        searchFoodController.execute("xyz123");

        assertTrue(searchFoodViewModel.isSuccess());
        assertTrue(searchFoodViewModel.getFoods().isEmpty());

        assertEquals(
                "No matching foods found.",
                searchFoodViewModel.getMessage());
    }

    /**
     * Verifies that successive searches replace
     * previously displayed results.
     *
     * <p>Simulates a user typing different queries
     * into the Food Bank search field.
     */
    @Test
    void testSuccessiveSearchesUpdateResults() {
        addSampleFoods();

        searchFoodController.execute("chick");
        assertEquals(
                2, searchFoodViewModel.getFoods().size());

        searchFoodController.execute("rice");
        assertEquals(
                1, searchFoodViewModel.getFoods().size());

        assertEquals(
                "Brown Rice",
                searchFoodViewModel.getFoods().get(0).getName());

        searchFoodController.execute("xyz");
        assertTrue(searchFoodViewModel.getFoods().isEmpty());

        // Clearing the search restores all foods.
        searchFoodController.execute("");
        assertEquals(
                4, searchFoodViewModel.getFoods().size());
    }

    /**
     * Verifies that search results are alphabetically
     * sorted independently of repository iteration order.
     */
    @Test
    void testAlphabeticalOrdering() {
        addSampleFoods();

        searchFoodController.execute("");

        List<FoodData> results =
                searchFoodViewModel.getFoods();

        assertEquals("Apple", results.get(0).getName());
        assertEquals("Brown Rice", results.get(1).getName());
        assertEquals(
                "Chicken Breast", results.get(2).getName());
        assertEquals(
                "Chicken Thigh", results.get(3).getName());
    }

    /**
     * Verifies that the search result retains the same
     * unique food identifier and nutritional values
     * that were created through Add Food.
     */
    @Test
    void testFoodIdentityAndNutritionPreserved() {
        addFoodController.execute(
                "Chicken Breast", 165, 31, 0, 3.6);

        assertTrue(addFoodViewModel.isSuccess());

        String originalId = addFoodViewModel.getFoodId();

        searchFoodController.execute("chicken");

        assertTrue(searchFoodViewModel.isSuccess());

        FoodData result =
                searchFoodViewModel.getFoods().get(0);

        assertEquals(originalId, result.getId());
        assertEquals(
                "Chicken Breast", result.getName());

        assertEquals(
                165, result.getCalories(), 0.0001);
        assertEquals(
                31, result.getProtein(), 0.0001);
        assertEquals(
                0, result.getCarbs(), 0.0001);
        assertEquals(
                3.6, result.getFat(), 0.0001);

        FoodItem storedFood =
                foodDataAccess.getFoodById(originalId);

        assertNotNull(storedFood);
        assertEquals(
                storedFood.getName(), result.getName());
    }

    /**
     * Verifies that searching does not modify
     * the shared food repository.
     */
    @Test
    void testSearchDoesNotModifyRepository() {
        addSampleFoods();

        int originalCount =
                foodDataAccess.getAllFoods().size();

        searchFoodController.execute("chicken");
        searchFoodController.execute("apple");
        searchFoodController.execute("xyz");
        searchFoodController.execute("");

        assertEquals(
                originalCount,
                foodDataAccess.getAllFoods().size());

        viewFoodBankController.execute();

        assertTrue(viewFoodBankViewModel.isSuccess());
        assertEquals(
                originalCount,
                viewFoodBankViewModel.getFoods().size());
    }

    /**
     * Verifies that foods added after an earlier search
     * become available in subsequent search results.
     */
    @Test
    void testSearchReflectsNewlyAddedFoods() {
        addFoodController.execute(
                "Chicken Breast", 165, 31, 0, 3.6);

        searchFoodController.execute("chicken");

        assertEquals(
                1, searchFoodViewModel.getFoods().size());

        addFoodController.execute(
                "Chicken Thigh", 209, 26, 0, 10.9);

        assertTrue(addFoodViewModel.isSuccess());

        searchFoodController.execute("chicken");

        assertEquals(
                2, searchFoodViewModel.getFoods().size());
    }

    /**
     * Verifies that View Food Bank and Search Food
     * operate on the same repository.
     *
     * <p>The complete food bank should contain all foods,
     * while Search Food returns the matching subset.
     */
    @Test
    void testViewAndSearchShareRepository() {
        addSampleFoods();

        viewFoodBankController.execute();

        assertTrue(viewFoodBankViewModel.isSuccess());
        assertEquals(
                4, viewFoodBankViewModel.getFoods().size());

        searchFoodController.execute("chicken");

        assertTrue(searchFoodViewModel.isSuccess());
        assertEquals(
                2, searchFoodViewModel.getFoods().size());

        assertEquals(
                4, viewFoodBankViewModel.getFoods().size());
    }

    /**
     * Verifies that every search request triggers
     * a view-model property-change notification.
     */
    @Test
    void testSearchNotifiesViewModelListeners() {
        addSampleFoods();

        AtomicInteger notificationCount =
                new AtomicInteger();

        searchFoodViewModel.addPropertyChangeListener(
                event -> {
                    if (SearchFoodViewModel.SEARCH_RESULT_PROPERTY
                            .equals(event.getPropertyName())) {

                        notificationCount.incrementAndGet();
                    }
                });

        searchFoodController.execute("chicken");
        searchFoodController.execute("rice");
        searchFoodController.execute("");

        assertEquals(3, notificationCount.get());
    }

    /**
     * Verifies that an empty food bank can be searched
     * without errors.
     */
    @Test
    void testSearchEmptyFoodBank() {
        searchFoodController.execute("apple");

        assertTrue(searchFoodViewModel.isSuccess());
        assertTrue(searchFoodViewModel.getFoods().isEmpty());

        searchFoodController.execute("");

        assertTrue(searchFoodViewModel.isSuccess());
        assertTrue(searchFoodViewModel.getFoods().isEmpty());
    }

    /**
     * Adds four sample foods through the real
     * Add Food controller.
     *
     * <p>Using the application controller ensures
     * the test exercises normal food creation rather
     * than inserting entities directly into the DAO.
     */
    private void addSampleFoods() {
        addFoodController.execute(
                "Chicken Thigh", 209, 26, 0, 10.9);
        assertTrue(addFoodViewModel.isSuccess());

        addFoodController.execute(
                "Apple", 52, 0.3, 14, 0.2);
        assertTrue(addFoodViewModel.isSuccess());

        addFoodController.execute(
                "Chicken Breast", 165, 31, 0, 3.6);
        assertTrue(addFoodViewModel.isSuccess());

        addFoodController.execute(
                "Brown Rice", 111, 2.6, 23, 0.9);
        assertTrue(addFoodViewModel.isSuccess());
    }
}
