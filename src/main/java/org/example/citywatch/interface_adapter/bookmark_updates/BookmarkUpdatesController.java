package org.example.citywatch.interface_adapter.bookmark_updates;

import java.util.Objects;

import org.example.citywatch.entity.IncidentSource;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesInputBoundary;
import org.example.citywatch.use_case.bookmark_updates.BookmarkUpdatesInputData;

public class BookmarkUpdatesController {
    private final BookmarkUpdatesInputBoundary interactor;

    public BookmarkUpdatesController(BookmarkUpdatesInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor);
    }

    public void open(IncidentSource source, String sourceRecordId) {
        interactor.open(new BookmarkUpdatesInputData(source, sourceRecordId));
    }

    /**
     * Marks updates reviewed up to and including updateId, the newest update the view showed.
     */
    public void markReviewed(IncidentSource source, String sourceRecordId, String updateId) {
        interactor.markReviewed(new BookmarkUpdatesInputData(source, sourceRecordId, updateId));
    }
}
