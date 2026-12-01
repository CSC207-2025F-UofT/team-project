package org.example.citywatch.use_case.bookmark_updates;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import org.example.citywatch.entity.Bookmark;
import org.example.citywatch.entity.FieldChange;
import org.example.citywatch.entity.Incident;
import org.example.citywatch.entity.IncidentKey;
import org.example.citywatch.entity.IncidentUpdate;
import org.example.citywatch.entity.UserProfile;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.ChangeRow;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.Details;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.Outcome;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesOutputData.UpdateRow;
import org.example.citywatch.use_case.gateway.CachedIncident;
import org.example.citywatch.use_case.gateway.DataAccessException;
import org.example.citywatch.use_case.gateway.IncidentCache;
import org.example.citywatch.use_case.gateway.ProfileRepository;

public class BookmarkUpdatesInteractor implements BookmarkUpdatesInputBoundary {

    private final ProfileRepository profiles;
    private final IncidentCache cache;
    private final BookmarkUpdatesOutputBoundary output;

    public BookmarkUpdatesInteractor(ProfileRepository profiles, IncidentCache cache,
                                     BookmarkUpdatesOutputBoundary output) {
        this.profiles = Objects.requireNonNull(profiles);
        this.cache = Objects.requireNonNull(cache);
        this.output = Objects.requireNonNull(output);
    }

    //INTERFACE METHODS

    @Override
    public void open(BookmarkUpdatesInputData input) {
        BookmarkUpdatesOutputData data;
        try {
            IncidentKey key = toKey(input);
            Bookmark bookmark = findBookmark(loadProfile(), key);
            data = buildOutput(Outcome.OPENED, bookmark, cache.find(key));
        } catch (IllegalArgumentException | DataAccessException e) {
            output.presentError(e.getMessage());
            return;
        }
        output.presentUpdates(data);
    }

    @Override
    public void markReviewed(BookmarkUpdatesInputData input) {
        BookmarkUpdatesOutputData data;
        try {
            IncidentKey key = toKey(input);
            if (input.reviewedUpdateId == null || input.reviewedUpdateId.isBlank()) {
                throw new IllegalArgumentException("There is no update to mark as reviewed.");
            }
            UserProfile profile = loadProfile();
            Bookmark bookmark = findBookmark(profile, key);
            Optional<CachedIncident> cached = cache.find(key);
            List<IncidentUpdate> history = cached.map(CachedIncident::getUpdates).orElse(List.of());

            int reviewed = indexOf(history, Optional.of(input.reviewedUpdateId));
            if (reviewed < 0) {
                throw new IllegalArgumentException("That update does not belong to this report.");
            }

            //only move the marker forward, so an older screen cannot make newer updates unread again
            if (reviewed > indexOf(history, bookmark.getLastReviewedUpdateId())) {
                bookmark = bookmark.markAsRead(input.reviewedUpdateId);
                Map<IncidentKey, Bookmark> bookmarks = new HashMap<>(profile.getBookmarks());
                bookmarks.put(key, bookmark);
                profiles.save(profile.withBookmarks(bookmarks));
            }

            data = buildOutput(Outcome.MARKED_REVIEWED, bookmark, cached);
        } catch (IllegalArgumentException | DataAccessException e) {
            output.presentError(e.getMessage());
            return;
        }
        //update the screen only after saving succeeds
        output.presentUpdates(data);
    }

    //HELPERS

    private UserProfile loadProfile() throws DataAccessException {
        return profiles.load().orElseGet(() -> UserProfile.empty("local"));
    }

    private static IncidentKey toKey(BookmarkUpdatesInputData input) {
        if (input == null || input.source == null) {
            throw new IllegalArgumentException("Select a bookmark to open.");
        }
        return new IncidentKey(input.source, input.sourceRecordId);
    }

    private static Bookmark findBookmark(UserProfile profile, IncidentKey key) {
        Bookmark bookmark = profile.getBookmarks().get(key);
        if (bookmark == null) {
            throw new IllegalArgumentException("This report is not bookmarked.");
        }
        return bookmark;
    }

    private static int indexOf(List<IncidentUpdate> history, Optional<String> updateId) {
        if (updateId.isEmpty()) {
            return -1;
        }
        for (int i = 0; i < history.size(); i++) {
            if (history.get(i).getId().equals(updateId.get())) {
                return i;
            }
        }
        return -1;
    }

    private static BookmarkUpdatesOutputData buildOutput(Outcome outcome, Bookmark bookmark,
                                                         Optional<CachedIncident> cached) {
        IncidentKey key = bookmark.getIncidentKey();
        List<IncidentUpdate> history = cached.map(CachedIncident::getUpdates).orElse(List.of());
        int lastReviewed = indexOf(history, bookmark.getLastReviewedUpdateId());

        List<UpdateRow> rows = new ArrayList<>();
        for (int i = history.size(); i >= 0; i--) {
            IncidentUpdate update = history.get(i);
            rows.add(new UpdateRow(update.getId(), update.getKind(),
                    update.getObservedAt(), i > lastReviewed, changeRows(update)));
        }

        Optional<Details> details = cached.map(c -> toDetails(c.getIncident()));
        boolean listed = cached.map(CachedIncident::getListed).orElse(false);
        return new BookmarkUpdatesOutputData(outcome, key.getSource(),
                key.getSourceRecordId(), details, listed, rows);
    }

    private static List<ChangeRow> changeRows(IncidentUpdate update) {
        List <String> fields = new ArrayList<>(update.getChangedFields().keySet());
        fields.sort(null);
        List<ChangeRow> rows = new ArrayList<>();
        for (String field : fields) {
            FieldChange change = update.getChangedFields().get(field);
            rows.add(new ChangeRow(field, change.getPreviousValue(), change.getNewValue()));
        }
        return rows;
    }

    private static Details toDetails(Incident incident) {
        return new Details(incident.getTitle(), incident.getDescription(),
                incident.getStreet(), incident.getCategory(),
                incident.getSeverity(), incident.getStatus(),
                incident.getSourceUrl(), incident.getReportedAt());
    }
}
