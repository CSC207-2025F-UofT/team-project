package interface_adapter.transcript;

import java.util.List;

public record PastRunsState(List<PastRunRow> runs, String errorMessage) {
    public PastRunsState { runs = List.copyOf(runs); }
    public static PastRunsState empty() { return new PastRunsState(List.of(), ""); }
}
