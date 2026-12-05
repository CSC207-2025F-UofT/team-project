package org.example.citywatch.use_case.bookmark_updates;

import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.example.citywatch.data_access.profile.FileProfileRepository;
import org.example.citywatch.entity.Bookmark;
import org.example.citywatch.entity.FieldChange;
import org.example.citywatch.entity.IncidentUpdate;
import org.example.citywatch.entity.UserProfile;
import org.example.citywatch.test_support.InMemoryIncidentCache;
import org.example.citywatch.test_support.InMemoryProfileRepository;
import org.example.citywatch.test_support.SampleReports;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.ChangeRow;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.Outcome;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.UpdateRow;
import org.example.citywatch.use_case.gateway.DataAccessException;
import org.example.citywatch.use_case.gateway.IncidentSnapshot;
import org.example.citywatch.use_case.gateway.ProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.example.citywatch.entity.IncidentSource.TORONTO_ROAD;
import static org.example.citywatch.entity.IncidentSource.TTC;
import static org.example.citywatch.test_support.SampleReports.FIRST;
import static org.example.citywatch.test_support.SampleReports.ROAD_KEY;
import static org.example.citywatch.test_support.SampleReports.SECOND;
import static org.example.citywatch.test_support.SampleReports.TTC_KEY;
import static org.junit.jupiter.api.Assertions.*;


public class BookmarkUpdatesInteractorTest {
    private static final Instant THIRD = SECOND.plusSeconds(3600);
    private static final Instant FOURTH = THIRD.plusSeconds(3600);

    private InMemoryProfileRepository profiles;
    private InMemoryIncidentCache cache;
    private RecordingOutput output;
    private BookmarkUpdatesInteractor interactor;

    //SETUP

    @BeforeEach
    void setUp() throws Exception {
        profiles = new InMemoryProfileRepository();
        cache = new InMemoryIncidentCache();
        cache.commit(SampleReports.roadBefore(), List.of()); //baseline: "One lane closed" at FIRST
        output = new RecordingOutput();
        interactor = new BookmarkUpdatesInteractor(profiles, cache, output);
    }

    //TESTS

    /**
     * Tests that a bookmark with no recorded updates shows its details and an empty history.
     */
    @Test
    void emptyHistoryShowsDetailsAndNoUpdates() throws Exception {
        bookmark(profiles, Optional.empty());

        interactor.open(openInput());

        assertNull(output.error);
        assertEquals(Outcome.OPENED, output.data.outcome);
        assertEquals("Sample road restriction", output.data.details.orElseThrow().title);
        assertEquals(Optional.of("One lane closed"), output.data.details.orElseThrow().description);
        assertTrue(output.data.listed);
        assertTrue(output.data.updates.isEmpty());
        assertEquals(0, output.data.unreadCount);
    }

    /**
     * Tests that updates recorded after bookmarking are unread, shown newest first,
     * with each changed field's previous and new value.
     */
    @Test
    void updatesAfterTheMarkerAreUnreadNewestFirst() throws Exception {
        bookmark(profiles, Optional.empty());
        recordChange("u1", SECOND, "One lane closed", "Two lanes closed");
        recordChange("u2", THIRD, "Two lanes closed", "Road closed");

        interactor.open(openInput());

        assertEquals(List.of("u2", "u1"), ids());
        assertTrue(output.data.updates.get(0).unread);
        assertTrue(output.data.updates.get(1).unread);
        assertEquals(2, output.data.unreadCount);

        UpdateRow newest = output.data.updates.get(0);
        assertEquals(IncidentUpdate.Kind.CHANGED.name(), newest.kind);
        assertEquals(THIRD, newest.observedAt);
        ChangeRow change = newest.changes.get(0);
        assertEquals("description", change.field);
        assertEquals(Optional.of("Two lanes closed"), change.previousValue);
        assertEquals(Optional.of("Road closed"), change.newValue);
    }

