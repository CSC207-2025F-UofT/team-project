package entity;

/**
 * Immutable value object storing normalized numerical audio features for a track.
 * Features match the 9 sonic dimensions returned by the ReccoBeats API.
 */
public class AudioFeatures {

    private static final double MIN_TEMPO = 50.0;
    private static final double MAX_TEMPO = 200.0;
    private static final double MIN_LOUDNESS = -60.0;
    private static final double MAX_LOUDNESS = 0.0;

    private final String spotifyId;
    private final double acousticness;
    private final double danceability;
    private final double energy;
    private final double instrumentalness;
    private final double liveness;
    private final double loudness;
    private final double speechiness;
    private final double tempo;
    private final double valence;

    /**
     * Creates an AudioFeatures object from raw API values.
     *
     * @param spotifyId        the Spotify track ID
     * @param acousticness     0.0 to 1.0
     * @param danceability     0.0 to 1.0
     * @param energy           0.0 to 1.0
     * @param instrumentalness 0.0 to 1.0
     * @param liveness         0.0 to 1.0
     * @param loudness         in decibels (typically -60.0 to 0.0)
     * @param speechiness      0.0 to 1.0
     * @param tempo            in beats per minute (BPM)
     * @param valence          0.0 to 1.0
     * @throws IllegalArgumentException if spotifyId is null or empty
     */
    public AudioFeatures(String spotifyId,
                         double acousticness,
                         double danceability,
                         double energy,
                         double instrumentalness,
                         double liveness,
                         double loudness,
                         double speechiness,
                         double tempo,
                         double valence) {
        if (spotifyId == null || spotifyId.trim().isEmpty()) {
            throw new IllegalArgumentException("Spotify ID cannot be empty");
        }
        this.spotifyId = spotifyId.trim();
        this.acousticness = clamp01(acousticness);
        this.danceability = clamp01(danceability);
        this.energy = clamp01(energy);
        this.instrumentalness = clamp01(instrumentalness);
        this.liveness = clamp01(liveness);
        this.loudness = loudness;
        this.speechiness = clamp01(speechiness);
        this.tempo = tempo;
        this.valence = clamp01(valence);
    }

    /**
     * Returns all 9 features scaled to [0.0, 1.0] for vector math and clustering.
     *
     * @return a 9-element normalized feature vector
     */
    public double[] toNormalizedVector() {
        return new double[] {
                acousticness,
                danceability,
                energy,
                instrumentalness,
                liveness,
                normalize(loudness, MIN_LOUDNESS, MAX_LOUDNESS),
                speechiness,
                normalize(tempo, MIN_TEMPO, MAX_TEMPO),
                valence
        };
    }

    private static double normalize(double value, double min, double max) {
        return clamp01((value - min) / (max - min));
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    public String getSpotifyId() {
        return spotifyId;
    }

    public double getAcousticness() {
        return acousticness;
    }

    public double getDanceability() {
        return danceability;
    }

    public double getEnergy() {
        return energy;
    }

    public double getInstrumentalness() {
        return instrumentalness;
    }

    public double getLiveness() {
        return liveness;
    }

    public double getLoudness() {
        return loudness;
    }

    public double getSpeechiness() {
        return speechiness;
    }

    public double getTempo() {
        return tempo;
    }

    public double getValence() {
        return valence;
    }
}