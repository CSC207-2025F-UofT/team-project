package integration;

import data_access.food_bank.InMemoryFoodBankDataAccessObject;

import entity.FoodItem;
import entity.NutritionTotals;

import interface_adapter.food_bank.delete_food.DeleteFoodController;
import interface_adapter.food_bank.delete_food.DeleteFoodPresenter;
import interface_adapter.food_bank.delete_food.DeleteFoodViewModel;

import interface_adapter.food_bank.search_food.SearchFoodController;
import interface_adapter.food_bank.search_food.SearchFoodPresenter;
import interface_adapter.food_bank.search_food.SearchFoodViewModel;
import interface_adapter.food_bank.search_food.SearchFoodViewModel.FoodData;

import interface_adapter.food_bank.view_food_bank.ViewFoodBankController;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankPresenter;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankViewModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import use_case.food_bank.delete_food.DeleteFoodInteractor;
import use_case.food_bank.search_food.SearchFoodInteractor;
import use_case.food_bank.view_food_bank.ViewFoodBankInteractor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Delete Food use case.
 *
 * <p>Verifies the complete Delete Food flow using the
 * actual in-memory food repository, controller,
 * interactor, presenter, and view model.</p>
 *
 * <p>Also verifies that View Food Bank and Search Food
 * retrieve updated information through the shared
 * data access object after a food has been deleted.</p>
 *
 * <p>These tests do not instantiate Swing components.
 * The Delete Food confirmation dialog and table refresh
 * behavior will be tested manually.</p>
 */
class DeleteFoodIntegrationTest {

    private static final String CHICKEN_ID = "food-1";
    private static final String RICE_ID = "food-2";

    private InMemoryFoodBankDataAccessObject foodDataAccess;

    private DeleteFoodController deleteController;
    private DeleteFoodViewModel deleteViewModel;

    private ViewFoodBankController viewController;
    private ViewFoodBankViewModel viewViewModel;

    private SearchFoodController searchController;
    private SearchFoodViewModel searchViewModel;

    /**
     * Constructs all use-case dependencies using a shared
     * in-memory repository before each test.
     */
    @BeforeEach
    void setUp() {
        foodDataAccess =
                new InMemoryFoodBankDataAccessObject();

        foodDataAccess.addFood(new FoodItem(
                CHICKEN_ID,
                "Chicken Breast",
                new NutritionTotals(165, 31, 0, 3.6)));

        foodDataAccess.addFood(new FoodItem(
                RICE_ID,
                "Brown Rice",
                new NutritionTotals(111, 2.6, 23, 0.9)));

        // Delete Food dependencies.
        deleteViewModel = new DeleteFoodViewModel();

        DeleteFoodPresenter deletePresenter =
                new DeleteFoodPresenter(deleteViewModel);

        DeleteFoodInteractor deleteInteractor =
                new DeleteFoodInteractor(
                        foodDataAccess, deletePresenter);

        deleteController =
                new DeleteFoodController(deleteInteractor);

        // View Food Bank dependencies.
        viewViewModel =
                new ViewFoodBankViewModel();

        ViewFoodBankPresenter viewPresenter =
                new ViewFoodBankPresenter(viewViewModel);

        ViewFoodBankInteractor viewInteractor =
                new ViewFoodBankInteractor(
                        foodDataAccess, viewPresenter);

        viewController =
                new ViewFoodBankController(viewInteractor);

        // Search Food dependencies.
        searchViewModel =
                new SearchFoodViewModel();

        SearchFoodPresenter searchPresenter =
                new SearchFoodPresenter(searchViewModel);

        SearchFoodInteractor searchInteractor =
                new SearchFoodInteractor(
                        foodDataAccess, searchPresenter);

        searchController =
                new SearchFoodController(searchInteractor);
    }

    /**
     * Verifies successful deletion through the complete
     * controller-to-repository-to-presenter flow.
     */
    @Test
    void successfulDeleteUpdatesRepositoryAndViewModel() {
        deleteController.execute(CHICKEN_ID);

        assertTrue(deleteViewModel.isSuccess());
        assertEquals(
                CHICKEN_ID,
                deleteViewModel.getDeletedFoodId());

        assertTrue(
                deleteViewModel.getMessage()
                        .contains("Chicken Breast"));

        assertNull(foodDataAccess.getFoodById(CHICKEN_ID));
        assertFalse(foodDataAccess.existsById(CHICKEN_ID));

        assertEquals(
                1,
                foodDataAccess.getAllFoods().size());
    }

    /**
     * Verifies that deleting one food does not change
     * another food or its nutritional information.
     */
    @Test
    void deletePreservesOtherFoods() {
        FoodItem originalRice =
                foodDataAccess.getFoodById(RICE_ID);

        deleteController.execute(CHICKEN_ID);

        assertTrue(deleteViewModel.isSuccess());

        assertSame(
                originalRice,
                foodDataAccess.getFoodById(RICE_ID));

        assertEquals(
                "Brown Rice",
                foodDataAccess.getFoodById(RICE_ID)
                        .getName());

        assertEquals(
                111,
                foodDataAccess.getFoodById(RICE_ID)
                        .getNutritionPer100g()
                        .getCalories(),
                0.0001);

        assertEquals(
                1,
                foodDataAccess.getAllFoods().size());
    }

