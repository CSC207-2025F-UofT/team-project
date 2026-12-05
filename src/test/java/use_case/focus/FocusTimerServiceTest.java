package use_case.focus;
import entity.FocusSession;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class FocusTimerServiceTest {
    private FocusTimerService service;
    private final AtomicLong clock = new AtomicLong();

    @BeforeEach
    void setUp() {
        service = new FocusTimerService(clock::get);
    }

    private void advanceOneSecond() {
        clock.addAndGet(TimeUnit.SECONDS.toNanos(1));
        service.tick();
    }

    @Test
    void delayedRefreshUsesElapsedTimeAndCompletesOnce() {
        service.setDuration(1);
        service.start();
        clock.addAndGet(TimeUnit.SECONDS.toNanos(12));
        service.tick();
        assertEquals(48, service.getRemainingSeconds());
        clock.addAndGet(TimeUnit.SECONDS.toNanos(55));
        service.tick();
        service.tick();
        assertEquals(TimerState.COMPLETED, service.getState());
        assertEquals(1, service.getSessions().size());
    }

    @Test
    void testDefaultState() {
        assertEquals(1500, service.getDurationSeconds());
        assertEquals(1500, service.getRemainingSeconds());
        assertEquals(TimerState.READY, service.getState());
        assertTrue(service.getSessions().isEmpty());
    }

    @Test
    void testSetDuration() {
        service.setDuration(10);

        assertEquals(600, service.getDurationSeconds());
        assertEquals(600, service.getRemainingSeconds());
        assertEquals(TimerState.READY, service.getState());
    }

    @Test
    void testStart() {
        service.start();

        assertEquals(TimerState.RUNNING, service.getState());
        assertEquals(1500, service.getRemainingSeconds());
    }

    @Test
    void testTick() {
        service.start();
        advanceOneSecond();

        assertEquals(1499, service.getRemainingSeconds());
    }

    @Test
    void testPause() {
        service.start();
        advanceOneSecond();
        service.pause();

        assertEquals(TimerState.PAUSED, service.getState());
        assertEquals(1499, service.getRemainingSeconds());
    }

    @Test
    void testResume() {
        service.start();
        advanceOneSecond();
        service.pause();
        service.resume();

        assertEquals(TimerState.RUNNING, service.getState());
        assertEquals(1499, service.getRemainingSeconds());

        advanceOneSecond();

        assertEquals(1498, service.getRemainingSeconds());
    }

    @Test
    void testReset() {
        service.setDuration(10);
        service.start();
        advanceOneSecond();
        service.reset();

        assertEquals(TimerState.READY, service.getState());
        assertEquals(600, service.getRemainingSeconds());
    }

    @Test
    void testTickWhenReady() {
        advanceOneSecond();

        assertEquals(1500, service.getRemainingSeconds());
        assertEquals(TimerState.READY, service.getState());
    }

    @Test
    void testTickWhenPaused() {
        service.start();
        advanceOneSecond();
        service.pause();
        advanceOneSecond();

        assertEquals(1499, service.getRemainingSeconds());
        assertEquals(TimerState.PAUSED, service.getState());
    }

    @Test
    void testCompleteSession() {
        service.setDuration(1);
        service.start();

        for (int i = 0; i < 60; i++) {
            advanceOneSecond();
        }

        assertEquals(0, service.getRemainingSeconds());
        assertEquals(TimerState.COMPLETED, service.getState());
        assertEquals(1, service.getSessions().size());

        FocusSession session = service.getSessions().get(0);

        assertEquals(60, session.getDurationSeconds());
        assertNotNull(session.getId());
        assertNotNull(session.getCompletedAt());
    }

    @Test
    void testRestartAfterCompletion() {
        service.setDuration(1);
        service.start();

        for (int i = 0; i < 60; i++) {
            advanceOneSecond();
        }

        service.start();

        assertEquals(TimerState.RUNNING, service.getState());
        assertEquals(60, service.getRemainingSeconds());
        assertEquals(1, service.getSessions().size());
    }

    @Test
    void testInvalidDuration() {
        assertThrows(IllegalArgumentException.class,
                () -> service.setDuration(0));

        assertThrows(IllegalArgumentException.class,
                () -> service.setDuration(-1));

        assertThrows(IllegalArgumentException.class,
                () -> service.setDuration(1441));
    }

    @Test
    void testSetDurationWhileRunning() {
        service.start();

        assertThrows(IllegalStateException.class,
                () -> service.setDuration(10));
    }

    @Test
    void testSetDurationWhilePaused() {
        service.start();
        service.pause();

        assertThrows(IllegalStateException.class,
                () -> service.setDuration(10));
    }

    @Test
    void testTickAfterCompletion() {
        service.setDuration(1);
        service.start();

        for (int i = 0; i < 60; i++) {
            advanceOneSecond();
        }

        advanceOneSecond();

        assertEquals(0, service.getRemainingSeconds());
        assertEquals(TimerState.COMPLETED, service.getState());
        assertEquals(1, service.getSessions().size());
    }

    @Test
    void testResetDoesNotSaveSession() {
        service.start();
        advanceOneSecond();
        service.reset();

        assertTrue(service.getSessions().isEmpty());
        assertEquals(TimerState.READY, service.getState());
    }
}
