package interface_adapter.food_bank.import_food;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import use_case.food_bank.import_food.ExternalFoodSearchResult;
import use_case.food_bank.import_food.ImportFoodOutputData;

import javax.swing.SwingUtilities;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Import Food presenter.
 *
 * <p>Verifies that the presenter converts use-case output
 * into presentation-ready data and publishes results
 * through the Import Food view model.</p>
 *
 * <p>Also verifies that property change notifications
 * occur synchronously on the calling thread.</p>
 *
 * <p>The presenter is independent of Swing. Scheduling
 * changes to Swing components on the Event Dispatch
 * Thread is the responsibility of the observing view.</p>
 *
 * <p>These tests require no HTTP connection, external
 * API key, or graphical interface.</p>
 */
class ImportFoodPresenterTest {

    /** View model receiving presentation results. */
    private ImportFoodViewModel viewModel;

    /** Presenter under test. */
    private ImportFoodPresenter presenter;

    /**
     * Creates fresh presenter dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        viewModel = new ImportFoodViewModel();
        presenter = new ImportFoodPresenter(viewModel);
    }

    /**
     * Verifies that multiple matching foods are converted
     * into presentation-ready results.
     */
    @Test
    void testSuccessfulSearch() {
        ExternalFoodSearchResult banana = createBanana();

        ExternalFoodSearchResult driedBanana =
                new ExternalFoodSearchResult(
                        "1002",
                        "Banana, dried",
                        346.0,
                        3.9,
                        88.3,
                        1.8);

        ImportFoodOutputData outputData =
                new ImportFoodOutputData(
                        List.of(banana, driedBanana));

        presenter.prepareSuccessView(outputData);

        assertTrue(viewModel.isSuccess());
        assertEquals(
                "2 matching foods found.",
                viewModel.getMessage());

        assertEquals(2, viewModel.getFoods().size());

        assertEquals(
                "Banana, raw",
                viewModel.getFoods().get(0).getName());

        assertEquals(
                "Banana, dried",
                viewModel.getFoods().get(1).getName());
    }

