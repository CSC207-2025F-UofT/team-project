package start_timer;

import data_access.InMemoryTimerDataAccess;
import entities.Session;
import entities.TimerSessionFactory;
import org.junit.jupiter.api.Test;
import use_case.start_timer.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StartTimerInteractorTest {

    /**
     * Tests that a focus timer starts with the correct duration
     * and the timer countdown updates as expected.
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @Test
    void successFocusSessionTest() throws InterruptedException {
        StartTimerInputData timerInputData = new StartTimerInputData("focus");

        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);
        dataAccess.save(new Session(25, 5));

        List<String> timerValues = new ArrayList<>(); // Keeps track of all the strings displayed by the timer

        StartTimerOutputBoundary successPresenter = new StartTimerOutputBoundary() {
            @Override
            public void prepareSuccessView(StartTimerOutputData outputData) {
                assertEquals(25, outputData.getDurationMinutes());
                assertEquals("focus", outputData.getSessionType());
            }

            @Override
            public void updateTimerCountdown(String timerString) {
                timerValues.add(timerString);
            }

            @Override
            public void prepareTimerFinishedView(String finishedSessionType, int nextDuration) {
                fail("Timer should not finish since it is a 25 minute session.");
            }
        };

        StartTimerInputBoundary startTimerInteractor = new StartTimerInteractor(successPresenter, dataAccess);
        startTimerInteractor.execute(timerInputData);

        // Wait for the timer to update its countdown
        Thread.sleep(1300);

        assertFalse(timerValues.isEmpty());
        assertEquals("24:59", timerValues.get(0));

        // Stop the timer after the test
        dataAccess.setTimerRunning(false);
    }

    /**
     * Tests that a break timer starts with the correct duration
     * and the timer countdown updates as expected.
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @Test
    void successBreakSessionTest() {
        StartTimerInputData timerInputData = new StartTimerInputData("break");

        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);
        dataAccess.save(new Session(25, 5));

        StartTimerOutputBoundary successPresenter = new StartTimerOutputBoundary() {
            @Override
            public void prepareSuccessView(StartTimerOutputData outputData) {
                assertEquals(5, outputData.getDurationMinutes());
                assertEquals("break", outputData.getSessionType());
            }

            @Override
            public void updateTimerCountdown(String timerString) {
            }

            @Override
            public void prepareTimerFinishedView(String finishedSessionType, int nextDuration) {
            }
        };

        StartTimerInputBoundary interactor = new StartTimerInteractor(successPresenter, dataAccess);
        interactor.execute(timerInputData);

        // Check that the timer has started successfully.
        assertTrue(dataAccess.isTimerRunning());

        // Stop the timer after the test
        dataAccess.setTimerRunning(false);
    }

    /**
     * Tests that a completed focus sessions switches to a break session.
     * Checks to see that the running timer stops and the presenter receives the correct break duration.
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @Test
    void focusToBreakTest() throws InterruptedException {
        StartTimerInputData inputData = new StartTimerInputData("focus");

        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);
        dataAccess.save(new Session(0, 5));

        // Stores the completed session type and the next session duration
        List<String> finishedTypes = new ArrayList<>();
        List<Integer> nextDurations = new ArrayList<>();

        StartTimerOutputBoundary presenter = new StartTimerOutputBoundary() {
            @Override
            public void prepareSuccessView(StartTimerOutputData outputData) {
            }

            @Override
            public void updateTimerCountdown(String timerString) {

            }

            @Override
            public void prepareTimerFinishedView(String finishedSessionType, int nextDuration) {
                finishedTypes.add(finishedSessionType);
                nextDurations.add(nextDuration);
            }
        };

        StartTimerInputBoundary interactor = new StartTimerInteractor(presenter, dataAccess);
        interactor.execute(inputData);

        Thread.sleep(1300);

        assertFalse(dataAccess.isTimerRunning());
        assertEquals(1, finishedTypes.size());
        assertEquals("focus", finishedTypes.get(0));
        assertEquals(5, nextDurations.get(0));
    }

    /**
     * Tests that a completed break sessions switches to a focus session.
     * Checks to see that the running timer stops and the presenter receives the correct focus duration.
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @Test
    void breakToFocusTest() throws InterruptedException {
        StartTimerInputData inputData = new StartTimerInputData("break");

        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);
        dataAccess.save(new Session(25, 0));

        // Stores the completed session type and the next session duration
        List<String> finishedTypes = new ArrayList<>();
        List<Integer> nextDurations = new ArrayList<>();

        StartTimerOutputBoundary presenter = new StartTimerOutputBoundary() {
            @Override
            public void prepareSuccessView(StartTimerOutputData outputData) {
            }

            @Override
            public void updateTimerCountdown(String timerString) {

            }

            @Override
            public void prepareTimerFinishedView(String finishedSessionType, int nextDuration) {
                finishedTypes.add(finishedSessionType);
                nextDurations.add(nextDuration);
            }
        };

        StartTimerInputBoundary interactor = new StartTimerInteractor(presenter, dataAccess);
        interactor.execute(inputData);

        Thread.sleep(1300);

        assertFalse(dataAccess.isTimerRunning());
        assertEquals(1, finishedTypes.size());
        assertEquals("break", finishedTypes.get(0));
        assertEquals(25, nextDurations.get(0));

    }

    /**
     * Tests that starting a new timer while another timer is running replaces the previous timer.
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    @Test
    void restartRunningTimerTest() throws InterruptedException {
        StartTimerInputData focusInputData = new StartTimerInputData("focus");
        StartTimerInputData breakInputData = new StartTimerInputData("break");

        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);
        dataAccess.save(new Session(25, 5));

        List<String> timerValues = new ArrayList<>();

        StartTimerOutputBoundary presenter = new StartTimerOutputBoundary() {
            @Override
            public void prepareSuccessView(StartTimerOutputData outputData) {
            }

            @Override
            public void updateTimerCountdown(String timerString) {
                timerValues.add(timerString);
            }

            @Override
            public void prepareTimerFinishedView(String finishedSessionType, int nextDuration) {
                fail("Timer should not finish after 1 second.");
            }
        };

        StartTimerInputBoundary interactor = new StartTimerInteractor(presenter, dataAccess);
        // Start a new break timer while the focus timer is still running
        interactor.execute(focusInputData);
        interactor.execute(breakInputData);

        Thread.sleep(1300);

        // Check that only the new break timer updates the countdown
        assertEquals(1, timerValues.size());
        assertEquals("04:59", timerValues.get(0));

        dataAccess.setTimerRunning(false);
    }

    /**
     * Tests that the interactor handles an invalid session type (no timer should run).
     */
    @Test
    void invalidSessionTypeTest() {
        StartTimerInputData timerInputData = new StartTimerInputData("invalid");

        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);
        dataAccess.save(new Session(25, 5));

        StartTimerOutputBoundary successPresenter = new StartTimerOutputBoundary() {
            @Override
            public void prepareSuccessView(StartTimerOutputData outputData) {
                assertEquals(0, outputData.getDurationMinutes());
                assertEquals("invalid", outputData.getSessionType());
            }

            @Override
            public void updateTimerCountdown(String timerString) {
            }

            @Override
            public void prepareTimerFinishedView(String finishedSessionType, int nextDuration) {
            }
        };

        StartTimerInputBoundary interactor = new StartTimerInteractor(successPresenter, dataAccess);
        interactor.execute(timerInputData);

        dataAccess.setTimerRunning(false);
    }

}
