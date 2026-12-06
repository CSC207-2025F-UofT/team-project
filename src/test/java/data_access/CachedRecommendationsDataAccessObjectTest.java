package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import entity.Movie;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import use_case.recommendations.MovieRecommendationsDataAccessInterface;

class CachedRecommendationsDataAccessObjectTest {

  /** Fake TMDB that counts requests and can be told to fail the next one. */
  private static class CountingRecommendations implements MovieRecommendationsDataAccessInterface {
    private final List<Integer> requested = new ArrayList<>();
    private boolean failNext;

    @Override
    public List<Movie> getRecommendationsFor(int movieId) throws IOException {
      requested.add(movieId);
      if (failNext) {
        failNext = false;
        throw new IOException("TMDB is down");
      }
      return List.of(movie(movieId * 10), movie(movieId * 10 + 1));
    }
  }

  private static Movie movie(int id) {
    return new Movie(id, "Movie " + id, 2000, Set.of(), "", "", "");
  }

  private static List<Integer> ids(List<Movie> movies) {
    final List<Integer> ids = new ArrayList<>();
    for (Movie movie : movies) {
      ids.add(movie.getMovieID());
    }
    return ids;
  }

  @Test
  void sameMovieIsOnlyFetchedOnce() throws IOException {
    final CountingRecommendations tmdb = new CountingRecommendations();
    final CachedRecommendationsDataAccessObject cache =
        new CachedRecommendationsDataAccessObject(tmdb);

    final List<Movie> first = cache.getRecommendationsFor(1);
    final List<Movie> second = cache.getRecommendationsFor(1);

    assertEquals(List.of(1), tmdb.requested);
    assertEquals(List.of(10, 11), ids(first));
    assertEquals(ids(first), ids(second));
  }

  @Test
  void differentMoviesAreFetchedSeparately() throws IOException {
    final CountingRecommendations tmdb = new CountingRecommendations();
    final CachedRecommendationsDataAccessObject cache =
        new CachedRecommendationsDataAccessObject(tmdb);

    cache.getRecommendationsFor(1);
    cache.getRecommendationsFor(2);
    cache.getRecommendationsFor(1);

    assertEquals(List.of(1, 2), tmdb.requested);
    assertEquals(List.of(20, 21), ids(cache.getRecommendationsFor(2)));
  }

  @Test
  void failedRequestIsTriedAgainNextTime() throws IOException {
    final CountingRecommendations tmdb = new CountingRecommendations();
    tmdb.failNext = true;
    final CachedRecommendationsDataAccessObject cache =
        new CachedRecommendationsDataAccessObject(tmdb);

    assertThrows(IOException.class, () -> cache.getRecommendationsFor(1));
    final List<Movie> retried = cache.getRecommendationsFor(1);

    assertEquals(List.of(1, 1), tmdb.requested);
    assertEquals(List.of(10, 11), ids(retried));
  }
}