    /**
     * Tests that only updates after the bookmark's last reviewed update are unread.
     */
    @Test
    void onlyUpdatesAfterLastReviewedAreUnread() throws Exception {
        recordChange("u1", SECOND, "One lane closed", "Two lanes closed");
        recordChange("u2", THIRD, "Two lanes closed", "Road closed");
        bookmark(profiles, Optional.of("u1"));

        interactor.open(openInput());

        assertEquals(List.of("u2", "u1"), ids());
        assertTrue(output.data.updates.get(0).unread);   //u2
        assertFalse(output.data.updates.get(1).unread);  //u1
        assertEquals(1, output.data.unreadCount);
    }

    /**
     * Tests that marking an update reviewed saves it as the marker and clears the unread updates.
     */
    @Test
    void markReviewedSavesMarkerAndClearsUnread() throws Exception {
        bookmark(profiles, Optional.empty());
        recordChange("u1", SECOND, "One lane closed", "Two lanes closed");
        recordChange("u2", THIRD, "Two lanes closed", "Road closed");

        interactor.markReviewed(reviewInput("u2"));

        assertNull(output.error);
        assertEquals(Outcome.MARKED_REVIEWED, output.data.outcome);
        assertEquals(0, output.data.unreadCount);
        assertEquals(Optional.of("u2"), savedMarker(profiles));
    }

    /**
     * Tests that the review marker is still there after an app restart,
     * using a real profile file and a brand-new repository and interactor.
     */
    @Test
    void reviewMarkerSurvivesRestart(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("profile.properties");
        FileProfileRepository beforeRestart = new FileProfileRepository(file);
        bookmark(beforeRestart, Optional.empty());
        recordChange("u1", SECOND, "One lane closed", "Two lanes closed");

        new BookmarkUpdatesInteractor(beforeRestart, cache, output).markReviewed(reviewInput("u1"));

        FileProfileRepository afterRestart = new FileProfileRepository(file);
        new BookmarkUpdatesInteractor(afterRestart, cache, output).open(openInput());

        assertNull(output.error);
        assertEquals(List.of("u1"), ids());
        assertEquals(0, output.data.unreadCount);
        assertEquals(Optional.of("u1"), savedMarker(afterRestart));
    }

    /**
     * Tests that an update recorded by a refresh after the user opened the bookmark stays unread
     * when the user marks what they saw as reviewed.
     */
    @Test
    void updateArrivingAfterOpeningStaysUnread() throws Exception {
        bookmark(profiles, Optional.empty());
        recordChange("u1", SECOND, "One lane closed", "Two lanes closed");
        interactor.open(openInput());                      //user sees u1

        recordChange("u2", THIRD, "Two lanes closed", "Road closed"); //refresh while screen is open
        interactor.markReviewed(reviewInput("u1"));       //view sends the newest update it showed

        assertEquals(Optional.of("u1"), savedMarker(profiles));
        assertEquals(List.of("u2", "u1"), ids());
        assertTrue(output.data.updates.get(0).unread);    //u2 is still unread
        assertEquals(1, output.data.unreadCount);
    }

    /**
     * Tests that marking an older update reviewed does not move the marker backwards.
     */
    @Test
    void olderUpdateDoesNotMoveMarkerBack() throws Exception {
        recordChange("u1", SECOND, "One lane closed", "Two lanes closed");
        recordChange("u2", THIRD, "Two lanes closed", "Road closed");
        bookmark(profiles, Optional.of("u2"));

        interactor.markReviewed(reviewInput("u1"));

        assertNull(output.error);
        assertEquals(Optional.of("u2"), savedMarker(profiles));
        assertEquals(0, output.data.unreadCount);
    }

    /**
     * Tests that a report missing from a later complete response keeps its last known details,
     * is shown as no longer listed, and records the NO_LONGER_LISTED update.
     */
    @Test
    void disappearedReportKeepsDetailsAndIsUnlisted() throws Exception {
        bookmark(profiles, Optional.empty());
        cache.commit(new IncidentSnapshot(TORONTO_ROAD, FOURTH, List.of()),
                List.of(new IncidentUpdate("gone", ROAD_KEY, FOURTH,
                        IncidentUpdate.Kind.NO_LONGER_LISTED, Map.of())));

        interactor.open(openInput());

        assertNull(output.error);
        assertFalse(output.data.listed);
        assertEquals("Sample road restriction", output.data.details.orElseThrow().title);
        assertEquals(List.of("gone"), ids());
        assertEquals(IncidentUpdate.Kind.NO_LONGER_LISTED.name(), output.data.updates.get(0).kind);
    }

