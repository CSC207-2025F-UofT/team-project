package interface_adapter.food_bank.add_food;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.food_bank.add_food.AddFoodOutputData;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Add Food presenter.
 *
 * <p>Verifies that the presenter correctly transfers
 * Add Food use-case results to AddFoodViewModel.
 *
 * <p>Tests successful food creation, nutritional data
 * preservation, failure handling, stale data clearing,
 * property-change notifications, and invalid inputs.
 *
 * <p>These tests use the real presenter and view model,
 * but do not require Swing components, a database,
 * or the Add Food interactor.
 */
public class AddFoodPresenterTest {

    /** View model receiving presenter updates. */
    private AddFoodViewModel viewModel;

    /** Presenter being tested. */
    private AddFoodPresenter presenter;

    /**
     * Creates fresh presenter dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        viewModel = new AddFoodViewModel();
        presenter = new AddFoodPresenter(viewModel);
    }

    /**
     * Verifies that a successful Add Food result updates
     * the view model with the correct status and message.
     */
    @Test
    void testPrepareSuccessView() {
        AddFoodOutputData outputData = createOutputData(
                "food-123",
                "Chicken Breast",
                165,
                31,
                0,
                3.6);

        presenter.prepareSuccessView(outputData);

        assertTrue(viewModel.isSuccess());

        assertEquals(
                "Chicken Breast added successfully.",
                viewModel.getMessage());

        assertEquals("food-123", viewModel.getFoodId());
        assertEquals("Chicken Breast", viewModel.getFoodName());
    }

    /**
     * Verifies that the presenter preserves all nutritional
     * values received from the Add Food interactor.
     */
    @Test
    void testNutritionValuesPreserved() {
        AddFoodOutputData outputData = createOutputData(
                "food-456",
                "Brown Rice",
                111,
                2.6,
                23,
                0.9);

        presenter.prepareSuccessView(outputData);

        assertTrue(viewModel.isSuccess());

        assertEquals(111, viewModel.getCalories(), 0.0001);
        assertEquals(2.6, viewModel.getProtein(), 0.0001);
        assertEquals(23, viewModel.getCarbs(), 0.0001);
        assertEquals(0.9, viewModel.getFat(), 0.0001);
    }

    /**
     * Verifies that zero nutritional values are preserved.
     *
     * <p>Zero is a valid value for individual nutrients.
     */
    @Test
    void testZeroNutritionValues() {
        AddFoodOutputData outputData = createOutputData(
                "food-789",
                "Water",
                0,
                0,
                0,
                0);

        presenter.prepareSuccessView(outputData);

        assertTrue(viewModel.isSuccess());

        assertEquals(0, viewModel.getCalories(), 0.0001);
        assertEquals(0, viewModel.getProtein(), 0.0001);
        assertEquals(0, viewModel.getCarbs(), 0.0001);
        assertEquals(0, viewModel.getFat(), 0.0001);
    }

    /**
     * Verifies that a failed Add Food operation updates
     * the view model with an unsuccessful status and
     * the provided error message.
     */
    @Test
    void testPrepareFailView() {
        presenter.prepareFailView(
                "A food with this name already exists.");

        assertFalse(viewModel.isSuccess());

        assertEquals(
                "A food with this name already exists.",
                viewModel.getMessage());

        assertNull(viewModel.getFoodId());
        assertNull(viewModel.getFoodName());
    }

    /**
     * Verifies that failure handling clears information
     * from a previously successful Add Food operation.
     *
     * <p>This prevents the UI from displaying stale food
     * information after an unsuccessful attempt.
     */
    @Test
    void testFailureClearsPreviousResults() {
        presenter.prepareSuccessView(
                createOutputData(
                        "food-123",
                        "Chicken Breast",
                        165,
                        31,
                        0,
                        3.6));

        assertTrue(viewModel.isSuccess());
        assertNotNull(viewModel.getFoodId());

        presenter.prepareFailView(
                "A food with this name already exists.");

        assertFalse(viewModel.isSuccess());

        assertNull(viewModel.getFoodId());
        assertNull(viewModel.getFoodName());

        assertEquals(0, viewModel.getCalories(), 0.0001);
        assertEquals(0, viewModel.getProtein(), 0.0001);
        assertEquals(0, viewModel.getCarbs(), 0.0001);
        assertEquals(0, viewModel.getFat(), 0.0001);

        assertEquals(
                "A food with this name already exists.",
                viewModel.getMessage());
    }

