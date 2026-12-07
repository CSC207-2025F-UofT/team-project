package interface_adapter.transcript;

/** Plain display data for one transcript table row. */
public record TranscriptRow(String day, String weather, String energy, String sanity,
                            String academic, String money, String whatHappened) { }
