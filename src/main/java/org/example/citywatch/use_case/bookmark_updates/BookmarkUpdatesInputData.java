package org.example.citywatch.use_case.bookmark_updates;

import org.example.citywatch.entity.IncidentSource;

public class BookmarkUpdatesInputData {
    public final IncidentSource source;
    public final String sourceRecordId;
    public final String reviewedUpdateId;

    public BookmarkUpdatesInputData(IncidentSource source, String sourceRecordId) {
        this(source, sourceRecordId, null);
    }

    public BookmarkUpdatesInputData(IncidentSource source, String sourceRecordId, String reviewUpdateId) {
        this.source = source;
        this.sourceRecordId = sourceRecordId;
        this.reviewedUpdateId = reviewUpdateId;
    }
}
