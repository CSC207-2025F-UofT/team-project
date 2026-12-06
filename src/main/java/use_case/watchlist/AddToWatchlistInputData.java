package use_case.watchlist;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Input data for adding a watched movie review entry to the user's watchlist. */
public class AddToWatchlistInputData {
  private final int movieId;
  private final String title;
  private final int releaseYear;
  private final Set<String> genres;
  private final String director;
  private final String overview;
  private final String posterUrl;
  private final int runtimeMinutes;
  private final double rating;
  private final String reviewText;
  private final String dateWatched;

  /**
   * Creates input data for adding a movie entry to the watchlist.
   *
   * @param movieId the TMDB movie identifier
   * @param title the movie title
   * @param releaseYear the release year, or 0 if unknown
   * @param genres the movie's genre names
   * @param director the director's name
   * @param overview the movie synopsis
   * @param posterUrl the full poster image URL
   * @param runtimeMinutes the runtime in minutes
   * @param rating the user's rating between 0.0 and 5.0
   * @param reviewText optional user review text
   * @param dateWatched the date watched in YYYY-MM-DD format
   */
  public AddToWatchlistInputData(
      int movieId,
      String title,
      int releaseYear,
      Collection<String> genres,
      String director,
      String overview,
      String posterUrl,
      int runtimeMinutes,
      double rating,
      String reviewText,
      String dateWatched) {
    this.movieId = movieId;
    this.title = title == null ? "" : title.trim();
    this.releaseYear = releaseYear;
    final Set<String> cleanedGenres = new LinkedHashSet<>();
    if (genres != null) {
      for (String genre : genres) {
        if (genre != null && !genre.isBlank()) {
          cleanedGenres.add(genre.trim());
        }
      }
    }
    this.genres = Collections.unmodifiableSet(cleanedGenres);
    this.director = director == null ? "" : director.trim();
    this.overview = overview == null ? "" : overview.trim();
    this.posterUrl = posterUrl == null ? "" : posterUrl.trim();
    this.runtimeMinutes = Math.max(0, runtimeMinutes);
    this.rating = rating;
    this.reviewText = reviewText == null ? "" : reviewText.trim();
    this.dateWatched = dateWatched == null ? "" : dateWatched.trim();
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

  public Set<String> getGenres() {
    return genres;
  }

  public String getDirector() {
    return director;
  }

  public String getOverview() {
    return overview;
  }

  public String getPosterUrl() {
    return posterUrl;
  }

  public int getRuntimeMinutes() {
    return runtimeMinutes;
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
