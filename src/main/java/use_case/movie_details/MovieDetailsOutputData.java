package use_case.movie_details;

import java.util.Collection;
import java.util.List;

public class MovieDetailsOutputData {
    private final int movieId;
    private final String title;
    private final int year;
    private final List<String> genres;
    private final String director;
    private final List<String> cast;
    private final String overview;
    private final int runtimeMinutes;
    private final boolean inWatchlist;
    private final boolean watched;
    private final Double rating;
    private final String posterURL;

    public MovieDetailsOutputData(String title, int year,
                                  Collection<String> genres, String director, List<String> cast,
                                  boolean watched, Double rating, String posterURL) {
        this(0, title, year, genres, director, cast, "", 0, rating != null || watched,
                watched, rating, posterURL);
    }

    /**
     * Creates output data describing a movie and the user's review status.
     *
     * @param movieId the TMDB movie identifier
     * @param title the movie title
     * @param year the release year, or 0 if unknown
     * @param genres the movie's genres
     * @param director the director's name
     * @param cast the movie's cast names
     * @param overview the movie synopsis
     * @param runtimeMinutes the runtime in minutes
     * @param inWatchlist whether the movie is already saved in the watchlist
     * @param watched whether the user has recorded a watch date
     * @param rating the user's saved rating, or {@code null} if unrated
     * @param posterURL the full poster image URL
     */
    public MovieDetailsOutputData(int movieId, String title, int year,
                                  Collection<String> genres, String director, List<String> cast,
                                  String overview, int runtimeMinutes, boolean inWatchlist,
                                  boolean watched, Double rating, String posterURL) {
        this.movieId = movieId;
        this.title = title;
        this.year = year;
        this.genres = genres == null ? List.of() : List.copyOf(genres);
        this.director = director;
        this.cast = cast == null ? List.of() : List.copyOf(cast);
        this.overview = overview == null ? "" : overview;
        this.runtimeMinutes = Math.max(0, runtimeMinutes);
        this.inWatchlist = inWatchlist;
        this.watched = watched;
        this.rating = rating;
        this.posterURL = posterURL == null ? "" : posterURL;
    }

    public int getMovieId() {
        return movieId;
    }

    public String getPosterURL() {
        return posterURL;
    }

    public String getTitle() {
        return title;
    }

    public int getYear() {
        return year;
    }

    public List<String> getGenres() {
        return genres;
    }

    public String getDirector() {
        return director;
    }

    public List<String> getCast() {
        return cast;
    }

    public String getOverview() {
        return overview;
    }

    public int getRuntimeMinutes() {
        return runtimeMinutes;
    }

    public boolean isInWatchlist() {
        return inWatchlist;
    }

    public boolean isWatched() {
        return watched;
    }

    public Double getRating() {
        return rating;
    }
}
