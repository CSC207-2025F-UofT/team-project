package use_case.view_stats;

import java.util.List;

/** Everything the stats page shows: your stats and each friend's (empty if you have no friends). */
public record ViewStatsResult(UserStats you, List<UserStats> friends) {
}
