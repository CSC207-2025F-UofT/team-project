package use_case.MovieDetail;

import java.util.ArrayList;
import java.util.List;

import entities.Movie;

public class MovieDetailInteractor implements MovieDetailInputBoundary {

    private final MovieDetailDataAccessInterface movieDetailDataAccess;
    private final MovieDetailOutputBoundary movieDetailPresenter;

    public MovieDetailInteractor(MovieDetailDataAccessInterface movieDetailDataAccess,
                                 MovieDetailOutputBoundary movieDetailPresenter) {
        this.movieDetailDataAccess = movieDetailDataAccess;
        this.movieDetailPresenter = movieDetailPresenter;
    }

    @Override
    public void execute(MovieDetailInputData movieDetailInputData) {
        int movieID = movieDetailInputData.getMovieID();
        Movie movie = movieDetailDataAccess.getMovieById(movieID);

        if (movie == null) {
            movieDetailPresenter.prepareFailView("Movie not found for ID: " + movieID);
            return;
        }

        String netflixUrl = movieDetailDataAccess.getNetflixUrl(movieID);
        List<Movie> similarMovies = movieDetailDataAccess.getSimilarMovies(movieID);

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