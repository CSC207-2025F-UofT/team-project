package use_case.recommendations;

import entity.Movie;
import entity.Review;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Recommends movies based on the ones the user rated highly.
 *
 * <p>Each highly rated movie is a "seed". Movies recommended by two or more seeds come first,
 * ranked by the sum of those seeds' ratings, then by their best TMDB position, then by title. The
 * remaining slots are filled by taking turns between the seeds, best rated seed first, so one seed
 * cannot fill the whole list.
 */
public class RecommendationsInteractor implements RecommendationsInputBoundary {
  public static final double HIGH_RATING_THRESHOLD = 4.0;
  public static final int MAX_SEED_MOVIES = 5;
  public static final int MAX_RESULTS = 10;

  public static final String NO_HIGH_RATINGS_MESSAGE =
      "Rate some movies 4 stars or higher to get recommendations.";
  public static final String NO_NEW_MOVIES_MESSAGE =
      "No new recommendations found. Try rating more movies.";
  public static final String LOAD_FAILED_MESSAGE = "Could not load recommendations: ";

  private final RatedMoviesDataAccessInterface ratedMoviesDataAccess;
  private final MovieRecommendationsDataAccessInterface recommendationsDataAccess;
  private final RecommendationsOutputBoundary presenter;

  /**
   * Creates the interactor.
   *
   * @param ratedMoviesDataAccess where the user's reviews are stored
   * @param recommendationsDataAccess where similar movies come from
   * @param presenter receives the result
   */
  public RecommendationsInteractor(
      RatedMoviesDataAccessInterface ratedMoviesDataAccess,
      MovieRecommendationsDataAccessInterface recommendationsDataAccess,
      RecommendationsOutputBoundary presenter) {
    this.ratedMoviesDataAccess = ratedMoviesDataAccess;
    this.recommendationsDataAccess = recommendationsDataAccess;
    this.presenter = presenter;
  }

  @Override
  public void execute() {
    final List<Review> reviews = ratedMoviesDataAccess.getAllReviews();

    final List<Review> seeds = pickSeeds(reviews);
    if (seeds.isEmpty()) {
      presenter.prepareFailView(NO_HIGH_RATINGS_MESSAGE);
      return;
    }

    final Set<Integer> alreadyRated = new HashSet<>();
    for (Review review : reviews) {
      alreadyRated.add(review.getMovie().getMovieID());
    }

    // Keyed by movie id, so a movie recommended by several seeds is one candidate.
    final Map<Integer, Candidate> candidates = new LinkedHashMap<>();
    // Each seed's own candidates in TMDB order, used for taking turns.
    final List<List<Candidate>> perSeed = new ArrayList<>();
    for (Review seed : seeds) {
      final List<Movie> recommended;
      try {
        recommended = recommendationsDataAccess.getRecommendationsFor(seedId(seed));
      } catch (IOException exception) {
        presenter.prepareFailView(LOAD_FAILED_MESSAGE + exception.getMessage());
        return;
      }

      final List<Candidate> seedCandidates = new ArrayList<>();
      for (int position = 0; position < recommended.size(); position++) {
        final Movie movie = recommended.get(position);
        if (alreadyRated.contains(movie.getMovieID())) {
          continue;
        }
        final Candidate candidate =
            candidates.computeIfAbsent(movie.getMovieID(), id -> new Candidate(movie));
        if (candidate.addSeed(seed, position)) {
          seedCandidates.add(candidate);
        }
      }
      perSeed.add(seedCandidates);
    }

    final List<Candidate> picked = pickOverlaps(candidates.values());
    fillByTakingTurns(perSeed, picked);

    final List<RecommendedMovie> results = new ArrayList<>();
    for (Candidate candidate : picked) {
      results.add(candidate.toRecommendedMovie());
    }

    if (results.isEmpty()) {
      presenter.prepareFailView(NO_NEW_MOVIES_MESSAGE);
    } else {
      presenter.prepareSuccessView(new RecommendationsOutputData(results));
    }
  }

