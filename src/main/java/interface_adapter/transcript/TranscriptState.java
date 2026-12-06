package interface_adapter.transcript;

import java.util.List;

public record TranscriptState(String title, String grade, List<TranscriptRow> rows,
                              List<DayTranscriptRow> dayDetails, String errorMessage) {
    public TranscriptState {
        rows = List.copyOf(rows);
        dayDetails = List.copyOf(dayDetails);
    }

    public static TranscriptState empty() {
        return new TranscriptState("Transcript", "", List.of(), List.of(), "");
    }
}
