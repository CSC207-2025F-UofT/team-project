package interface_adapter.transcript;

import java.util.List;

/** Plain display data for the detailed transcript page for one day. */
public record DayTranscriptRow(String day, String weather, String energy, String sanity,
                               String academic, String money, List<String> events) {
    public DayTranscriptRow {
        events = List.copyOf(events);
    }
}
