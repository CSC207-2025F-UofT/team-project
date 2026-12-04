package use_case.food_bank.import_food;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Import Food interactor.
 *
 * <p>Tests the business logic of searching an external
 * nutritional database without making real HTTP requests.</p>
 *
 * <p>Uses a fake data access implementation to simulate
 * successful searches, empty results, service failures,
 * and interrupted requests.</p>
 *
 * <p>Uses a fake presenter to verify that the interactor
 * produces the correct output through its output boundary.</p>
 */
class ImportFoodInteractorTest {

    /** Fake external nutritional database. */
    private FakeExternalFoodDataAccess dataAccess;

    /** Fake output boundary recording presentation results. */
    private FakeImportFoodPresenter presenter;

    /** Interactor under test. */
    private ImportFoodInteractor interactor;

    /**
     * Creates fresh dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        dataAccess = new FakeExternalFoodDataAccess();
        presenter = new FakeImportFoodPresenter();

        interactor = new ImportFoodInteractor(
                dataAccess,
                presenter);
    }

    /**
     * Clears the interrupted status after tests that
     * simulate interrupted external requests.
     */
    @AfterEach
    void tearDown() {
        Thread.interrupted();
    }

    /**
     * Verifies that a valid query returns matching foods.
     */
    @Test
    void testSuccessfulSearch() {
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

        dataAccess.results = List.of(
                banana,
                driedBanana);

        interactor.execute(
                new ImportFoodInputData("banana"));

        assertTrue(presenter.success);
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);

        assertEquals(
                2,
                presenter.outputData.getFoods().size());

        assertEquals(
                "Banana, raw",
                presenter.outputData.getFoods()
                        .get(0).getName());

        assertEquals(
                "Banana, dried",
                presenter.outputData.getFoods()
                        .get(1).getName());

