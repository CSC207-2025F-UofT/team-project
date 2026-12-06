package data_access;

import entity.Movie;
import entity.Review;
import use_case.movie_details.MovieDetailsDataAccessInterface;
import use_case.watchlist.WatchlistDataAccessInterface;

import java.io.FileNotFoundException;
import java.io.IOException;

public class MovieDetailsDataAccessObject implements MovieDetailsDataAccessInterface {
    private final WatchlistDataAccessInterface watchlist;
    private MovieService movieService;

    public MovieDetailsDataAccessObject(WatchlistDataAccessInterface watchlist) {
        this.watchlist = watchlist;
    }

    @Override
    public Movie getMovieDetails(int movieId) throws IOException {
        try {
            if (movieService == null) {
                movieService = new MovieService();
            }
            return movieService.getMovieDetails(movieId);
        } catch (FileNotFoundException exception) {
            return null;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IOException("Movie details request was interrupted.", exception);
        } catch (IllegalStateException exception) {
            throw new IOException("Could not load movie details.", exception);
        }
    }

    @Override
    public Review getReview(int movieId) {
        return watchlist.getReview(movieId);
    }
}
