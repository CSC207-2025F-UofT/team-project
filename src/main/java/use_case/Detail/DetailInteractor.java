package use_case.Detail;

import java.util.ArrayList;
import java.util.List;

import entities.Movie;

/**
 * Interactor for the Movie Detail use case.
 * Retrieves movie information, Netflix URL, and similar movies from data
 * access and passes the formatted output to the presenter.
 */
public class DetailInteractor implements DetailInputBoundary {

    /** Data access interface for retrieving movie details. */
    private final DetailDataAccessInterface movieDetailDataAccess;

    /** Output boundary for presenting movie detail results. */
    private final DetailOutputBoundary movieDetailPresenter;

    /**
     * Constructs a DetailInteractor with the given data access and
     * presenter.
     *
     * @param dataAccess the data access interface for movie details
     * @param presenter the output boundary for presenting results
     */
    public DetailInteractor(
            final DetailDataAccessInterface dataAccess,
            final DetailOutputBoundary presenter) {
        this.movieDetailDataAccess = dataAccess;
        this.movieDetailPresenter = presenter;
    }

    /**
     * Executes the Movie Detail use case for the specified movie ID.
     *
     * @param detailInputData the input data containing the target movie ID
     */
    @Override
    public void execute(final DetailInputData detailInputData) {
        final int movieID = detailInputData.getMovieID();
        final Movie movie = movieDetailDataAccess.getMovieById(movieID);

        if (movie == null) {
            movieDetailPresenter.prepareFailView(
                    "Movie not found for ID: " + movieID);
            return;
        }

        final String netflixUrl = movieDetailDataAccess.getNetflixUrl(movieID);
        final List<Movie> similarMovies =
                movieDetailDataAccess.getSimilarMovies(movieID);

        final List<String> similarMovieNames = new ArrayList<>();
        final List<String> similarMovieDescriptions = new ArrayList<>();
        final List<Integer> similarMovieRatings = new ArrayList<>();
        final List<String> similarMovieReleaseDates = new ArrayList<>();
        final List<String> similarMoviePosterPaths = new ArrayList<>();

        if (similarMovies != null) {
            for (final Movie similarMovie : similarMovies) {
                if (similarMovie != null) {
                    similarMovieNames.add(similarMovie.getName());
                    similarMovieDescriptions.add(similarMovie.getDescription());
                    similarMovieRatings.add(similarMovie.getRating());
                    similarMovieReleaseDates.add(similarMovie.getReleaseDate());
                    similarMoviePosterPaths.add(similarMovie.getPosterPath());
                }
            }
        }

        final DetailOutputData.ExtraMovieDetails extraDetails =
                new DetailOutputData.ExtraMovieDetails(
                        netflixUrl,
                        similarMovieNames,
                        similarMovieDescriptions,
                        similarMovieRatings,
                        similarMovieReleaseDates,
                        similarMoviePosterPaths
                );

        final DetailOutputData outputData = new DetailOutputData(
                movieID,
                movie.getName(),
                movie.getDescription(),
                movie.getRating(),
                movie.getReleaseDate(),
                movie.getPosterPath(),
                extraDetails
        );
        movieDetailPresenter.prepareSuccessView(outputData);
    }
}
