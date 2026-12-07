package interface_adapter.transcript;

import java.util.UUID;

/** Plain display data for one archived run. */
public record PastRunRow(UUID runId, String result, String days, String academic, String grade) { }
