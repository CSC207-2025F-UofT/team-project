package org.example.citywatch.interface_adapter.refresh_reports;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import javax.swing.SwingUtilities;

import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.interface_adapter.refresh_reports.RefreshReportsViewModel.SourceStatus;
import org.example.citywatch.use_case.refresh_reports.RefreshReportsOutputData;
import org.example.citywatch.use_case.refresh_reports.RefreshReportsOutputData.Outcome;
import org.example.citywatch.use_case.refresh_reports.RefreshReportsOutputData.SourceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.example.citywatch.entity.IncidentSource.TORONTO_ROAD;
import static org.example.citywatch.entity.IncidentSource.TTC;
import static org.junit.jupiter.api.Assertions.*;

public class RefreshReportsPresenterTest {
    private static final Instant TIME = Instant.parse("2026-11-17T14:15:00Z");
    private static final String TIME_TEXT = "17 Nov 2026, 2:15 PM";
    private static final String TORONTO_ROAD = "TORONTO_ROAD";
    private static final String TTC = "TTC";

    private RefreshReportsViewModel viewModel;
    private RefreshReportsPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new RefreshReportsViewModel();
        presenter = new RefreshReportsPresenter(viewModel, ZoneOffset.UTC);
    }

    /**
     * Tests that refreshed sources show their update time and how many changes were recorded.
     */
    @Test
    void allRefreshedShowsUpdateTimesAndChangeCounts() throws Exception {
        present(result(TORONTO_ROAD, Outcome.REFRESHED, null, TIME, 3),
                result(TTC, Outcome.REFRESHED, null, TIME, 0));

        assertEquals(RefreshReportsPresenter.ALL_REFRESHED, viewModel.getSummary());
        SourceStatus road = viewModel.getStatus(TORONTO_ROAD).orElseThrow();
        assertTrue(road.refreshed);
        assertEquals("Road restrictions: updated " + TIME_TEXT + " (3 changes)", road.statusText);
        assertEquals("TTC: updated " + TIME_TEXT, viewModel.getStatus(TTC).orElseThrow().statusText);
    }

    /**
     * Tests that a failed source shows its reason and the time of the data it kept.
     */
    @Test
    void failedSourceShowsReasonAndRetainedTime() throws Exception {
        present(result(TORONTO_ROAD, Outcome.FAILED, "Server unavailable", TIME, 0),
                result(TTC, Outcome.REFRESHED, null, TIME, 1));

        assertEquals(RefreshReportsPresenter.SOME_FAILED, viewModel.getSummary());
        SourceStatus road = viewModel.getStatus(TORONTO_ROAD).orElseThrow();
        assertFalse(road.refreshed);
        assertEquals("Road restrictions: could not refresh (Server unavailable). "
                + "Showing data from " + TIME_TEXT + ".", road.statusText);
        assertEquals(TIME_TEXT, road.lastRetrievedText);
        assertEquals("TTC: updated " + TIME_TEXT + " (1 change)",
                viewModel.getStatus(TTC).orElseThrow().statusText);
    }

    /**
     * Tests that a source that has never been retrieved says there is no data yet.
     */
    @Test
    void sourceWithoutDataSaysNoDataYet() throws Exception {
        present(result(TORONTO_ROAD, Outcome.INCOMPLETE, "Response was cut off", null, 0),
                result(TTC, Outcome.FAILED, "Server unavailable", null, 0));

        assertEquals(RefreshReportsPresenter.ALL_FAILED, viewModel.getSummary());
        SourceStatus road = viewModel.getStatus(TORONTO_ROAD).orElseThrow();
        assertEquals("Road restrictions: could not refresh (Response was cut off). No data yet.",
                road.statusText);
        assertEquals("", road.lastRetrievedText);
    }

    //HELPERS

    /**
     * Presents the results, then waits for the queued Swing update to run.
     */
    private void present(SourceResult... results) throws Exception {
        presenter.presentRefresh(new RefreshReportsOutputData(List.of(results)));
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static SourceResult result(String source, Outcome outcome,
                                       String message, Instant time, int updates) {
        return new SourceResult(source, outcome, Optional.ofNullable(message),
                Optional.ofNullable(time), updates);
    }
}
