package use_case.food_bank.add_food;

import entity.FoodItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests persistence failure handling in the Add Food use case.
 *
 * Uses a fake repository that simulates disk-write failures,
 * allowing the interactor to be tested independently of
 * actual filesystem operations.
 */
class AddFoodPersistenceFailureTest {

    private FakeFoodDataAccess dataAccess;
    private FakePresenter presenter;
    private AddFoodInteractor interactor;

    /**
     * Initializes fresh dependencies before each test.
     */
    @BeforeEach
    void setUp() {
        dataAccess = new FakeFoodDataAccess();
        presenter = new FakePresenter();
        interactor = new AddFoodInteractor(
                dataAccess, presenter);
    }

    /**
     * Verifies that a failed save produces a user-friendly
     * error message instead of reporting success.
     */
    @Test
    void testSaveFailureReportsError() {
        dataAccess.failSave = true;

        interactor.execute(createValidInput());

        assertTrue(presenter.failureCalled);
        assertFalse(presenter.successCalled);

        assertEquals(
                "Unable to save the food. "
                        + "Please check your storage and try again.",
                presenter.errorMessage);
    }

    /**
     * Verifies that no successful output is produced
     * when the repository cannot save the food.
     */
    @Test
    void testSaveFailureDoesNotReportSuccess() {
        dataAccess.failSave = true;

        interactor.execute(createValidInput());

        assertTrue(presenter.failureCalled);
        assertFalse(presenter.successCalled);
        assertNull(presenter.outputData);
        assertEquals(1, dataAccess.saveAttempts);
    }

    /**
     * Verifies that normal Add Food operations succeed
     * when persistent storage is available.
     */
    @Test
    void testSuccessfulSave() {
        interactor.execute(createValidInput());

        assertTrue(presenter.successCalled);
        assertFalse(presenter.failureCalled);
        assertNull(presenter.errorMessage);

        assertNotNull(presenter.outputData);
        assertEquals(
                "Cooked Rice",
                presenter.outputData.getFoodName());

        assertEquals(1, dataAccess.saveAttempts);
    }

    /**
     * Creates valid Add Food input data.
     *
     * @return sample food input
     */
    private AddFoodInputData createValidInput() {
        return new AddFoodInputData(
                "Cooked Rice",
                130,
                2.7,
                28.2,
                0.3);
    }

    /**
     * Fake repository that simulates persistent storage.
     */
    private static class FakeFoodDataAccess
            implements AddFoodDataAccessInterface {

        private boolean failSave;
        private int saveAttempts;

        /**
         * Checks whether a food ID exists.
         *
         * @param foodId food identifier
         * @return false for this test repository
         */
        @Override
        public boolean existsById(String foodId) {
            return false;
        }

        /**
         * Checks whether a food name exists.
         *
         * @param name food name
         * @return false for this test repository
         */
        @Override
        public boolean existsByName(String name) {
            return false;
        }

        /**
         * Simulates saving a food.
         *
         * @param food food to save
         * @throws UncheckedIOException when failure is enabled
         */
        @Override
        public void addFood(FoodItem food) {
            saveAttempts++;

            if (failSave) {
                throw new UncheckedIOException(
                        new IOException(
                                "Simulated disk-write failure."));
            }
        }
    }

    /**
     * Fake presenter recording success and failure results.
     */
    private static class FakePresenter
            implements AddFoodOutputBoundary {

        private boolean successCalled;
        private boolean failureCalled;

        private String errorMessage;
        private AddFoodOutputData outputData;

        /**
         * Captures a successful Add Food operation.
         *
         * @param outputData newly created food information
         */
        @Override
        public void prepareSuccessView(
                AddFoodOutputData outputData) {

            this.successCalled = true;
            this.failureCalled = false;
            this.outputData = outputData;
            this.errorMessage = null;
        }

        /**
         * Captures a failed Add Food operation.
         *
         * @param errorMessage failure description
         */
        @Override
        public void prepareFailView(String errorMessage) {

            this.failureCalled = true;
            this.successCalled = false;
            this.errorMessage = errorMessage;
            this.outputData = null;
        }
    }
}