package data_access;

import entity.Movie;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import use_case.recommendations.MovieRecommendationsDataAccessInterface;

/** Proxy that remembers each movie's recommendations so TMDB is asked only once per movie. */
public class CachedRecommendationsDataAccessObject
    implements MovieRecommendationsDataAccessInterface {
  private final MovieRecommendationsDataAccessInterface source;
  private final Map<Integer, List<Movie>> cache = new ConcurrentHashMap<>();

  /**
   * Creates a cache in front of another source of recommendations.
   *
   * @param source where recommendations come from the first time, e.g. TMDB
   */
  public CachedRecommendationsDataAccessObject(MovieRecommendationsDataAccessInterface source) {
    this.source = source;
  }

  /** Failed requests are not cached, so the next call tries again. */
  @Override
  public List<Movie> getRecommendationsFor(int movieId) throws IOException {
    final List<Movie> cached = cache.get(movieId);
    if (cached != null) {
      return cached;
    }
    final List<Movie> recommendations = List.copyOf(source.getRecommendationsFor(movieId));
    cache.put(movieId, recommendations);
    return recommendations;
  }
}
