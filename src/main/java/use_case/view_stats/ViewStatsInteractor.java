package use_case.view_stats;

import entity.GeolocationPoint;
import entity.Route;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * The stats rules, worked out from each user's saved (completed) routes:
 * - streak: 1 for everyone for now (real streaks come later)
 * - distance: the sum of each route's runDuration, which the team currently stores as metres
 * - time: for each route, from its first recorded point to its last
 */
public class ViewStatsInteractor {
    private static final int BASE_STREAK_DAYS = 1;

    private final ViewStatsDataAccessInterface dataAccess;

    public ViewStatsInteractor(ViewStatsDataAccessInterface dataAccess) {
        this.dataAccess = dataAccess;
    }

    public ViewStatsResult execute(String username) {
        List<UserStats> friends = new ArrayList<>();
        for (String friend : dataAccess.getFriendUsernames(username)) {
            friends.add(statsFor(friend));
        }
        return new ViewStatsResult(statsFor(username), friends);
    }

    private UserStats statsFor(String username) {
        double totalDistanceMeters = 0;
        long totalTimeSeconds = 0;
        for (Route route : dataAccess.getSavedRoutes(username)) {
            totalDistanceMeters += route.getRunDuration(); // runDuration holds the distance in metres for now
            totalTimeSeconds += timeWalkedSeconds(route);
        }
        return new UserStats(username, BASE_STREAK_DAYS, totalDistanceMeters, totalTimeSeconds);
    }

    /** Seconds between the route's earliest and latest timestamps; 0 if there aren't two to compare. */
    private static long timeWalkedSeconds(Route route) {
        List<Instant> times = route.getGeolocationPoints().stream()
                .map(GeolocationPoint::getTimestamp)
                .filter(Objects::nonNull)
                .sorted()
                .toList();
        if (times.size() < 2) {
            return 0;
        }
        return Duration.between(times.get(0), times.get(times.size() - 1)).getSeconds();
    }
}