    /**
     * Verifies that a new successful result replaces
     * an earlier failure state.
     */
    @Test
    void testSuccessAfterFailure() {
        presenter.prepareFailView(
                "Food name cannot be empty.");

        assertFalse(viewModel.isSuccess());

        presenter.prepareSuccessView(
                createOutputData(
                        "food-123",
                        "Apple",
                        52,
                        0.3,
                        14,
                        0.2));

        assertTrue(viewModel.isSuccess());

        assertEquals("food-123", viewModel.getFoodId());
        assertEquals("Apple", viewModel.getFoodName());

        assertEquals(
                "Apple added successfully.",
                viewModel.getMessage());
    }

    /**
     * Verifies that a second successful result replaces
     * the previously presented food information.
     */
    @Test
    void testSuccessiveSuccessResults() {
        presenter.prepareSuccessView(
                createOutputData(
                        "food-1",
                        "Apple",
                        52,
                        0.3,
                        14,
                        0.2));

        presenter.prepareSuccessView(
                createOutputData(
                        "food-2",
                        "Banana",
                        89,
                        1.1,
                        23,
                        0.3));

        assertTrue(viewModel.isSuccess());

        assertEquals("food-2", viewModel.getFoodId());
        assertEquals("Banana", viewModel.getFoodName());

        assertEquals(89, viewModel.getCalories(), 0.0001);
        assertEquals(1.1, viewModel.getProtein(), 0.0001);

        assertEquals(
                "Banana added successfully.",
                viewModel.getMessage());
    }

    /**
     * Verifies that a successful presentation notifies
     * registered view-model listeners exactly once.
     */
    @Test
    void testSuccessNotifiesListeners() {
        AtomicInteger notificationCount = new AtomicInteger();

        viewModel.addPropertyChangeListener(event -> {
            if ("addFoodResult".equals(event.getPropertyName())) {
                notificationCount.incrementAndGet();
            }
        });

        presenter.prepareSuccessView(
                createOutputData(
                        "food-123",
                        "Chicken Breast",
                        165,
                        31,
                        0,
                        3.6));

        assertEquals(1, notificationCount.get());
    }

    /**
     * Verifies that a failed presentation notifies
     * registered view-model listeners exactly once.
     */
    @Test
    void testFailureNotifiesListeners() {
        AtomicInteger notificationCount = new AtomicInteger();

        viewModel.addPropertyChangeListener(event -> {
            if ("addFoodResult".equals(event.getPropertyName())) {
                notificationCount.incrementAndGet();
            }
        });

        presenter.prepareFailView(
                "Food name cannot be empty.");

        assertEquals(1, notificationCount.get());
    }

    /**
     * Verifies that listeners observe the completed
     * view-model state rather than partially updated data.
     */
    @Test
    void testListenerReceivesUpdatedState() {
        AtomicInteger notificationCount = new AtomicInteger();

        viewModel.addPropertyChangeListener(event -> {
            if ("addFoodResult".equals(event.getPropertyName())) {
                notificationCount.incrementAndGet();

                assertTrue(viewModel.isSuccess());
                assertEquals("Apple", viewModel.getFoodName());
                assertEquals(
                        "Apple added successfully.",
                        viewModel.getMessage());
                assertEquals(
                        52, viewModel.getCalories(), 0.0001);
            }
        });

        presenter.prepareSuccessView(
                createOutputData(
                        "food-123",
                        "Apple",
                        52,
                        0.3,
                        14,
                        0.2));

        assertEquals(1, notificationCount.get());
    }

    /**
     * Verifies that a null view model is rejected
     * when constructing the presenter.
     */
    @Test
    void testNullViewModelRejected() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new AddFoodPresenter(null));
    }

    /**
     * Creates valid Add Food output data for presenter tests.
     *
     * @param id unique food identifier
     * @param name food name
     * @param calories calories per 100 grams
     * @param protein protein per 100 grams
     * @param carbs carbohydrates per 100 grams
     * @param fat fat per 100 grams
     * @return output data for a successful Add Food operation
     */
    private AddFoodOutputData createOutputData(
            String id,
            String name,
            double calories,
            double protein,
            double carbs,
            double fat) {

        return new AddFoodOutputData(
                id,
                name,
                calories,
                protein,
                carbs,
                fat);
    }
}