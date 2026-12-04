package interface_adapter.import_food;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import use_case.import_food.ExternalFoodSearchResult;
import use_case.import_food.ImportFoodOutputData;

import javax.swing.SwingUtilities;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the Import Food presenter.
 *
 * <p>Verifies that use-case output is correctly converted
 * into presentation-ready food data and published through
 * the Import Food view model.</p>
 *
 * <p>Tests successful searches, empty results, error handling,
 * nutritional data integrity, property change notifications,
 * and Swing Event Dispatch Thread (EDT) safety.</p>
 *
 * <p>These tests do not require an external API, HTTP connection,
 * or actual Swing dialog.</p>
 */
class ImportFoodPresenterTest {

    /** View model receiving the presenter's results. */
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
     * Verifies that successful search results are converted
     * into presentation-ready food data.
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testSuccessfulSearch() throws Exception {
        ExternalFoodSearchResult banana =
                new ExternalFoodSearchResult(
                        "1001",
                        "Banana, raw",
                        89.0,
                        1.1,
                        22.8,
                        0.3);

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

        waitForEdt();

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
     * Verifies that a single matching food produces
     * the correct singular status message.
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testSingleSearchResult() throws Exception {
        ExternalFoodSearchResult food =
                createBanana();

        presenter.prepareSuccessView(
                new ImportFoodOutputData(List.of(food)));

        waitForEdt();

        assertTrue(viewModel.isSuccess());

        assertEquals(
                "1 matching food found.",
                viewModel.getMessage());

        assertEquals(1, viewModel.getFoods().size());
    }

    /**
     * Verifies that an empty result list is treated
     * as a successful search rather than a failure.
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testEmptySearchResults() throws Exception {
        presenter.prepareSuccessView(
                new ImportFoodOutputData(List.of()));

        waitForEdt();

        assertTrue(viewModel.isSuccess());

        assertTrue(viewModel.getFoods().isEmpty());

        assertEquals(
                "No matching foods found.",
                viewModel.getMessage());
    }

    /**
     * Verifies that a failed search clears previous
     * results and displays the provided error message.
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testFailureClearsPreviousResults() throws Exception {
        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(createBanana())));

        waitForEdt();

        assertEquals(1, viewModel.getFoods().size());

        presenter.prepareFailView(
                "Unable to search the nutritional database.");

        waitForEdt();

        assertFalse(viewModel.isSuccess());

        assertTrue(viewModel.getFoods().isEmpty());

        assertEquals(
                "Unable to search the nutritional database.",
                viewModel.getMessage());
    }

    /**
     * Verifies that null output data is reported
     * as a failure.
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testNullOutputData() throws Exception {
        presenter.prepareSuccessView(null);

        waitForEdt();

        assertFalse(viewModel.isSuccess());

        assertTrue(viewModel.getFoods().isEmpty());

        assertEquals(
                "The nutritional database returned invalid results.",
                viewModel.getMessage());
    }

    /**
     * Verifies that null and blank failure messages
     * are replaced with a default message.
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testDefaultFailureMessages() throws Exception {
        presenter.prepareFailView(null);

        waitForEdt();

        assertFalse(viewModel.isSuccess());

        assertEquals(
                "Unable to search for foods.",
                viewModel.getMessage());

        presenter.prepareFailView("   ");

        waitForEdt();

        assertFalse(viewModel.isSuccess());

        assertEquals(
                "Unable to search for foods.",
                viewModel.getMessage());
    }

    /**
     * Verifies that the presenter preserves food identifiers
     * and nutritional values during DTO conversion.
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testNutritionDataIntegrity() throws Exception {
        ExternalFoodSearchResult chicken =
                new ExternalFoodSearchResult(
                        "2001",
                        "Chicken breast",
                        165.0,
                        31.0,
                        0.0,
                        3.6);

        presenter.prepareSuccessView(
                new ImportFoodOutputData(List.of(chicken)));

        waitForEdt();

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
     * Verifies that updating the ViewModel fires
     * the expected property change event.
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testPropertyChangeNotification() throws Exception {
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

        waitForEdt();

        assertEquals(1, notificationCount.get());

        presenter.prepareFailView("Search failed.");

        waitForEdt();

        assertEquals(2, notificationCount.get());
    }

    /**
     * Verifies that removed listeners no longer
     * receive property change notifications.
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testRemovePropertyChangeListener() throws Exception {
        AtomicInteger notificationCount =
                new AtomicInteger();

        java.beans.PropertyChangeListener listener =
                event -> notificationCount.incrementAndGet();

        viewModel.addPropertyChangeListener(listener);

        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(createBanana())));

        waitForEdt();

        assertEquals(1, notificationCount.get());

        viewModel.removePropertyChangeListener(listener);

        presenter.prepareFailView("Search failed.");

        waitForEdt();

        assertEquals(1, notificationCount.get());
    }

    /**
     * Verifies that the presenter publishes ViewModel
     * updates on Swing's Event Dispatch Thread.
     *
     * <p>The presenter is called from the JUnit test
     * thread, which is not the EDT. The resulting
     * property change notification must occur on the EDT.</p>
     *
     * @throws Exception if EDT synchronization fails
     */
    @Test
    void testUpdatesOccurOnEdt() throws Exception {
        AtomicBoolean listenerCalled =
                new AtomicBoolean(false);

        AtomicBoolean updatedOnEdt =
                new AtomicBoolean(false);

        viewModel.addPropertyChangeListener(event -> {
            listenerCalled.set(true);

            updatedOnEdt.set(
                    SwingUtilities.isEventDispatchThread());
        });

        presenter.prepareSuccessView(
                new ImportFoodOutputData(
                        List.of(createBanana())));

        waitForEdt();

        assertTrue(listenerCalled.get());
        assertTrue(updatedOnEdt.get());
    }

    /**
     * Verifies that the presenter also works when
     * invoked directly from the Swing EDT.
     *
     * @throws Exception if EDT execution fails
     */
    @Test
    void testPresenterCalledOnEdt() throws Exception {
        AtomicBoolean updatedOnEdt =
                new AtomicBoolean(false);

        viewModel.addPropertyChangeListener(event ->
                updatedOnEdt.set(
                        SwingUtilities.isEventDispatchThread()));

        SwingUtilities.invokeAndWait(() ->
                presenter.prepareSuccessView(
                        new ImportFoodOutputData(
                                List.of(createBanana()))));

        assertTrue(updatedOnEdt.get());
        assertTrue(viewModel.isSuccess());
        assertEquals(1, viewModel.getFoods().size());
    }

    /**
     * Verifies that the presenter rejects a null ViewModel.
     */
    @Test
    void testNullViewModel() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ImportFoodPresenter(null));
    }

    /**
     * Creates a reusable sample food result.
     *
     * @return external food search result for a banana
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

    /**
     * Waits for all previously scheduled Swing EDT
     * updates to complete before assertions.
     *
     * <p>The presenter uses SwingUtilities.invokeLater()
     * when called from a background thread. This helper
     * ensures those scheduled updates have been processed.</p>
     *
     * @throws Exception if EDT synchronization fails
     */
    private void waitForEdt() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            // All previously queued EDT operations have completed.
        });
    }
}