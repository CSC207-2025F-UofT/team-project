package interface_adapter.recommendations;

import java.util.ArrayList;
import java.util.List;

/** What the recommendations view shows: ready-to-display lines, or an error message. */
public class RecommendationsState {
  private List<String> recommendations = new ArrayList<>();
  private List<Integer> movieIds = new ArrayList<>();
  private String errorMessage;

  /**
   * Returns the lines to show, best first.
   *
   * @return the formatted recommendations
   */
  public List<String> getRecommendations() {
    return recommendations;
  }

  /**
   * Sets the lines to show.
   *
   * @param recommendations the formatted recommendations, best first
   */
  public void setRecommendations(List<String> recommendations) {
    this.recommendations = recommendations;
  }

  /**
   * Returns the TMDB id of each recommendation, in the same order as the lines.
   *
   * @return the movie ids
   */
  public List<Integer> getMovieIds() {
    return movieIds;
  }

  /**
   * Sets the TMDB id of each recommendation.
   *
   * @param movieIds the movie ids, in the same order as the lines
   */
  public void setMovieIds(List<Integer> movieIds) {
    this.movieIds = movieIds;
  }

  /**
   * Returns the error from the last request.
   *
   * @return the message, or null when the last request succeeded
   */
  public String getErrorMessage() {
    return errorMessage;
  }

  /**
   * Sets the error to show.
   *
   * @param errorMessage the message, or null to clear it
   */
  public void setErrorMessage(String errorMessage) {
    this.errorMessage = errorMessage;
  }
}
