package org.example.citywatch.interface_adapter.refresh_reports;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.example.citywatch.use_case.refresh_reports.RefreshReportsInputBoundary;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RefreshReportsControllerTest {
    private final AtomicInteger calls = new AtomicInteger();
    private final RefreshReportsInputBoundary interactor = calls::incrementAndGet;

    /**
     * Tests that a refresh runs the interactor on the given executor.
     */
    @Test
    void runsRefreshOnTheExecutor() {
        RefreshReportsController controller = new RefreshReportsController(interactor, Runnable::run);

        assertTrue(controller.refresh());
        assertEquals(1, calls.get());
    }

    /**
     * Tests that a second refresh is ignored while the first is still running,
     * and allowed again once it finishes.
     */
    @Test
    void ignoresRefreshWhileOneIsRunning() {
        List<Runnable> queued = new ArrayList<>();
        RefreshReportsController controller = new RefreshReportsController(interactor, queued::add);

        assertTrue(controller.refresh());
        assertFalse(controller.refresh()); //first is still queued, so this is ignored
        assertEquals(1, queued.size());

        queued.get(0).run(); //finish the first refresh
        assertEquals(1, calls.get());
        assertTrue(controller.refresh());
    }
}