    /**
     * Verifies that View Food Bank retrieves the
     * updated repository after deletion.
     */
    @Test
    void viewFoodBankReflectsDeletedFood() {
        deleteController.execute(CHICKEN_ID);

        assertTrue(deleteViewModel.isSuccess());

        viewController.execute();

        assertTrue(viewViewModel.isSuccess());
        assertEquals(1, viewViewModel.getFoods().size());

        assertTrue(viewViewModel.getFoods()
                .stream()
                .noneMatch(food ->
                        CHICKEN_ID.equals(food.getId())));

        assertEquals(
                RICE_ID,
                viewViewModel.getFoods().get(0).getId());
    }

    /**
     * Verifies that Search Food no longer returns
     * a deleted food while other foods remain searchable.
     */
    @Test
    void searchFoodReflectsDeletedFood() {
        deleteController.execute(CHICKEN_ID);

        assertTrue(deleteViewModel.isSuccess());

        // The deleted food must no longer be searchable.
        searchController.execute("chicken");

        assertTrue(searchViewModel.isSuccess());
        assertTrue(searchViewModel.getFoods().isEmpty());

        // Other foods must remain searchable.
        searchController.execute("rice");

        assertTrue(searchViewModel.isSuccess());
        assertEquals(1, searchViewModel.getFoods().size());

        FoodData result =
                searchViewModel.getFoods().get(0);

        assertEquals(RICE_ID, result.getId());
        assertEquals("Brown Rice", result.getName());

        // An empty search returns all remaining foods.
        searchController.execute("");

        assertTrue(searchViewModel.isSuccess());
        assertEquals(1, searchViewModel.getFoods().size());

        assertEquals(
                RICE_ID,
                searchViewModel.getFoods().get(0).getId());
    }

    /**
     * Verifies that a nonexistent food cannot be deleted
     * and that existing repository entries remain unchanged.
     */
    @Test
    void nonexistentFoodDoesNotModifyRepository() {
        FoodItem originalChicken =
                foodDataAccess.getFoodById(CHICKEN_ID);

        FoodItem originalRice =
                foodDataAccess.getFoodById(RICE_ID);

        deleteController.execute("missing-food");

        assertFalse(deleteViewModel.isSuccess());
        assertNull(deleteViewModel.getDeletedFoodId());
        assertNotNull(deleteViewModel.getMessage());

        assertSame(
                originalChicken,
                foodDataAccess.getFoodById(CHICKEN_ID));

        assertSame(
                originalRice,
                foodDataAccess.getFoodById(RICE_ID));

        assertEquals(
                2,
                foodDataAccess.getAllFoods().size());
    }

    /**
     * Verifies that attempting to delete the same
     * food twice reports failure on the second attempt.
     */
    @Test
    void repeatedDeletionReportsFailure() {
        deleteController.execute(CHICKEN_ID);

        assertTrue(deleteViewModel.isSuccess());

        deleteController.execute(CHICKEN_ID);

        assertFalse(deleteViewModel.isSuccess());
        assertNull(deleteViewModel.getDeletedFoodId());
        assertNotNull(deleteViewModel.getMessage());

        assertNull(foodDataAccess.getFoodById(CHICKEN_ID));

        assertEquals(
                1,
                foodDataAccess.getAllFoods().size());
    }

    /**
     * Verifies that null and whitespace-only identifiers
     * are rejected without changing the repository.
     */
    @Test
    void invalidFoodIdsDoNotModifyRepository() {
        deleteController.execute(null);

        assertFalse(deleteViewModel.isSuccess());
        assertNull(deleteViewModel.getDeletedFoodId());

        deleteController.execute("   ");

        assertFalse(deleteViewModel.isSuccess());
        assertNull(deleteViewModel.getDeletedFoodId());

        assertNotNull(
                foodDataAccess.getFoodById(CHICKEN_ID));

        assertNotNull(
                foodDataAccess.getFoodById(RICE_ID));

        assertEquals(
                2,
                foodDataAccess.getAllFoods().size());
    }

    /**
     * Verifies that deleting a food releases its name
     * so a new food can use that name without violating
     * the repository's uniqueness rule.
     */
    @Test
    void deletedFoodNameCanBeReused() {
        deleteController.execute(CHICKEN_ID);

        assertTrue(deleteViewModel.isSuccess());

        FoodItem replacement = new FoodItem(
                "food-3",
                "Chicken Breast",
                new NutritionTotals(170, 32, 0, 4));

        assertDoesNotThrow(
                () -> foodDataAccess.addFood(replacement));

        assertNotNull(
                foodDataAccess.getFoodById("food-3"));

        assertEquals(
                "Chicken Breast",
                foodDataAccess.getFoodById("food-3")
                        .getName());

        assertNull(
                foodDataAccess.getFoodById(CHICKEN_ID));

        assertEquals(
                2,
                foodDataAccess.getAllFoods().size());
    }
}
