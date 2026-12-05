package use_case.watchlist;

import java.util.List;

/**
 * Output data transfer object carrying watchlist entries and a status message.
 */
public class WatchlistOutputData {

  /**
   * Immutable snapshot of a single watchlist entry for crossing the use case boundary.
   */
  public static class Entry {
    private final int movieId;
    private final String title;
    private final int releaseYear;
    private final String director;
    private final String posterUrl;
    private final double rating;
    private final String reviewText;
    private final String dateWatched;

    /**
     * Creates a watchlist entry snapshot.
     *
     * @param movieId the movie identifier
     * @param title the movie title
     * @param releaseYear the year of release
     * @param director the director's name
     * @param posterUrl the movie poster URL
     * @param rating the user's rating
     * @param reviewText the user's written review
     * @param dateWatched the formatted watch date string
     */
    public Entry(int movieId, String title, int releaseYear, String director,
        String posterUrl, double rating, String reviewText, String dateWatched) {
      this.movieId = movieId;
      this.title = title;
      this.releaseYear = releaseYear;
      this.director = director;
      this.posterUrl = posterUrl;
      this.rating = rating;
      this.reviewText = reviewText;
      this.dateWatched = dateWatched;
    }

    public int getMovieId() {
      return movieId;
    }

    public String getTitle() {
      return title;
    }

    public int getReleaseYear() {
      return releaseYear;
    }

    public String getDirector() {
      return director;
    }

    public String getPosterUrl() {
      return posterUrl;
    }

    public double getRating() {
      return rating;
    }

    public String getReviewText() {
      return reviewText;
    }

    public String getDateWatched() {
      return dateWatched;
    }
  }

  private final List<Entry> entries;
  private final String message;

  /**
   * Creates watchlist output data containing the given entries and status message.
   *
   * @param entries the watchlist entries
   * @param message the status message
   */
  public WatchlistOutputData(List<Entry> entries, String message) {
    this.entries = entries;
    this.message = message;
  }

  public List<Entry> getEntries() {
    return entries;
  }

  public String getMessage() {
    return message;
  }
}
