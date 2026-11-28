package user_case.MovieDetail;

import java.util.Collections;
import java.util.List;

import entity.Movie;

public class MovieDetailOutputData {

    private final int movieID;
    private final String name;
    private final String description;
    private final int rating;
    private final String releaseDate;
    private final String posterPath;
    private final String netflixUrl;
    private final List<Movie> similarMovies;

    public MovieDetailOutputData(int movieID,
                                 String name,
                                 String description,
                                 int rating,
                                 String releaseDate,
                                 String posterPath) {
        this(
                movieID,
                name,
                description,
                rating,
                releaseDate,
                posterPath,
                "https://www.netflix.com",
                Collections.emptyList()
        );
    }

    public MovieDetailOutputData(int movieID,
                                 String name,
                                 String description,
                                 int rating,
                                 String releaseDate,
                                 String posterPath,
                                 String netflixUrl,
                                 List<Movie> similarMovies) {
        this.movieID = movieID;
        this.name = name;
        this.description = description;
        this.rating = rating;
        this.releaseDate = releaseDate;
        this.posterPath = posterPath;
        this.netflixUrl = netflixUrl;
        this.similarMovies = similarMovies == null ? Collections.emptyList() : similarMovies;
    }

    public int getMovieID() {
        return movieID;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getRating() {
        return rating;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public String getNetflixUrl() {
        return netflixUrl;
    }

    public List<Movie> getSimilarMovies() {
        return similarMovies;
    }
}