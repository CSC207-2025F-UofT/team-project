package use_case.recommendations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Movie;
import entity.Review;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RecommendationsInteractorTest {

  /** Fake TMDB: returns a fixed list per seed movie id and remembers which ids were asked for. */
  private static class FakeRecommendations implements MovieRecommendationsDataAccessInterface {
    private final Map<Integer, List<Movie>> bySeed = new HashMap<>();
    private final List<Integer> requested = new ArrayList<>();

    FakeRecommendations add(int seedId, Movie... movies) {
      bySeed.put(seedId, List.of(movies));
      return this;
    }

    @Override
    public List<Movie> getRecommendationsFor(int movieId) {
      requested.add(movieId);
      return bySeed.getOrDefault(movieId, List.of());
    }
  }

  /** Fake presenter: records whichever view the interactor prepared. */
  private static class RecordingPresenter implements RecommendationsOutputBoundary {
    private RecommendationsOutputData success;
    private String error;

    @Override
    public void prepareSuccessView(RecommendationsOutputData outputData) {
      success = outputData;
    }

    @Override
    public void prepareFailView(String errorMessage) {
      error = errorMessage;
    }
  }

  private static Movie movie(int id, String title) {
    return new Movie(id, title, 2000 + id % 20, Set.of(), "", "", "");
  }

  private static Review review(int id, String title, double rating) {
    return new Review(movie(id, title), rating, "");
  }

  private static RecordingPresenter run(
      List<Review> reviews, MovieRecommendationsDataAccessInterface tmdb) {
    final RecordingPresenter presenter = new RecordingPresenter();
    new RecommendationsInteractor(() -> reviews, tmdb, presenter).execute();
    return presenter;
  }

  private static List<String> titles(RecordingPresenter presenter) {
    final List<String> titles = new ArrayList<>();
    for (RecommendedMovie movie : presenter.success.getRecommendations()) {
      titles.add(movie.getTitle());
    }
    return titles;
  }

  @Test
  void noReviewsFails() {
    final RecordingPresenter presenter = run(List.of(), new FakeRecommendations());
    assertEquals(RecommendationsInteractor.NO_HIGH_RATINGS_MESSAGE, presenter.error);
    assertNull(presenter.success);
  }

  @Test
  void onlyLowRatingsFailsWithoutCallingTmdb() {
    final FakeRecommendations tmdb = new FakeRecommendations();
    final RecordingPresenter presenter = run(List.of(review(1, "Meh", 3.5)), tmdb);
    assertEquals(RecommendationsInteractor.NO_HIGH_RATINGS_MESSAGE, presenter.error);
    assertTrue(tmdb.requested.isEmpty());
  }

  @Test
  void overlapComesFirstThenSeedsTakeTurns() {
    final FakeRecommendations tmdb =
        new FakeRecommendations()
            .add(1, movie(10, "Shared"), movie(11, "Zeta"))
            .add(2, movie(10, "Shared"), movie(12, "Alpha"));
    final RecordingPresenter presenter =
        run(List.of(review(1, "Seed A", 5.0), review(2, "Seed B", 4.0)), tmdb);

    // Shared is recommended by both seeds. Then Seed A (rated higher) picks first.
    assertEquals(List.of("Shared", "Zeta", "Alpha"), titles(presenter));
    assertNull(presenter.error);
  }

  @Test
  void tiesKeepTmdbOrder() {
    final FakeRecommendations tmdb =
        new FakeRecommendations().add(1, movie(10, "Zeta"), movie(11, "Alpha"), movie(12, "Mu"));
    final RecordingPresenter presenter = run(List.of(review(1, "Seed", 4.0)), tmdb);
    assertEquals(List.of("Zeta", "Alpha", "Mu"), titles(presenter));
  }

  @Test
  void tiesUseBestPositionAcrossSeeds() {
    // Zulu and Alpha both score 4 + 4 = 8. Zulu is 4th for seed 1 but 1st for seed 2 (best = 0);
    // Alpha is 2nd for both (best = 1). So Zulu wins even though Alpha is first alphabetically.
    final FakeRecommendations tmdb =
        new FakeRecommendations()
            .add(
                1,
                movie(20, "Other A"),
                movie(11, "Alpha"),
                movie(21, "Other B"),
                movie(10, "Zulu"))
            .add(2, movie(10, "Zulu"), movie(11, "Alpha"));
    final RecordingPresenter presenter =
        run(List.of(review(1, "One", 4.0), review(2, "Two", 4.0)), tmdb);
    assertEquals(List.of("Zulu", "Alpha", "Other A", "Other B"), titles(presenter));
  }

  @Test
  void overlapsWithSameScoreAndPositionFallBackToTitle() {
    final FakeRecommendations tmdb =
        new FakeRecommendations()
            .add(1, movie(10, "beta"), movie(11, "Alpha"))
            .add(2, movie(11, "Alpha"), movie(10, "beta"));
    final RecordingPresenter presenter =
        run(List.of(review(1, "One", 4.0), review(2, "Two", 4.0)), tmdb);
    assertEquals(List.of("Alpha", "beta"), titles(presenter));
  }

  @Test
  void noSingleSeedTakesEverySlot() {
    final FakeRecommendations tmdb = new FakeRecommendations();
    final String[] prefixes = {"A", "B", "C"};
    for (int seed = 0; seed < prefixes.length; seed++) {
      final Movie[] movies = new Movie[10];
      for (int i = 0; i < movies.length; i++) {
        movies[i] = movie(100 * (seed + 1) + i, prefixes[seed] + (i + 1));
      }
      tmdb.add(seed + 1, movies);
    }
    final RecordingPresenter presenter =
        run(
            List.of(review(1, "Seed A", 5.0), review(2, "Seed B", 4.5), review(3, "Seed C", 4.0)),
            tmdb);

    assertEquals(
        List.of("A1", "B1", "C1", "A2", "B2", "C2", "A3", "B3", "C3", "A4"), titles(presenter));
  }

  @Test
  void overlapRanksFirstEvenWhenLowInTmdbList() {
    final Movie[] seedA = new Movie[10];
    for (int i = 0; i < 9; i++) {
      seedA[i] = movie(100 + i, "A" + (i + 1));
    }
    seedA[9] = movie(50, "Shared");
    final FakeRecommendations tmdb =
        new FakeRecommendations().add(1, seedA).add(2, movie(200, "B1"), movie(50, "Shared"));
    final RecordingPresenter presenter =
        run(List.of(review(1, "Seed A", 5.0), review(2, "Seed B", 4.0)), tmdb);

    assertEquals("Shared", titles(presenter).get(0));
    assertEquals(List.of("Shared", "A1", "B1", "A2"), titles(presenter).subList(0, 4));
  }

  @Test
  void orderDoesNotDependOnReviewOrder() {
    final FakeRecommendations tmdb =
        new FakeRecommendations()
            .add(1, movie(10, "X"), movie(11, "Y"))
            .add(2, movie(12, "Z"), movie(10, "X"))
            .add(3, movie(13, "W"));
    final Review one = review(1, "One", 4.0);
    final Review two = review(2, "Two", 4.0);
    final Review three = review(3, "Three", 5.0);

    final List<String> first = titles(run(List.of(one, two, three), tmdb));
    final List<String> second = titles(run(List.of(two, three, one), tmdb));

    assertEquals(List.of("X", "W", "Y", "Z"), first);
    assertEquals(first, second);
  }

  @Test
  void takingTurnsSkipsAlreadyRatedMovies() {
    final FakeRecommendations tmdb =
        new FakeRecommendations()
            .add(1, movie(2, "Seed B"), movie(10, "A1"))
            .add(2, movie(20, "B1"));
    final RecordingPresenter presenter =
        run(List.of(review(1, "Seed A", 5.0), review(2, "Seed B", 4.0)), tmdb);
    assertEquals(List.of("A1", "B1"), titles(presenter));
  }

  @Test
  void takingTurnsContinuesWhenOneSeedRunsOut() {
    final FakeRecommendations tmdb =
        new FakeRecommendations()
            .add(1, movie(10, "A1"))
            .add(2, movie(20, "B1"), movie(21, "B2"), movie(22, "B3"));
    final RecordingPresenter presenter =
        run(List.of(review(1, "Seed A", 5.0), review(2, "Seed B", 4.0)), tmdb);
    assertEquals(List.of("A1", "B1", "B2", "B3"), titles(presenter));
  }

  @Test
  void becauseYouLikedIsTheSeedThatPickedIt() {
    final FakeRecommendations tmdb =
        new FakeRecommendations().add(1, movie(10, "A1")).add(2, movie(20, "B1"));
    final RecordingPresenter presenter =
        run(List.of(review(1, "Seed A", 5.0), review(2, "Seed B", 4.0)), tmdb);

    final List<RecommendedMovie> results = presenter.success.getRecommendations();
    assertEquals("Seed A", results.get(0).getBecauseYouLiked());
    assertEquals("Seed B", results.get(1).getBecauseYouLiked());
  }

  @Test
  void excludesAlreadyRatedMoviesAndDuplicates() {
    final FakeRecommendations tmdb =
        new FakeRecommendations()
            .add(
                1, movie(2, "Low Rated"), movie(3, "Seed Two"), movie(10, "New"), movie(10, "New"));
    final RecordingPresenter presenter =
        run(
            List.of(
                review(1, "Seed One", 5.0),
                review(2, "Low Rated", 2.0),
                review(3, "Seed Two", 4.0)),
            tmdb);

    assertEquals(List.of("New"), titles(presenter));
    // Listed twice by the same seed, but only counted once.
    assertEquals(1, presenter.success.getRecommendations().size());
  }

  @Test
  void becauseYouLikedIsTheHighestRatedSeed() {
    final FakeRecommendations tmdb =
        new FakeRecommendations().add(1, movie(10, "Shared")).add(2, movie(10, "Shared"));
    final RecordingPresenter presenter =
        run(List.of(review(2, "Good", 4.0), review(1, "Favourite", 5.0)), tmdb);

    final RecommendedMovie result = presenter.success.getRecommendations().get(0);
    assertEquals("Favourite", result.getBecauseYouLiked());
    assertEquals(10, result.getMovieId());
    assertEquals(2010, result.getReleaseYear());
    assertEquals("", result.getPosterUrl());
  }

  @Test
  void usesAtMostFiveSeedsBestRatedFirst() {
    final List<Review> reviews = new ArrayList<>();
    for (int id = 1; id <= 7; id++) {
      reviews.add(review(id, "Seed " + id, 4.0 + id * 0.1));
    }
    final FakeRecommendations tmdb = new FakeRecommendations();
    run(reviews, tmdb);
    assertEquals(List.of(7, 6, 5, 4, 3), tmdb.requested);
  }

  @Test
  void returnsAtMostTenResults() {
    final Movie[] many = new Movie[15];
    for (int i = 0; i < many.length; i++) {
      many[i] = movie(100 + i, String.format("Movie %02d", i));
    }
    final RecordingPresenter presenter =
        run(List.of(review(1, "Seed", 5.0)), new FakeRecommendations().add(1, many));
    assertEquals(
        RecommendationsInteractor.MAX_RESULTS, presenter.success.getRecommendations().size());
    assertEquals("Movie 00", titles(presenter).get(0));
  }

  @Test
  void failsWhenEveryRecommendationIsAlreadyRated() {
    final FakeRecommendations tmdb = new FakeRecommendations().add(1, movie(1, "Seed"));
    final RecordingPresenter presenter = run(List.of(review(1, "Seed", 5.0)), tmdb);
    assertEquals(RecommendationsInteractor.NO_NEW_MOVIES_MESSAGE, presenter.error);
    assertNull(presenter.success);
  }

  @Test
  void failsWhenTmdbThrows() {
    final MovieRecommendationsDataAccessInterface brokenTmdb =
        movieId -> {
          throw new IOException("HTTP 401");
        };
    final RecordingPresenter presenter = run(List.of(review(1, "Seed", 5.0)), brokenTmdb);
    assertEquals(RecommendationsInteractor.LOAD_FAILED_MESSAGE + "HTTP 401", presenter.error);
    assertNull(presenter.success);
  }
}
