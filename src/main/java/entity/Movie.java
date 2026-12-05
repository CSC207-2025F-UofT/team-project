package entity;

import java.util.Set;

/**
 * Represents a movie with metadata fetched from TMDB or stored in the user's diary.
 */
public class Movie {
  private final int movieID;
  private final String title;
  private final int releaseYear;
  private final Set<String> genres;
  private final String director;
  private final String overview;
  private final String posterURL;
  private final int runtimeMinutes;

  /**
   * Creates a movie with an unknown runtime (defaults to 0 minutes).
   *
   * @param movieId the unique TMDB movie identifier
   * @param title the movie title
   * @param releaseYear the year the movie was released
   * @param genres the set of genre names
   * @param director the director's name
   * @param overview a short synopsis of the movie
   * @param posterUrl the URL of the movie poster image
   */
  public Movie(int movieId, String title, int releaseYear, Set<String> genres, String director,
      String overview, String posterUrl) {
    this(movieId, title, releaseYear, genres, director, overview, posterUrl, 0);
  }

  /**
   * Creates a movie with all metadata fields including runtime.
   *
   * @param movieId the unique TMDB movie identifier
   * @param title the movie title
   * @param releaseYear the year the movie was released
   * @param genres the set of genre names
   * @param director the director's name
   * @param overview a short synopsis of the movie
   * @param posterUrl the URL of the movie poster image
   * @param runtimeMinutes the movie runtime in minutes
   */
  public Movie(int movieId, String title, int releaseYear, Set<String> genres, String director,
      String overview, String posterUrl, int runtimeMinutes) {
    this.movieID = movieId;
    this.title = title;
    this.releaseYear = releaseYear;
    this.genres = genres;
    this.director = director;
    this.overview = overview;
    this.posterURL = posterUrl;
    this.runtimeMinutes = runtimeMinutes;
  }

  public int getRuntimeMinutes() {
    return runtimeMinutes;
  }

  public int getMovieID() {
    return movieID;
  }

  public int getReleaseYear() {
    return releaseYear;
  }

  public String getDirector() {
    return director;
  }

  public String getOverview() {
    return overview;
  }

  public String getPosterURL() {
    return posterURL;
  }

  public String getTitle() {
    return title;
  }

  public Set<String> getGenres() {
    return genres;
  }
}
