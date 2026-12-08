package interface_adapter.food_bank.search_food;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.food_bank.search_food.SearchFoodOutputData;
import use_case.food_bank.search_food.SearchFoodOutputData.FoodData;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Search Food presenter.
 *
 * <p>Verifies that successful and unsuccessful search results
 * are correctly transferred to the Search Food view model.
 *
 * <p>Also verifies that listeners are notified when the
 * view model changes and that previous results are cleared
 * after a search failure.
 *
 * <p>These tests do not require Swing components, a database,
 * or a concrete Search Food interactor.
 */
public class SearchFoodPresenterTest {

    /** View model receiving presenter updates. */
    private SearchFoodViewModel viewModel;

    /** Presenter under test. */
    private SearchFoodPresenter presenter;

    /**
     * Creates fresh dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        viewModel = new SearchFoodViewModel();
        presenter = new SearchFoodPresenter(viewModel);
    }

    /**
     * Verifies that a successful search updates the view model
     * with matching foods and the correct result message.
     */
    @Test
    void testPrepareSuccessView() {
        FoodData chicken = createFood(
                "food-1", "Chicken Breast");

        FoodData rice = createFood(
                "food-2", "Chicken Rice");

        SearchFoodOutputData outputData =
                new SearchFoodOutputData(
                        Arrays.asList(chicken, rice),
                        "2 matching foods found.");

        presenter.prepareSuccessView(outputData);

        assertTrue(viewModel.isSuccess());
        assertEquals(
                "2 matching foods found.",
                viewModel.getMessage());

        assertEquals(2, viewModel.getFoods().size());
        assertEquals(
                "Chicken Breast",
                viewModel.getFoods().get(0).getName());
        assertEquals(
                "Chicken Rice",
                viewModel.getFoods().get(1).getName());
    }

    /**
     * Verifies that a successful search with no matches
     * produces an empty list without reporting a failure.
     */
    @Test
    void testPrepareSuccessViewWithNoMatches() {
        SearchFoodOutputData outputData =
                new SearchFoodOutputData(
                        Collections.emptyList(),
                        "No matching foods found.");

        presenter.prepareSuccessView(outputData);

        assertTrue(viewModel.isSuccess());
        assertTrue(viewModel.getFoods().isEmpty());

        assertEquals(
                "No matching foods found.",
                viewModel.getMessage());
    }

    /**
     * Verifies that search results preserve food identifiers
     * and nutritional information.
     */
    @Test
    void testFoodDataPreserved() {
        FoodData food = new FoodData(
                "food-123",
                "Chicken Breast",
                165,
                31,
                0,
                3.6);

        SearchFoodOutputData outputData =
                new SearchFoodOutputData(
                        Collections.singletonList(food),
                        "1 matching food found.");

        presenter.prepareSuccessView(outputData);

        SearchFoodViewModel.FoodData result = viewModel.getFoods().get(0);

        assertEquals("food-123", result.getId());
        assertEquals("Chicken Breast", result.getName());
        assertEquals(165, result.getCalories(), 0.0001);
        assertEquals(31, result.getProtein(), 0.0001);
        assertEquals(0, result.getCarbs(), 0.0001);
        assertEquals(3.6, result.getFat(), 0.0001);
    }

    /**
     * Verifies that a search failure updates the view model
     * with an error message and unsuccessful status.
     */
    @Test
    void testPrepareFailView() {
        presenter.prepareFailView(
                "Unable to search the food bank.");

        assertFalse(viewModel.isSuccess());
        assertTrue(viewModel.getFoods().isEmpty());

        assertEquals(
                "Unable to search the food bank.",
                viewModel.getMessage());
    }

    /**
     * Verifies that a failure clears results from a
     * previously successful search.
     */
    @Test
    void testFailureClearsPreviousResults() {
        FoodData apple = createFood("food-1", "Apple");

        presenter.prepareSuccessView(
                new SearchFoodOutputData(
                        Collections.singletonList(apple),
                        "1 matching food found."));

        assertEquals(1, viewModel.getFoods().size());

        presenter.prepareFailView(
                "Unable to search the food bank.");

        assertFalse(viewModel.isSuccess());
        assertTrue(viewModel.getFoods().isEmpty());
    }

    /**
     * Verifies that successful presenter updates notify
     * registered view-model listeners.
     */
    @Test
    void testSuccessNotifiesListeners() {
        AtomicInteger notificationCount =
                new AtomicInteger();

        viewModel.addPropertyChangeListener(event -> {
            if (SearchFoodViewModel.SEARCH_RESULT_PROPERTY
                    .equals(event.getPropertyName())) {
                notificationCount.incrementAndGet();
            }
        });

        presenter.prepareSuccessView(
                new SearchFoodOutputData(
                        Collections.emptyList(),
                        "No matching foods found."));

        assertEquals(1, notificationCount.get());
    }

    /**
     * Verifies that failed searches also notify listeners
     * so the UI can display the failure state.
     */
    @Test
    void testFailureNotifiesListeners() {
        AtomicInteger notificationCount =
                new AtomicInteger();

        viewModel.addPropertyChangeListener(event -> {
            if (SearchFoodViewModel.SEARCH_RESULT_PROPERTY
                    .equals(event.getPropertyName())) {
                notificationCount.incrementAndGet();
            }
        });

        presenter.prepareFailView(
                "Unable to search the food bank.");

        assertEquals(1, notificationCount.get());
    }

    /**
     * Verifies that the view-model result list cannot be
     * modified by external callers.
     */
    @Test
    void testResultListIsUnmodifiable() {
        FoodData apple = createFood("food-1", "Apple");

        presenter.prepareSuccessView(
                new SearchFoodOutputData(
                        Collections.singletonList(apple),
                        "1 matching food found."));

        List<SearchFoodViewModel.FoodData> results = viewModel.getFoods();

        assertThrows(
                UnsupportedOperationException.class,
                () -> results.clear());
    }

    /**
     * Verifies that a null view model is rejected
     * by the presenter constructor.
     */
    @Test
    void testNullViewModelRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new SearchFoodPresenter(null));
    }

    /**
     * Verifies that the presenter rejects null output data.
     */
    @Test
    void testNullOutputDataRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> presenter.prepareSuccessView(null));
    }

    /**
     * Creates a sample food search result.
     *
     * @param id unique food identifier
     * @param name food name
     * @return immutable food search result
     */
    private FoodData createFood(String id, String name) {
        return new FoodData(
                id,
                name,
                100,
                5,
                15,
                2);
    }
}