    /**
     * Tests that a bookmark whose report the cache has never stored opens without an error.
     */
    @Test
    void reportMissingFromCacheHasNoDetails() throws Exception {
        profiles.save(UserProfile.empty("local").withBookmarks(
                Map.of(TTC_KEY, new Bookmark(TTC_KEY, FIRST, Optional.empty()))));

        interactor.open(new BookmarkUpdatesInputData(TTC.name(), "123"));

        assertNull(output.error);
        assertTrue(output.data.details.isEmpty());
        assertFalse(output.data.listed);
        assertTrue(output.data.updates.isEmpty());
    }

    @Test
    void openingAReportThatIsNotBookmarkedShowsError() {
        interactor.open(openInput());

        assertEquals("This report is not bookmarked.", output.error);
        assertNull(output.data);
    }

    @Test
    void unknownUpdateIdShowsErrorAndSavesNothing() throws Exception {
        bookmark(profiles, Optional.empty());
        recordChange("u1", SECOND, "One lane closed", "Two lanes closed");

        interactor.markReviewed(reviewInput("not-an-update"));

        assertEquals("That update does not belong to this report.", output.error);
        assertEquals(Optional.empty(), savedMarker(profiles));
    }

    @Test
    void failedSaveShowsErrorAndKeepsOldMarker() throws Exception {
        bookmark(profiles, Optional.empty());
        recordChange("u1", SECOND, "One lane closed", "Two lanes closed");
        profiles.setFailOnSave(true);

        interactor.markReviewed(reviewInput("u1"));

        assertEquals("Could not save. Please retry.", output.error);
        assertNull(output.data);
        assertEquals(Optional.empty(), savedMarker(profiles));
    }

    /**
     * Tests that an unknown source shows an error instead of crashing.
     */
    @Test
    void unknownSourceShowsError() {
        interactor.open(new BookmarkUpdatesInputData("BUS", "123"));

        assertEquals("Unknown report source: BUS", output.error);
        assertNull(output.data);
    }

    //HELPERS

    private static BookmarkUpdatesInputData openInput() {
        return new BookmarkUpdatesInputData(TORONTO_ROAD.name(), "123");
    }

    private static BookmarkUpdatesInputData reviewInput(String updateId) {
        return new BookmarkUpdatesInputData(TORONTO_ROAD.name(), "123", updateId);
    }

    /**
     * Saves a profile with one road bookmark and the given last reviewed update.
     */
    private static void bookmark(ProfileRepository repository, Optional<String> lastReviewed)
            throws DataAccessException {
        repository.save(UserProfile.empty("local").withBookmarks(
                Map.of(ROAD_KEY, new Bookmark(ROAD_KEY, FIRST, lastReviewed))));
    }

    /**
     * Commits a road snapshot whose description changed, with its CHANGED update,
     * the same way a refresh would.
     */
    private void recordChange(String id, Instant at, String from, String to) throws DataAccessException {
        cache.commit(new IncidentSnapshot(TORONTO_ROAD, at, List.of(SampleReports.road(to))),
                List.of(new IncidentUpdate(id, ROAD_KEY, at, IncidentUpdate.Kind.CHANGED,
                        Map.of("description", new FieldChange(Optional.of(from), Optional.of(to))))));
    }

    private static Optional<String> savedMarker(ProfileRepository repository) throws DataAccessException {
        return repository.load().orElseThrow().getBookmarks().get(ROAD_KEY).getLastReviewedUpdateId();
    }

    private List<String> ids() {
        List<String> ids = new ArrayList<>();
        for (UpdateRow row : output.data.updates) {
            ids.add(row.id);
        }
        return ids;
    }

    /**
     * Fake Presenter for testing.
     * Records what the interactor presents.
     */
    private static final class RecordingOutput implements BookmarkUpdatesOutputBoundary {
        BookmarkUpdatesOutputData data;
        String error;

        @Override
        public void presentUpdates(BookmarkUpdatesOutputData data) {
            this.data = data;
        }

        @Override
        public void presentError(String message) {
            this.error = message;
        }
    }
}
