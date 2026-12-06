package use_case.movie_details;

import entity.Movie;
import entity.Review;

import java.io.IOException;
import java.util.List;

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
        boolean watched = review != null && review.getDateWatched() != null;
        Double rating = review == null ? null : review.getRating();
        List<String> genres = movie.getGenres() == null ? List.of() : List.copyOf(movie.getGenres());
        presenter.prepareSuccessView(new MovieDetailsOutputData(
                movie.getPosterURL(), movie.getTitle(), movie.getReleaseYear(), genres,
                movie.getDirector(), movie.getCast(), watched, rating));
    }
}
