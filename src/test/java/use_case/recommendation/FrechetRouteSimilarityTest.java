package use_case.recommendation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import entity.GeoPoint;
import entity.WalkRoute;

class FrechetRouteSimilarityTest {

    private final FrechetRouteSimilarity similarity = new FrechetRouteSimilarity();

    private final WalkRoute original = route("a",
            new GeoPoint(43.660, -79.390), new GeoPoint(43.665, -79.390),
            new GeoPoint(43.665, -79.382));

    private static WalkRoute route(String id, GeoPoint... points) {
        final List<GeoPoint> list = List.of(points);
        return new WalkRoute(id, id, null, list.get(0), list, 1800, 0);
    }

    @Test
    void identicalRoutesScoreAlmostOne() {
        assertEquals(1.0, similarity.score(original, original), 1e-9);
    }

    @Test
    void samePathWithMorePointsAndOppositeDirectionScoresHigh() {
        final WalkRoute reversedDense = route("b",
                new GeoPoint(43.665, -79.382), new GeoPoint(43.665, -79.386),
                new GeoPoint(43.665, -79.390), new GeoPoint(43.662, -79.390),
                new GeoPoint(43.660, -79.390));
        assertTrue(similarity.score(original, reversedDense) > 0.9);
    }

    @Test
    void routesInDifferentPlacesScoreLow() {
        final WalkRoute faraway = route("c",
                new GeoPoint(43.700, -79.300), new GeoPoint(43.705, -79.295));
        assertTrue(similarity.score(original, faraway) < 0.4);
    }

    @Test
    void scoreIsSymmetric() {
        final WalkRoute other = route("d",
                new GeoPoint(43.661, -79.391), new GeoPoint(43.667, -79.388));
        assertEquals(similarity.score(original, other), similarity.score(other, original), 1e-9);
    }
}
