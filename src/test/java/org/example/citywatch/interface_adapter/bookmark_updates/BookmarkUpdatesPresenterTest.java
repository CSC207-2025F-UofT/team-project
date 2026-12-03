package org.example.citywatch.interface_adapter.bookmark_updates;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import javax.swing.SwingUtilities;

import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.entity.IncidentUpdate;
import org.example.citywatch.interface_adapter.bookmark_updates.BookmarkUpdatesViewModel.Report;
import org.example.citywatch.interface_adapter.bookmark_updates.BookmarkUpdatesViewModel.UpdateItem;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.ChangeRow;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.Details;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.Outcome;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.UpdateRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BookmarkUpdatesPresenterTest {
    private static final Instant TIME = Instant.parse("2026-11-17T14:15:00Z");
    private static final String TIME_TEXT = "17 Nov 2026, 2:15 PM";

    private BookmarkUpdatesViewModel viewModel;
    private BookmarkUpdatesPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new BookmarkUpdatesViewModel();
        presenter = new BookmarkUpdatesPresenter(viewModel, ZoneOffset.UTC);
    }

    /**
     * Tests that unread updates are counted, labelled, and show their field changes,
     * and that the newest update is what "Mark as reviewed" would send.
     */
    @Test
    void unreadUpdatesAreLabelledWithTheirChanges() throws Exception {
        UpdateRow changed = new UpdateRow("u2", IncidentUpdate.Kind.CHANGED, TIME, true,
                List.of(new ChangeRow("description", Optional.of("Two lanes closed"),
                        Optional.of("Road closed"))));
        UpdateRow relisted = new UpdateRow("u1", IncidentUpdate.Kind.RELISTED, TIME, true, List.of());

        present(Outcome.OPENED, Optional.of(details()), true, List.of(changed, relisted));

        Report report = viewModel.getReport().orElseThrow();
        assertEquals("2 unread updates.", report.summaryText);
        assertTrue(report.hasUnread);
        assertEquals(Optional.of("u2"), report.newestUpdateId);

        UpdateItem first = report.updates.get(0);
        assertTrue(first.unread);
        assertEquals("Changed", first.kindText);
        assertEquals(TIME_TEXT, first.observedAtText);
        assertEquals(List.of("Description: Two lanes closed → Road closed"), first.changeLines);
        assertEquals("Listed again", report.updates.get(1).kindText);
    }

    /**
     * Tests that an empty history says so, has nothing to review,
     * and shows only the details the source supplied.
     */
    @Test
    void emptyHistoryShowsDetailsAndNoUpdatesMessage() throws Exception {
        present(Outcome.OPENED, Optional.of(details()), true, List.of());

        Report report = viewModel.getReport().orElseThrow();
        assertEquals("Sample road restriction", report.title);
        assertEquals("", report.listingText);
        assertEquals(BookmarkUpdatesPresenter.NO_UPDATES, report.summaryText);
        assertFalse(report.hasUnread);
        assertTrue(report.newestUpdateId.isEmpty());
        assertEquals(List.of("Description: One lane closed", "Street: Sample street",
                "Reported: " + TIME_TEXT), report.detailLines);
    }

    /**
     * Tests that a report its source no longer lists is labelled, and that a missing
     * previous value shows as "(none)".
     */
    @Test
    void unlistedReportIsLabelled() throws Exception {
        UpdateRow added = new UpdateRow("u1", IncidentUpdate.Kind.CHANGED, TIME, false,
                List.of(new ChangeRow("status", Optional.empty(), Optional.of("Closed"))));

        present(Outcome.OPENED, Optional.of(details()), false, List.of(added));

        Report report = viewModel.getReport().orElseThrow();
        assertEquals(BookmarkUpdatesPresenter.NO_LONGER_LISTED, report.listingText);
        assertEquals(BookmarkUpdatesPresenter.NO_UNREAD, report.summaryText);
        assertEquals(List.of("Status: (none) → Closed"), report.updates.get(0).changeLines);
    }

    /**
     * Tests that a report the cache has never stored gets a fallback title and label.
     */
    @Test
    void reportWithoutDetailsUsesFallbackTitle() throws Exception {
        present(Outcome.OPENED, Optional.empty(), false, List.of());

        Report report = viewModel.getReport().orElseThrow();
        assertEquals("Road restriction report 123", report.title);
        assertEquals(BookmarkUpdatesPresenter.DETAILS_UNAVAILABLE, report.listingText);
        assertTrue(report.detailLines.isEmpty());
    }

    @Test
    void markedReviewedShowsConfirmation() throws Exception {
        UpdateRow read = new UpdateRow("u1", IncidentUpdate.Kind.CHANGED, TIME, false,
                List.of(new ChangeRow("description", Optional.of("a"), Optional.of("b"))));

        present(Outcome.MARKED_REVIEWED, Optional.of(details()), true, List.of(read));

        assertEquals(BookmarkUpdatesPresenter.MARKED_REVIEWED, viewModel.getReport().orElseThrow().message);
    }

    @Test
    void errorIsShown() throws Exception {
        presenter.presentError("This report is not bookmarked.");
        SwingUtilities.invokeAndWait(() -> { });

        assertEquals("This report is not bookmarked.", viewModel.getError());
        assertTrue(viewModel.getReport().isEmpty());
    }

    //HELPERS

    /**
     * Presents the data, then waits for the queued Swing update to run.
     */
    private void present(Outcome outcome, Optional<Details> details, boolean listed,
                         List<UpdateRow> updates) throws Exception {
        presenter.presentUpdates(new BookmarkUpdatesOutputData(outcome, IncidentSource.TORONTO_ROAD,
                "123", details, listed, updates));
        SwingUtilities.invokeAndWait(() -> { });
    }

    /**
     * Details with a description, street and reported time; the other fields are missing.
     */
    private static Details details() {
        return new Details("Sample road restriction", Optional.of("One lane closed"),
                Optional.of("Sample street"), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.of(TIME));
    }
}