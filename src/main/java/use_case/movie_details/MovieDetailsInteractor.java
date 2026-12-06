package use_case.movie_details;

import entity.Movie;
import entity.Review;

import java.io.IOException;

public class MovieDetailsInteractor implements MovieDetailsInputBoundary {
    private final MovieDetailsDataAccessInterface dataAccess;
    private final MovieDetailsOutputBoundary presenter;

    public MovieDetailsInteractor(MovieDetailsDataAccessInterface dataAccess, MovieDetailsOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(MovieDetailsInputData inputData) {
        if (inputData == null || inputData.getMovieId() <= 0) {
            presenter.prepareFailView("Select a movie to view its details.");
            return;
        }

        int movieId = inputData.getMovieId();
        Movie movie;
        try {
            movie = dataAccess.getMovieDetails(movieId);
        } catch (IOException exception) {
            presenter.prepareFailView("Movie details could not be loaded. Please try again.");
            return;
        }
        if (movie == null) {
            presenter.prepareFailView("Movie not found.");
            return;
        }

        Review review = dataAccess.getReview(movieId);
        boolean inWatchlist = review != null;
        boolean watched = inWatchlist && review.getDateWatched() != null;
        Double rating = inWatchlist ? review.getRating() : null;
        presenter.prepareSuccessView(new MovieDetailsOutputData(
                movie.getMovieID(), movie.getTitle(), movie.getReleaseYear(), movie.getGenres(),
                movie.getDirector(), movie.getCast(), movie.getOverview(),
                movie.getRuntimeMinutes(), inWatchlist, watched, rating, movie.getPosterURL()));
    }
}
