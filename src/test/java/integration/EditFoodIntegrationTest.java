package integration;

import data_access.food_bank.InMemoryFoodBankDataAccessObject;
import entity.FoodItem;
import entity.NutritionTotals;

import interface_adapter.food_bank.edit_food.EditFoodController;
import interface_adapter.food_bank.edit_food.EditFoodPresenter;
import interface_adapter.food_bank.edit_food.EditFoodViewModel;
import interface_adapter.food_bank.search_food.SearchFoodController;
import interface_adapter.food_bank.search_food.SearchFoodPresenter;
import interface_adapter.food_bank.search_food.SearchFoodViewModel;
import interface_adapter.food_bank.search_food.SearchFoodViewModel.FoodData;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankController;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankPresenter;
import interface_adapter.food_bank.view_food_bank.ViewFoodBankViewModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import use_case.food_bank.edit_food.EditFoodInteractor;
import use_case.food_bank.search_food.SearchFoodInteractor;
import use_case.food_bank.view_food_bank.ViewFoodBankInteractor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for the Edit Food use case.
 *
 * <p>Verifies the complete Edit Food flow using the
 * actual in-memory food repository, controller,
 * interactor, presenter, and view model.</p>
 *
 * <p>Also verifies that View Food Bank and Search Food
 * retrieve the updated information through the shared
 * data access object.</p>
 *
 * <p>These tests do not instantiate Swing components.
 * The Edit Food dialog will be tested manually.</p>
 */
class EditFoodIntegrationTest {

    private static final String CHICKEN_ID = "food-1";
    private static final String RICE_ID = "food-2";
    private static final double DELTA = 0.0001;

    private InMemoryFoodBankDataAccessObject foodDataAccess;

    private EditFoodController editController;
    private EditFoodViewModel editViewModel;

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

        // Edit Food dependencies.
        editViewModel = new EditFoodViewModel();

        EditFoodPresenter editPresenter =
                new EditFoodPresenter(editViewModel);

        EditFoodInteractor editInteractor =
                new EditFoodInteractor(
                        foodDataAccess, editPresenter);

        editController =
                new EditFoodController(editInteractor);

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
     * Verifies successful editing through the complete
     * controller-to-repository-to-presenter flow.
     */
    @Test
    void successfulEditUpdatesRepositoryAndViewModel() {
        editController.execute(
                CHICKEN_ID,
                "Grilled Chicken",
                180, 32, 1, 4);

        assertTrue(editViewModel.isSuccess());
        assertEquals(
                CHICKEN_ID,
                editViewModel.getUpdatedFoodId());

        assertTrue(
                editViewModel.getMessage()
                        .contains("Grilled Chicken"));

        FoodItem updated =
                foodDataAccess.getFoodById(CHICKEN_ID);

        assertNotNull(updated);
        assertEquals("Grilled Chicken", updated.getName());

        NutritionTotals nutrition =
                updated.getNutritionPer100g();

        assertEquals(180, nutrition.getCalories(), DELTA);
        assertEquals(32, nutrition.getProtein(), DELTA);
        assertEquals(1, nutrition.getCarbs(), DELTA);
        assertEquals(4, nutrition.getFat(), DELTA);
    }

    /**
     * Verifies that editing preserves food identity and
     * does not create an additional repository entry.
     */
    @Test
    void editPreservesIdAndRepositorySize() {
        editController.execute(
                CHICKEN_ID,
                "Updated Chicken",
                170, 30, 0, 4);

        assertTrue(editViewModel.isSuccess());

        assertEquals(
                CHICKEN_ID,
                foodDataAccess.getFoodById(CHICKEN_ID)
                        .getId());

        assertEquals(
                2,
                foodDataAccess.getAllFoods().size());

        assertNotNull(
                foodDataAccess.getFoodById(RICE_ID));
    }

    /**
     * Verifies that renaming a food to another existing
     * food's name is rejected without changing its data.
     */
    @Test
    void duplicateNameDoesNotModifyRepository() {
        FoodItem original =
                foodDataAccess.getFoodById(CHICKEN_ID);

        editController.execute(
                CHICKEN_ID,
                "brown rice",
                200, 40, 0, 5);

        assertFalse(editViewModel.isSuccess());
        assertNull(editViewModel.getUpdatedFoodId());
        assertNotNull(editViewModel.getMessage());

        assertSame(
                original,
                foodDataAccess.getFoodById(CHICKEN_ID));

        assertEquals(
                "Chicken Breast",
                foodDataAccess.getFoodById(CHICKEN_ID)
                        .getName());
    }

    /**
     * Verifies that invalid nutritional information is
     * rejected before modifying the repository.
     */
    @Test
    void invalidNutritionDoesNotModifyRepository() {
        FoodItem original =
                foodDataAccess.getFoodById(CHICKEN_ID);

        editController.execute(
                CHICKEN_ID,
                "Updated Chicken",
                -10, 30, 0, 4);

        assertFalse(editViewModel.isSuccess());
        assertNull(editViewModel.getUpdatedFoodId());

        assertSame(
                original,
                foodDataAccess.getFoodById(CHICKEN_ID));

        assertEquals(
                165,
                foodDataAccess.getFoodById(CHICKEN_ID)
                        .getNutritionPer100g()
                        .getCalories(),
                DELTA);
    }

    /**
     * Verifies that View Food Bank retrieves the updated
     * food from the shared repository after editing.
     */
    @Test
    void viewFoodBankReflectsEditedFood() {
        editController.execute(
                CHICKEN_ID,
                "Grilled Chicken",
                180, 32, 1, 4);

        assertTrue(editViewModel.isSuccess());

        viewController.execute();

        assertTrue(viewViewModel.isSuccess());
        assertEquals(2, viewViewModel.getFoods().size());

        FoodItem updated = viewViewModel.getFoods()
                .stream()
                .filter(food ->
                        CHICKEN_ID.equals(food.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals("Grilled Chicken", updated.getName());

        assertEquals(
                180,
                updated.getNutritionPer100g()
                        .getCalories(),
                DELTA);
    }

    /**
     * Verifies that Search Food uses updated information
     * after an edit, rather than returning stale results.
     */
    @Test
    void searchFoodReflectsEditedFood() {
        editController.execute(
                CHICKEN_ID,
                "Grilled Chicken",
                180, 32, 1, 4);

        assertTrue(editViewModel.isSuccess());

        // Search using the new name.
        searchController.execute("grilled");

        assertTrue(searchViewModel.isSuccess());
        assertEquals(1, searchViewModel.getFoods().size());

        FoodData result =
                searchViewModel.getFoods().get(0);

        assertEquals(CHICKEN_ID, result.getId());
        assertEquals("Grilled Chicken", result.getName());
        assertEquals(180, result.getCalories(), DELTA);

        // The old name should no longer match.
        searchController.execute("breast");

        assertTrue(searchViewModel.isSuccess());
        assertTrue(searchViewModel.getFoods().isEmpty());

        // Other foods must remain searchable.
        searchController.execute("rice");

        assertTrue(searchViewModel.isSuccess());
        assertEquals(1, searchViewModel.getFoods().size());

        assertEquals(
                RICE_ID,
                searchViewModel.getFoods().get(0).getId());
    }
}
