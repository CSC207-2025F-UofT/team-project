package use_case.watchlist;

import entity.Movie;
import entity.Review;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

public class WatchlistInteractor implements WatchlistInputBoundary {
    private final WatchlistDataAccessInterface dataAccess;
    private final WatchlistOutputBoundary presenter;

    public WatchlistInteractor(WatchlistDataAccessInterface dataAccess, WatchlistOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void loadWatchlist() {
        final List<Review> reviews = dataAccess.getAllReviews();
        presenter.prepareSuccessView(new WatchlistOutputData(toEntryList(reviews), ""));
    }

    @Override
    public void addToWatchlist(AddToWatchlistInputData inputData) {
        if (inputData == null || inputData.getMovieId() <= 0) {
            presenter.prepareFailView("Invalid movie.");
            return;
        }

        if (inputData.getTitle().isEmpty()) {
            presenter.prepareFailView("Movie title is required.");
            return;
        }

        if (dataAccess.existsById(inputData.getMovieId())) {
            presenter.prepareFailView("Movie is already in watchlist.");
            return;
        }

        final double rating = inputData.getRating();
        if (Double.isNaN(rating) || rating < 0.0 || rating > 5.0) {
            presenter.prepareFailView("Rating must be between 0.0 and 5.0.");
            return;
        }

        final String dateWatchedText = inputData.getDateWatched();
        if (dateWatchedText.isEmpty()) {
            presenter.prepareFailView("Date watched is required (YYYY-MM-DD).");
            return;
        }

        final LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(dateWatchedText);
        } catch (DateTimeParseException e) {
            presenter.prepareFailView("Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        if (inputData.getReleaseYear() > 0 && parsedDate.getYear() < inputData.getReleaseYear()) {
            presenter.prepareFailView(
                    "Date watched cannot be before the release year ("
                            + inputData.getReleaseYear() + ").");
            return;
        }

        final Movie movie = new Movie(
                inputData.getMovieId(),
                inputData.getTitle(),
                inputData.getReleaseYear(),
                new LinkedHashSet<>(inputData.getGenres()),
                inputData.getDirector(),
                inputData.getOverview(),
                inputData.getPosterUrl(),
                inputData.getRuntimeMinutes()
        );
        final Review review = new Review(movie, rating, inputData.getReviewText(), parsedDate);
        dataAccess.saveReview(review);
        presenter.prepareSuccessView(new WatchlistOutputData(
                toEntryList(dataAccess.getAllReviews()), "Movie added to watchlist."));
    }

    @Override
    public void updateReview(int movieID, double newRating, String newReviewText, String newDateWatched) {
        final Review existing = dataAccess.getReview(movieID);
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
            final int releaseYear = existing.getMovie().getReleaseYear();
            if (releaseYear > 0 && parsedDate.getYear() < releaseYear) {
                presenter.prepareFailView(
                        "Date watched cannot be before the release year (" + releaseYear + ").");
                return;
            }
        }

        existing.updateRating(newRating);
        existing.setReview(newReviewText == null ? "" : newReviewText.trim());
        existing.setDateWatched(parsedDate);

        dataAccess.saveReview(existing);
        presenter.prepareSuccessView(new WatchlistOutputData(toEntryList(dataAccess.getAllReviews()), "Entry updated successfully."));
    }

    @Override
    public void deleteReview(int movieID) {
        if (!dataAccess.existsById(movieID)) {
            presenter.prepareFailView("Movie not found in watchlist.");
            return;
        }

        dataAccess.removeReview(movieID);
        presenter.prepareSuccessView(new WatchlistOutputData(toEntryList(dataAccess.getAllReviews()), "Entry removed from watchlist."));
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
