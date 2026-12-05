package use_case.watchlist;

import entity.Movie;
import entity.Review;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Use case interactor for loading, updating, and deleting watchlist entries.
 */
public class WatchlistInteractor implements WatchlistInputBoundary {
  private final WatchlistDataAccessInterface dataAccess;
  private final WatchlistOutputBoundary presenter;

  /**
   * Creates a watchlist interactor with the given data access gateway and output presenter.
   *
   * @param dataAccess the watchlist data access gateway
   * @param presenter the output boundary for presenting results
   */
  public WatchlistInteractor(WatchlistDataAccessInterface dataAccess,
      WatchlistOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override
  public void loadWatchlist() {
    final List<Review> reviews = dataAccess.getAllReviews();
    presenter.prepareSuccessView(new WatchlistOutputData(toEntryList(reviews), ""));
  }

  @Override
  public void updateReview(int movieId, double newRating, String newReviewText,
      String newDateWatched) {
    final Review existing = dataAccess.getReview(movieId);
    if (existing == null) {
      presenter.prepareFailView("Movie not found in watchlist.");
      return;
    }

    if (newRating < 0.0 || newRating > 5.0) {
      presenter.prepareFailView("Rating must be between 0.0 and 5.0.");
      return;
    }

    LocalDate parsedDate = null;
    if (newDateWatched != null && !newDateWatched.isBlank()) {
      try {
        parsedDate = LocalDate.parse(newDateWatched.trim());
      } catch (DateTimeParseException e) {
        presenter.prepareFailView("Invalid date format. Use YYYY-MM-DD.");
        return;
      }
    }

    existing.updateRating(newRating);
    existing.setReview(newReviewText == null ? "" : newReviewText.trim());
    existing.setDateWatched(parsedDate);

    dataAccess.saveReview(existing);
    presenter.prepareSuccessView(new WatchlistOutputData(
        toEntryList(dataAccess.getAllReviews()), "Entry updated successfully."));
  }

  @Override
  public void deleteReview(int movieId) {
    if (!dataAccess.existsById(movieId)) {
      presenter.prepareFailView("Movie not found in watchlist.");
      return;
    }

    dataAccess.removeReview(movieId);
    presenter.prepareSuccessView(new WatchlistOutputData(
        toEntryList(dataAccess.getAllReviews()), "Entry removed from watchlist."));
  }

  private List<WatchlistOutputData.Entry> toEntryList(List<Review> reviews) {
    final List<WatchlistOutputData.Entry> entries = new ArrayList<>();
    for (Review review : reviews) {
      entries.add(toEntry(review));
    }
    return entries;
  }

  private WatchlistOutputData.Entry toEntry(Review review) {
    final Movie movie = review.getMovie();
    return new WatchlistOutputData.Entry(
        movie.getMovieID(),
        movie.getTitle(),
        movie.getReleaseYear(),
        movie.getDirector(),
        movie.getPosterURL(),
        review.getRating(),
        review.getReview() == null ? "" : review.getReview(),
        review.getDateWatched() == null ? "" : review.getDateWatched().toString()
    );
  }
}
