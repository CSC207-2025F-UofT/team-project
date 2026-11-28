package use_case.MovieDetail;

import entities.Movie;

public interface MovieDetailDataAccessInterface {

    Movie getMovieById(int movieID);
}