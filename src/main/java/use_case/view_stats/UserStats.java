package use_case.view_stats;

/** One person's walking stats, ready to display. Distance is in metres, time in seconds. */
public record UserStats(String username, int streakDays, double totalDistanceMeters, long totalTimeSeconds) {
}
