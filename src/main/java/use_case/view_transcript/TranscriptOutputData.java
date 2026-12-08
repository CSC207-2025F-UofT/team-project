package use_case.view_transcript;

import java.util.List;

import entity.DaySummary;
import entity.EventRecord;
import entity.RunSummary;

public record TranscriptOutputData(RunSummary summary, List<DaySummary> daySummaries,
                                  List<EventRecord> events) {
    public TranscriptOutputData {
        daySummaries = List.copyOf(daySummaries);
        events = List.copyOf(events);
    }
}
