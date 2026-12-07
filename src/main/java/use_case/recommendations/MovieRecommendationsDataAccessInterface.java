package use_case.recommendations;

import entity.Movie;
import java.io.IOException;
import java.util.List;

/** Gives the recommendations use case movies similar to a given movie. */
public interface MovieRecommendationsDataAccessInterface {

  /**
   * Returns movies recommended for the given movie, most relevant first.
   *
   * @param movieId the movie to get recommendations for
   * @return the recommended movies, possibly empty
   * @throws IOException if the recommendations could not be loaded
   */
  List<Movie> getRecommendationsFor(int movieId) throws IOException;
}