  /** The user's highly rated movies, best rated first, at most MAX_SEED_MOVIES of them. */
  private static List<Review> pickSeeds(List<Review> reviews) {
    final List<Review> seeds = new ArrayList<>();
    for (Review review : reviews) {
      if (review.getRating() >= HIGH_RATING_THRESHOLD) {
        seeds.add(review);
      }
    }
    seeds.sort(
        Comparator.comparingDouble(Review::getRating)
            .reversed()
            .thenComparing(review -> review.getMovie().getTitle(), String.CASE_INSENSITIVE_ORDER));
    return seeds.subList(0, Math.min(MAX_SEED_MOVIES, seeds.size()));
  }

  /** Movies recommended by two or more seeds, best first, at most MAX_RESULTS of them. */
  private static List<Candidate> pickOverlaps(Iterable<Candidate> candidates) {
    final List<Candidate> overlaps = new ArrayList<>();
    for (Candidate candidate : candidates) {
      if (candidate.getSeedCount() >= 2) {
        overlaps.add(candidate);
      }
    }
    overlaps.sort(
        Comparator.comparingDouble(Candidate::getScore)
            .reversed()
            .thenComparingInt(Candidate::getBestPosition)
            .thenComparing(Candidate::getTitle, String.CASE_INSENSITIVE_ORDER));
    return new ArrayList<>(overlaps.subList(0, Math.min(MAX_RESULTS, overlaps.size())));
  }

  /** Adds each seed's next unused movie in turn until the list is full or every seed runs out. */
  private static void fillByTakingTurns(List<List<Candidate>> perSeed, List<Candidate> picked) {
    final Set<Candidate> used = new HashSet<>(picked);
    final int[] next = new int[perSeed.size()];
    boolean addedThisRound = true;
    while (picked.size() < MAX_RESULTS && addedThisRound) {
      addedThisRound = false;
      for (int seed = 0; seed < perSeed.size() && picked.size() < MAX_RESULTS; seed++) {
        final List<Candidate> list = perSeed.get(seed);
        while (next[seed] < list.size() && used.contains(list.get(next[seed]))) {
          next[seed]++;
        }
        if (next[seed] < list.size()) {
          final Candidate candidate = list.get(next[seed]);
          picked.add(candidate);
          used.add(candidate);
          addedThisRound = true;
        }
      }
    }
  }

  private static int seedId(Review seed) {
    return seed.getMovie().getMovieID();
  }

  /** A movie being considered, with its running score and the seeds that recommended it. */
  private static class Candidate {
    private final Movie movie;
    private final Set<Integer> seedIds = new HashSet<>();
    private double score;
    private int bestPosition = Integer.MAX_VALUE;
    private String becauseYouLiked;

    Candidate(Movie movie) {
      this.movie = movie;
    }

    /**
     * Records that a seed recommended this movie.
     *
     * @param seed the highly rated movie that recommended it
     * @param position where it appeared in that seed's TMDB list (0 = most relevant)
     * @return false if this seed had already listed the movie
     */
    boolean addSeed(Review seed, int position) {
      if (!seedIds.add(seedId(seed))) {
        return false;
      }
      score += seed.getRating();
      bestPosition = Math.min(bestPosition, position);
      // Seeds arrive best-rated first, so the first one is the best explanation.
      if (becauseYouLiked == null) {
        becauseYouLiked = seed.getMovie().getTitle();
      }
      return true;
    }

    int getSeedCount() {
      return seedIds.size();
    }

    double getScore() {
      return score;
    }

    int getBestPosition() {
      return bestPosition;
    }

    String getTitle() {
      return movie.getTitle();
    }

    RecommendedMovie toRecommendedMovie() {
      return new RecommendedMovie(
          movie.getMovieID(),
          movie.getTitle(),
          movie.getReleaseYear(),
          movie.getPosterURL(),
          becauseYouLiked);
    }
  }
}
