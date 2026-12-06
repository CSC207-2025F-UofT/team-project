package use_case.recommendation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import entity.GeoPoint;
import entity.WalkRoute;

/**
 * Scores routes by shape: both routes are resampled to even spacing, then compared with the
 * discrete Frechet distance (trying both directions), and blended with a length ratio.
 */
public class FrechetRouteSimilarity implements RouteSimilarityStrategy {

    private static final double DEFAULT_STEP_KM = 0.05;
    private static final double DEFAULT_SCALE_KM = 0.5;
    private static final double SHAPE_WEIGHT = 0.7;
    private static final double LENGTH_WEIGHT = 0.3;

    private final double stepKm;
    private final double scaleKm;

    /** Creates the strategy with default settings: 50 m spacing, 500 m scale. */
    public FrechetRouteSimilarity() {
        this(DEFAULT_STEP_KM, DEFAULT_SCALE_KM);
    }

    /**
     * Creates the strategy with custom settings.
     *
     * @param stepKm the resampling spacing in kilometres
     * @param scaleKm the Frechet distance at which the shape score drops to 0.5
     */
    public FrechetRouteSimilarity(double stepKm, double scaleKm) {
        this.stepKm = stepKm;
        this.scaleKm = scaleKm;
    }

    @Override
    public double score(WalkRoute first, WalkRoute second) {
        final List<GeoPoint> a = GeoMath.resample(first.points(), stepKm);
        final List<GeoPoint> b = GeoMath.resample(second.points(), stepKm);
        final List<GeoPoint> reversed = new ArrayList<>(b);
        Collections.reverse(reversed);

        final double distance = Math.min(GeoMath.frechetKm(a, b), GeoMath.frechetKm(a, reversed));
        final double shape = 1.0 / (1.0 + distance / scaleKm);

        final double lengthA = GeoMath.lengthKm(first.points());
        final double lengthB = GeoMath.lengthKm(second.points());
        final double longer = Math.max(lengthA, lengthB);
        final double lengthRatio = longer == 0 ? 1.0 : Math.min(lengthA, lengthB) / longer;

        return SHAPE_WEIGHT * shape + LENGTH_WEIGHT * lengthRatio;
    }
}
