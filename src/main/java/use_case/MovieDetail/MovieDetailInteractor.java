package use_case.MovieDetail;

import java.util.ArrayList;
import java.util.List;

import entities.Movie;

/**
 * Interactor for the Movie Detail use case.
 * Retrieves movie information, Netflix URL, and similar movies from data
 * access and passes the formatted output to the presenter.
 */
public class MovieDetailInteractor implements MovieDetailInputBoundary {

    private final MovieDetailDataAccessInterface movieDetailDataAccess;
    private final MovieDetailOutputBoundary movieDetailPresenter;

    /**
     * Constructs a MovieDetailInteractor with the given data access and
     * presenter.
     *
     * @param movieDetailDataAccess the data access interface for movie details
     * @param movieDetailPresenter  the output boundary for presenting results
     */
    public MovieDetailInteractor(
            MovieDetailDataAccessInterface movieDetailDataAccess,
            MovieDetailOutputBoundary movieDetailPresenter) {
        this.movieDetailDataAccess = movieDetailDataAccess;
        this.movieDetailPresenter = movieDetailPresenter;
    }

    /**
     * Executes the Movie Detail use case for the specified movie ID.
     *
     * @param movieDetailInputData the input data containing the target movie ID
     */
    @Override
    public void execute(MovieDetailInputData movieDetailInputData) {
        int movieID = movieDetailInputData.getMovieID();
        Movie movie = movieDetailDataAccess.getMovieById(movieID);

        if (movie == null) {
            movieDetailPresenter.prepareFailView(
                    "Movie not found for ID: " + movieID);
            return;
        }

        String netflixUrl = movieDetailDataAccess.getNetflixUrl(movieID);
        List<Movie> similarMovies =
                movieDetailDataAccess.getSimilarMovies(movieID);

        List<String> similarMovieNames = new ArrayList<>();
        List<String> similarMovieDescriptions = new ArrayList<>();
        List<Integer> similarMovieRatings = new ArrayList<>();
        List<String> similarMovieReleaseDates = new ArrayList<>();
        List<String> similarMoviePosterPaths = new ArrayList<>();

        if (similarMovies != null) {
            for (Movie similarMovie : similarMovies) {
                if (similarMovie != null) {
                    similarMovieNames.add(similarMovie.getName());
                    similarMovieDescriptions.add(similarMovie.getDescription());
                    similarMovieRatings.add(similarMovie.getRating());
                    similarMovieReleaseDates.add(similarMovie.getReleaseDate());
                    similarMoviePosterPaths.add(similarMovie.getPosterPath());
                }
            }
        }

        MovieDetailOutputData outputData = new MovieDetailOutputData(
                movieID,
                movie.getName(),
                movie.getDescription(),
                movie.getRating(),
                movie.getReleaseDate(),
                movie.getPosterPath(),
                netflixUrl,
                similarMovieNames,
                similarMovieDescriptions,
                similarMovieRatings,
                similarMovieReleaseDates,
                similarMoviePosterPaths
        );
        movieDetailPresenter.prepareSuccessView(outputData);
    }
}