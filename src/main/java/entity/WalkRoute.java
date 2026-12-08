package entity;

import java.util.List;

/**
 * A route as an ordered list of points, plus the facts the recommendation code needs.
 * Ids are plain strings so this entity does not depend on any database library.
 *
 * @param id the route's id
 * @param name the route's name
 * @param ownerId the id of the user who created it, or null if unknown
 * @param center the average location of the route's points
 * @param points the points in the order they were walked
 * @param durationSeconds how long the creator took to walk it
 * @param completionCount how many times users have completed it
 */
public record WalkRoute(String id, String name, String ownerId, GeoPoint center,
                        List<GeoPoint> points, double durationSeconds, int completionCount) {

    /** Makes the point list unmodifiable. */
    public WalkRoute {
        points = List.copyOf(points);
    }
}
