package cancel_timer;

import data_access.InMemoryTimerDataAccess;
import entities.TimerSessionFactory;
import org.junit.jupiter.api.Test;
import use_case.cancel_timer.CancelTimerInputBoundary;
import use_case.cancel_timer.CancelTimerInteractor;
import use_case.cancel_timer.CancelTimerOutputBoundary;

import static org.junit.jupiter.api.Assertions.*;


class CancelTimerInteractorTest {

    /**
     * Tests that the running timer is successfully cancelled.
     */
    @Test
    void successCancelRunningTimerTest() {
        TimerSessionFactory timerSessionFactory = new TimerSessionFactory();
        InMemoryTimerDataAccess dataAccess = new InMemoryTimerDataAccess(timerSessionFactory);

        dataAccess.setTimerRunning(true);
        boolean[] successViewCalled = {false};

        CancelTimerOutputBoundary presenter = new CancelTimerOutputBoundary() {
            @Override
            public void prepareSuccessView() {
                successViewCalled[0] = true;
                assertFalse(dataAccess.isTimerRunning());
            }
        };

        CancelTimerInputBoundary interactor = new CancelTimerInteractor(presenter, dataAccess);
        interactor.execute();

        // Success view should always be called
        assertTrue(successViewCalled[0]);
        assertFalse(dataAccess.isTimerRunning());
    }


}
