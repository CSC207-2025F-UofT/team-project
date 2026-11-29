package use_case.MovieDetail;

import java.util.List;

import entities.Movie;

public interface MovieDetailDataAccessInterface {

    Movie getMovieById(int movieID);

    List<Movie> getSimilarMovies(int movieID);

    String getNetflixUrl(int movieID);
}