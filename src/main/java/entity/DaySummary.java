package entity;

/** The player's end-of-day snapshot shown in the transcript. */
public record DaySummary(int day, String weather, int energy, int sanity,
                         int academicSurvival, int money) {
    public static final String UNKNOWN_WEATHER = "–";

    public DaySummary {
        weather = weather == null || weather.isBlank() ? UNKNOWN_WEATHER : weather;
    }
}