    /**
     * Verifies that a single search result produces
     * the correct singular status message.
     */
    @Test
    void testSingleSearchResult() {
        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(createBanana())));

        assertTrue(viewModel.isSuccess());

        assertEquals(
                "1 matching food found.",
                viewModel.getMessage());

        assertEquals(1, viewModel.getFoods().size());
    }

    /**
     * Verifies that an empty result list represents
     * a successful search with no matching foods.
     */
    @Test
    void testEmptySearchResults() {
        presenter.prepareSuccessView(
                new ImportFoodOutputData(List.of()));

        assertTrue(viewModel.isSuccess());
        assertTrue(viewModel.getFoods().isEmpty());

        assertEquals(
                "No matching foods found.",
                viewModel.getMessage());
    }

    /**
     * Verifies that a failed search clears previous
     * results and publishes the failure message.
     */
    @Test
    void testFailureClearsPreviousResults() {
        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(createBanana())));

        assertEquals(1, viewModel.getFoods().size());

        presenter.prepareFailView(
                "Unable to search the nutritional database.");

        assertFalse(viewModel.isSuccess());
        assertTrue(viewModel.getFoods().isEmpty());

        assertEquals(
                "Unable to search the nutritional database.",
                viewModel.getMessage());
    }

    /**
     * Verifies that null output data is treated
     * as a presentation failure.
     */
    @Test
    void testNullOutputData() {
        presenter.prepareSuccessView(null);

        assertFalse(viewModel.isSuccess());
        assertTrue(viewModel.getFoods().isEmpty());

        assertEquals(
                "The nutritional database returned invalid results.",
                viewModel.getMessage());
    }

    /**
     * Verifies that null and whitespace-only error
     * messages are replaced with a default message.
     */
    @Test
    void testDefaultFailureMessages() {
        presenter.prepareFailView(null);

        assertFalse(viewModel.isSuccess());

        assertEquals(
                "Unable to search for foods.",
                viewModel.getMessage());

        presenter.prepareFailView("   ");

        assertFalse(viewModel.isSuccess());

        assertEquals(
                "Unable to search for foods.",
                viewModel.getMessage());
    }

    /**
     * Verifies that external identifiers and nutritional
     * values are preserved during conversion.
     */
    @Test
    void testNutritionDataIntegrity() {
        ExternalFoodSearchResult chicken =
                new ExternalFoodSearchResult(
                        "2001",
                        "Chicken breast",
                        165.0,
                        31.0,
                        0.0,
                        3.6);

        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(chicken)));

        ImportFoodViewModel.FoodData result =
                viewModel.getFoods().get(0);

        assertEquals("2001", result.getExternalId());
        assertEquals("Chicken breast", result.getName());

        assertEquals(165.0, result.getCalories(), 0.0001);
        assertEquals(31.0, result.getProtein(), 0.0001);
        assertEquals(0.0, result.getCarbs(), 0.0001);
        assertEquals(3.6, result.getFat(), 0.0001);
    }

    /**
     * Verifies that a successful search publishes
     * the expected property change notification.
     */
    @Test
    void testPropertyChangeNotification() {
        AtomicInteger notificationCount =
                new AtomicInteger();

        viewModel.addPropertyChangeListener(event -> {
            assertEquals(
                    ImportFoodViewModel.SEARCH_RESULT_PROPERTY,
                    event.getPropertyName());

            notificationCount.incrementAndGet();
        });

        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(createBanana())));

        assertEquals(1, notificationCount.get());

        presenter.prepareFailView("Search failed.");

        assertEquals(2, notificationCount.get());
    }

    /**
     * Verifies that removed property change listeners
     * no longer receive notifications.
     */
    @Test
    void testRemovePropertyChangeListener() {
        AtomicInteger notificationCount =
                new AtomicInteger();

        PropertyChangeListener listener =
                event -> notificationCount.incrementAndGet();

        viewModel.addPropertyChangeListener(listener);

        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(createBanana())));

        assertEquals(1, notificationCount.get());

        viewModel.removePropertyChangeListener(listener);

        presenter.prepareFailView("Search failed.");

        assertEquals(1, notificationCount.get());
    }

    /**
     * Verifies that property change notifications occur
     * synchronously on the same thread that invokes
     * the presenter.
     *
     * <p>This test replaces the old assumption that
     * the presenter always dispatches updates to
     * Swing's Event Dispatch Thread.</p>
     */
    @Test
    void testNotificationOccursOnCallingThread() {
        Thread callingThread = Thread.currentThread();

        AtomicReference<Thread> listenerThread =
                new AtomicReference<>();

        AtomicBoolean listenerCalled =
                new AtomicBoolean(false);

        viewModel.addPropertyChangeListener(event -> {
            listenerCalled.set(true);
            listenerThread.set(Thread.currentThread());
        });

        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(createBanana())));

        assertTrue(listenerCalled.get());

        assertSame(
                callingThread,
                listenerThread.get());
    }

    /**
     * Verifies that the ViewModel is fully updated
     * before the presenter method returns.
     */
    @Test
    void testSynchronousViewModelUpdate() {
        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(createBanana())));

        assertTrue(viewModel.isSuccess());
        assertEquals(1, viewModel.getFoods().size());

        presenter.prepareFailView("Search failed.");

        assertFalse(viewModel.isSuccess());
        assertTrue(viewModel.getFoods().isEmpty());
    }

    /**
     * Verifies that when called on the Swing EDT,
     * the presenter performs its updates synchronously.
     *
     * <p>The presenter does not perform EDT scheduling
     * itself; it simply runs on its calling thread.</p>
     *
     * @throws Exception if the EDT invocation fails
     */
    @Test
    void testPresenterCalledOnEdt() throws Exception {
        AtomicBoolean listenerCalledOnEdt =
                new AtomicBoolean(false);

        viewModel.addPropertyChangeListener(event ->
                listenerCalledOnEdt.set(
                        SwingUtilities.isEventDispatchThread()));

        SwingUtilities.invokeAndWait(() ->
                presenter.prepareSuccessView(
                        new ImportFoodOutputData(
                                List.of(createBanana()))));

        assertTrue(listenerCalledOnEdt.get());
        assertTrue(viewModel.isSuccess());
        assertEquals(1, viewModel.getFoods().size());
    }

    /**
     * Verifies that the presenter rejects
     * a null ViewModel dependency.
     */
    @Test
    void testNullViewModel() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ImportFoodPresenter(null));
    }

    /**
     * Creates a reusable external search result
     * containing sample nutritional information.
     *
     * @return banana search result
     */
    private ExternalFoodSearchResult createBanana() {
        return new ExternalFoodSearchResult(
                "1001",
                "Banana, raw",
                89.0,
                1.1,
                22.8,
                0.3);
    }
}