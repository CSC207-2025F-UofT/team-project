package interface_adapter.watchlist;

import use_case.watchlist.WatchlistOutputData;

/**
 * View-model state for a single movie entry displayed in the watchlist.
 */
public class WatchlistEntryState {
  private final int movieId;
  private final String title;
  private final int releaseYear;
  private final String director;
  private final String posterUrl;
  private double rating;
  private String reviewText;
  private String dateWatched;

  /**
   * Creates an entry state from a use-case output data entry.
   *
   * @param entry the output data entry snapshot
   */
  public WatchlistEntryState(WatchlistOutputData.Entry entry) {
    this.movieId = entry.getMovieId();
    this.title = entry.getTitle();
    this.releaseYear = entry.getReleaseYear();
    this.director = entry.getDirector();
    this.posterUrl = entry.getPosterUrl();
    this.rating = entry.getRating();
    this.reviewText = entry.getReviewText();
    this.dateWatched = entry.getDateWatched();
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

  public void setRating(double rating) {
    this.rating = rating;
  }

  public String getReviewText() {
    return reviewText;
  }

  public void setReviewText(String reviewText) {
    this.reviewText = reviewText;
  }

  public String getDateWatched() {
    return dateWatched;
  }

  public void setDateWatched(String dateWatched) {
    this.dateWatched = dateWatched;
  }
}
