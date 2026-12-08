package use_case.recommendation;

import java.util.ArrayList;
import java.util.List;

import entity.GeoPoint;

/** Geometry helpers for routes made of latitude/longitude points. */
public final class GeoMath {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private GeoMath() {
    }

    /**
     * Great-circle distance between two points.
     *
     * @param a a point
     * @param b another point
     * @return the distance in kilometres
     */
    public static double distanceKm(GeoPoint a, GeoPoint b) {
        final double dLat = Math.toRadians(b.lat() - a.lat());
        final double dLng = Math.toRadians(b.lng() - a.lng());
        final double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(a.lat())) * Math.cos(Math.toRadians(b.lat()))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(h));
    }

    /**
     * Length of the path through the points, in order.
     *
     * @param points the points
     * @return the length in kilometres
     */
    public static double lengthKm(List<GeoPoint> points) {
        double total = 0;
        for (int i = 1; i < points.size(); i++) {
            total += distanceKm(points.get(i - 1), points.get(i));
        }
        return total;
    }

    /**
     * Re-places points at an even spacing along the path, so how often the user tapped the map
     * no longer affects comparisons. Always keeps the first and last point.
     *
     * @param points the original points (at least one)
     * @param stepKm the spacing in kilometres
     * @return the resampled points
     */
    public static List<GeoPoint> resample(List<GeoPoint> points, double stepKm) {
        final List<GeoPoint> out = new ArrayList<>();
        out.add(points.get(0));
        double carry = 0;
        for (int i = 1; i < points.size(); i++) {
            final GeoPoint a = points.get(i - 1);
            final GeoPoint b = points.get(i);
            final double segment = distanceKm(a, b);
            double position = stepKm - carry;
            while (position <= segment) {
                final double t = position / segment;
                out.add(new GeoPoint(a.lat() + t * (b.lat() - a.lat()),
                        a.lng() + t * (b.lng() - a.lng())));
                position += stepKm;
            }
            carry = segment - (position - stepKm);
        }
        final GeoPoint last = points.get(points.size() - 1);
        if (distanceKm(out.get(out.size() - 1), last) > 1e-9) {
            out.add(last);
        }
        return out;
    }

    /**
     * Discrete Frechet distance: the shortest leash that lets two walkers follow the two paths
     * from start to end, each only moving forward.
     *
     * @param p the first path
     * @param q the second path
     * @return the distance in kilometres
     */
    public static double frechetKm(List<GeoPoint> p, List<GeoPoint> q) {
        final int n = p.size();
        final int m = q.size();
        final double[][] reach = new double[n][m];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < m; j++) {
                final double d = distanceKm(p.get(i), q.get(j));
                if (i == 0 && j == 0) {
                    reach[i][j] = d;
                }
                else if (i == 0) {
                    reach[i][j] = Math.max(reach[i][j - 1], d);
                }
                else if (j == 0) {
                    reach[i][j] = Math.max(reach[i - 1][j], d);
                }
                else {
                    final double best = Math.min(reach[i - 1][j],
                            Math.min(reach[i - 1][j - 1], reach[i][j - 1]));
                    reach[i][j] = Math.max(best, d);
                }
            }
        }
        return reach[n - 1][m - 1];
    }
}