        assertEquals("banana", dataAccess.lastQuery);
        assertEquals(1, dataAccess.searchCount);
    }

    /**
     * Verifies that leading and trailing whitespace
     * is removed before searching.
     */
    @Test
    void testQueryWhitespaceNormalization() {
        interactor.execute(
                new ImportFoodInputData("   chicken breast   "));

        assertTrue(presenter.success);
        assertEquals(
                "chicken breast",
                dataAccess.lastQuery);

        assertEquals(1, dataAccess.searchCount);
    }

    /**
     * Verifies that a successful search with no matches
     * produces empty output rather than a failure.
     */
    @Test
    void testEmptySearchResults() {
        dataAccess.results = List.of();

        interactor.execute(
                new ImportFoodInputData("unknown food"));

        assertTrue(presenter.success);
        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);

        assertTrue(
                presenter.outputData.getFoods().isEmpty());

        assertEquals(1, dataAccess.searchCount);
    }

    /**
     * Verifies that null input data is rejected
     * without contacting the external database.
     */
    @Test
    void testNullInputData() {
        interactor.execute(null);

        assertFalse(presenter.success);

        assertEquals(
                "Search information cannot be null.",
                presenter.errorMessage);

        assertNull(presenter.outputData);
        assertEquals(0, dataAccess.searchCount);
    }

    /**
     * Verifies that a null query is rejected.
     */
    @Test
    void testNullQuery() {
        interactor.execute(
                new ImportFoodInputData(null));

        assertFalse(presenter.success);

        assertEquals(
                "Please enter a food name to search.",
                presenter.errorMessage);

        assertEquals(0, dataAccess.searchCount);
    }

    /**
     * Verifies that an empty query is rejected.
     */
    @Test
    void testEmptyQuery() {
        interactor.execute(
                new ImportFoodInputData(""));

        assertFalse(presenter.success);

        assertEquals(
                "Please enter a food name to search.",
                presenter.errorMessage);

        assertEquals(0, dataAccess.searchCount);
    }

    /**
     * Verifies that whitespace-only queries
     * are rejected.
     */
    @Test
    void testWhitespaceOnlyQuery() {
        interactor.execute(
                new ImportFoodInputData("     "));

        assertFalse(presenter.success);

        assertEquals(
                "Please enter a food name to search.",
                presenter.errorMessage);

        assertEquals(0, dataAccess.searchCount);
    }

    /**
     * Verifies that a null response from the
     * external DAO is treated as a failure.
     */
    @Test
    void testNullExternalResponse() {
        dataAccess.results = null;

        interactor.execute(
                new ImportFoodInputData("banana"));

        assertFalse(presenter.success);

        assertEquals(
                "The nutritional database returned "
                        + "an invalid response.",
                presenter.errorMessage);

        assertNull(presenter.outputData);
        assertEquals(1, dataAccess.searchCount);
    }

    /**
     * Verifies that an IOException from the external
     * database is communicated through the output boundary.
     */
    @Test
    void testExternalServiceFailure() {
        dataAccess.throwIOException = true;

        interactor.execute(
                new ImportFoodInputData("banana"));

        assertFalse(presenter.success);

        assertEquals(
                "Unable to search the nutritional database. "
                        + "Please try again later.",
                presenter.errorMessage);

        assertNull(presenter.outputData);
        assertEquals(1, dataAccess.searchCount);
    }

    /**
     * Verifies that interrupted external requests
     * are reported as failures and the interrupted
     * status of the thread is preserved.
     */
    @Test
    void testInterruptedSearch() {
        dataAccess.throwInterruptedException = true;

        interactor.execute(
                new ImportFoodInputData("banana"));

        assertFalse(presenter.success);

        assertEquals(
                "The food search was interrupted.",
                presenter.errorMessage);

        assertNull(presenter.outputData);

        assertTrue(Thread.currentThread().isInterrupted());
        assertEquals(1, dataAccess.searchCount);
    }

    /**
     * Verifies that the interactor rejects
     * missing dependencies.
     */
    @Test
    void testNullDependencies() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ImportFoodInteractor(
                        null,
                        presenter));

        assertThrows(
                IllegalArgumentException.class,
                () -> new ImportFoodInteractor(
                        dataAccess,
                        null));
    }

    /**
     * Verifies that returned food information
     * preserves the original nutritional values.
     */
    @Test
    void testNutritionDataIntegrity() {
        ExternalFoodSearchResult food =
                new ExternalFoodSearchResult(
                        "2001",
                        "Chicken breast",
                        165.0,
                        31.0,
                        0.0,
                        3.6);

        dataAccess.results = List.of(food);

        interactor.execute(
                new ImportFoodInputData("chicken"));

        ExternalFoodSearchResult result =
                presenter.outputData.getFoods().get(0);

        assertEquals("2001", result.getExternalId());
        assertEquals("Chicken breast", result.getName());

        assertEquals(165.0, result.getCalories(), 0.0001);
        assertEquals(31.0, result.getProtein(), 0.0001);
        assertEquals(0.0, result.getCarbs(), 0.0001);
        assertEquals(3.6, result.getFat(), 0.0001);
    }

    /**
     * Fake external data access implementation.
     *
     * <p>Allows each test to configure search results
     * or simulate external service failures.</p>
     */
    private static class FakeExternalFoodDataAccess
            implements ExternalFoodDataAccessInterface {

        private List<ExternalFoodSearchResult> results =
                new ArrayList<>();

        private String lastQuery;
        private int searchCount;

        private boolean throwIOException;
        private boolean throwInterruptedException;

        /**
         * Simulates an external food search.
         *
         * @param query search query
         * @return configured results
         * @throws IOException if an API failure is simulated
         * @throws InterruptedException if interruption
         *         is simulated
         */
        @Override
        public List<ExternalFoodSearchResult> searchFoods(
                String query)
                throws IOException, InterruptedException {

            lastQuery = query;
            searchCount++;

            if (throwIOException) {
                throw new IOException(
                        "Simulated external API failure.");
            }

            if (throwInterruptedException) {
                throw new InterruptedException(
                        "Simulated interrupted request.");
            }

            return results;
        }
    }

    /**
     * Fake presenter recording output boundary calls.
     *
     * <p>Allows tests to verify whether the interactor
     * reports success or failure without constructing
     * actual Swing components or a ViewModel.</p>
     */
    private static class FakeImportFoodPresenter
            implements ImportFoodOutputBoundary {

        private boolean success;
        private ImportFoodOutputData outputData;
        private String errorMessage;

        /**
         * Records a successful search result.
         *
         * @param outputData matching external foods
         */
        @Override
        public void prepareSuccessView(
                ImportFoodOutputData outputData) {

            success = true;
            this.outputData = outputData;
            errorMessage = null;
        }

        /**
         * Records a failed search result.
         *
         * @param errorMessage failure description
         */
        @Override
        public void prepareFailView(
                String errorMessage) {

            success = false;
            outputData = null;
            this.errorMessage = errorMessage;
        }
    }
}