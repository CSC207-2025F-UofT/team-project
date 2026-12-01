package use_case.Favorite;

import entities.Movie;

public interface FavoriteMovieLookup {
    /** Returns the individual movie, or null when its details are unavailable. */
    Movie getMovieById(int movieId);
}
