package use_case.generate_playlist.scoring;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Summarizes a user's musical preferences extracted from their liked songs:
 * K-Means audio centroids, genre frequency distribution, and average release year.
 */
public class TasteProfile {

    private final List<double[]> audioCentroids;
    private final Map<String, Integer> genreCounts;
    private final double averageReleaseYear;

    /**
     * Creates an immutable TasteProfile.
     *
     * @param audioCentroids     list of normalized 9-D cluster centroids
     * @param genreCounts        map of lowercase genre name to frequency in liked songs
     * @param averageReleaseYear mean release year of liked songs (0 if unknown)
     */
    public TasteProfile(List<double[]> audioCentroids,
                        Map<String, Integer> genreCounts,
                        double averageReleaseYear) {
        final List<double[]> copy = new ArrayList<>();
        if (audioCentroids != null) {
            for (double[] centroid : audioCentroids) {
                copy.add(centroid.clone());
            }
        }
        this.audioCentroids = Collections.unmodifiableList(copy);
        this.genreCounts = genreCounts == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new HashMap<>(genreCounts));
        this.averageReleaseYear = averageReleaseYear;
    }

    public List<double[]> getAudioCentroids() {
        return audioCentroids;
    }

    public Map<String, Integer> getGenreCounts() {
        return genreCounts;
    }

    public double getAverageReleaseYear() {
        return averageReleaseYear;
    }
}