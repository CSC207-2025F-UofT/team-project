package timer_settings;

import data_access.InMemoryTimerDataAccess;
import entities.TimerSessionFactory;
import org.junit.jupiter.api.Test;
import use_case.update_timer_settings.*;

import static org.junit.jupiter.api.Assertions.*;

class UpdateTimerSettingsInteractorTest {

    /**
     * Tests that valid focus and break durations have been saved correctly.
     */
    @Test
    void successTest() {
        UpdateTimerSettingsInputData inputData = new UpdateTimerSettingsInputData(30, 10);
        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);

        UpdateTimerSettingsOutputBoundary presenter = new UpdateTimerSettingsOutputBoundary() {
            @Override
            public void prepareSuccessView(UpdateTimerSettingsOutputData outputData) {
                // Check that the output data contains the correct durations
                assertEquals(30, outputData.getFocusDuration());
                assertEquals(10, outputData.getBreakDuration());

                // Check that the new durations are saved in the data access object
                assertEquals(30, dataAccess.getFocusDuration());
                assertEquals(10, dataAccess.getBreakDuration());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("The use case should succeed.");
            }
        };

        UpdateTimerSettingsInputBoundary interactor = new UpdateTimerSettingsInteractor(presenter, dataAccess,
                timerSessionFactory);
        interactor.execute(inputData);
    }

    /**
     * Tests that invalid focus and break durations receive the appropriate error message.
     */
    @Test
    void failureBothDurationsTest() {
        UpdateTimerSettingsInputData inputData = new UpdateTimerSettingsInputData(0, -5);
        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);

        UpdateTimerSettingsOutputBoundary presenter = new UpdateTimerSettingsOutputBoundary() {
            @Override
            public void prepareSuccessView(UpdateTimerSettingsOutputData outputData) {
                // Fail the test if the success view is incorrectly called
                fail("The success view should not be called.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                // Check that the error message identifies both invalid durations
                assertEquals("Focus duration and break duration must be greater than 0.", errorMessage);
            }
        };

        UpdateTimerSettingsInputBoundary interactor = new UpdateTimerSettingsInteractor(presenter, dataAccess,
                timerSessionFactory);
        interactor.execute(inputData);
    }

    /**
     * Tests that invalid break durations receive the appropriate error message.
     */
    @Test
    void failureBreakDurationInvalidTest() {
        UpdateTimerSettingsInputData inputData = new UpdateTimerSettingsInputData(25, 0);
        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);

        UpdateTimerSettingsOutputBoundary presenter = new UpdateTimerSettingsOutputBoundary() {
            @Override
            public void prepareSuccessView(UpdateTimerSettingsOutputData outputData) {
                // Fail the test if the success view is incorrectly called
                fail("The success view should not be called.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                // Check that the error message identifies the break duration as invalid
                assertEquals("Break duration must be greater than 0.", errorMessage);
            }
        };

        UpdateTimerSettingsInputBoundary interactor = new UpdateTimerSettingsInteractor(presenter, dataAccess,
                timerSessionFactory);
        interactor.execute(inputData);
    }

    /**
     * Tests that invalid focus durations receive the appropriate error message.
     */
    @Test
    void failureFocusDurationInvalidTest() {
        UpdateTimerSettingsInputData inputData = new UpdateTimerSettingsInputData(-1, 5);
        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);

        UpdateTimerSettingsOutputBoundary presenter = new UpdateTimerSettingsOutputBoundary() {
            @Override
            public void prepareSuccessView(UpdateTimerSettingsOutputData outputData) {
                // Fail the test if the success view is incorrectly called
                fail("The success view should not be called.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                // Check that the error message identifies the focus duration as invalid
                assertEquals("Focus duration must be greater than 0.", errorMessage);
            }
        };

        UpdateTimerSettingsInputBoundary interactor = new UpdateTimerSettingsInteractor(presenter, dataAccess,
                timerSessionFactory);
        interactor.execute(inputData);
    }
}
