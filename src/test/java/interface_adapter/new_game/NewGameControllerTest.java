package interface_adapter.new_game;

import org.junit.jupiter.api.Test;
import use_case.new_game.NewGameInputBoundary;
import use_case.new_game.NewGameInputData;

import javax.swing.SwingUtilities;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NewGameControllerTest {

    @Test
    void startingInTheBackgroundRunsTheUseCaseOffSwingsThreadThenCallsBack() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        AtomicBoolean ranOnSwingThread = new AtomicBoolean(true);
        NewGameInputBoundary interactor = (NewGameInputData input) -> {
            calls.incrementAndGet();
            ranOnSwingThread.set(SwingUtilities.isEventDispatchThread());
        };
        CountDownLatch finished = new CountDownLatch(1);
        AtomicBoolean callbackOnSwingThread = new AtomicBoolean(false);

        new NewGameController(interactor).executeInBackground(() -> {
            callbackOnSwingThread.set(SwingUtilities.isEventDispatchThread());
            finished.countDown();
        });

        assertTrue(finished.await(5, TimeUnit.SECONDS));
        assertEquals(1, calls.get());
        assertFalse(ranOnSwingThread.get());
        assertTrue(callbackOnSwingThread.get());
    }
}
