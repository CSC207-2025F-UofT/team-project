package use_case.Favorite;

import entities.Movie;

/** Looks up the individual TMDB movie associated with a saved ID. */
public interface FavoriteMovieLookup {
    /**
     * Looks up the movie by its individual TMDB ID.
     *
     * @param movieId TMDB identifier of the selected movie
     * @return the matching movie, or null if details are unavailable
     */
    Movie getMovieById(int movieId);
}
