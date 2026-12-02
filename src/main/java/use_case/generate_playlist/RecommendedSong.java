package use_case.generate_playlist;

import entity.Song;

/**
 * Immutable data transfer object pairing a recommended {@link Song} with its
 * similarity score and human-readable match explanation for display in the UI.
 */
public class RecommendedSong {

    private final Song song;
    private final double matchScore;
    private final String explanation;

    /**
     * Creates a RecommendedSong DTO.
     *
     * @param song        the recommended track
     * @param matchScore  similarity score in [0.0, 1.0]
     * @param explanation human-readable reason for the match
     */
    public RecommendedSong(Song song, double matchScore, String explanation) {
        this.song = song;
        this.matchScore = matchScore;
        this.explanation = explanation == null ? "" : explanation;
    }

    public Song getSong() {
        return song;
    }

    public double getMatchScore() {
        return matchScore;
    }

    /**
     * Returns the match score rounded to an integer percentage (0 to 100).
     *
     * @return integer match percentage
     */
    public int getMatchPercentage() {
        return (int) Math.round(matchScore * 100.0);
    }

    public String getExplanation() {
        return explanation;
    }
}