package org.example.citywatch.use_case.bookmark_updates;

public interface BookmarkUpdatesInputBoundary {
    void open(BookmarkUpdatesInputBoundary input);
    void markReviewed(BookmarkUpdatesInputData input);
}
