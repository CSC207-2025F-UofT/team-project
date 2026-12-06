package data_access;

import entity.Movie;
import java.io.IOException;
import java.util.List;
import use_case.explore.ExploreDataAccessInterface;

/** Searches for movies through TMDB using MovieService. */
public class TmdbExploreDataAccessObject implements ExploreDataAccessInterface {
  private MovieService movieService;

  @Override
  public List<Movie> searchMovies(String query) throws IOException {
    try {
      return getMovieService().searchMovies(query);
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new IOException("The TMDB request was interrupted.", exception);
    } catch (IllegalStateException | IllegalArgumentException exception) {
      throw new IOException(exception.getMessage(), exception);
    }
  }

  /** Created on first use, so a missing token is reported by the view, not at startup. */
  private MovieService getMovieService() {
    if (movieService == null) {
      movieService = new MovieService();
    }
    return movieService;
  }
}
