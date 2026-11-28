package interface_adapter.MovieDetail;

import java.util.Collections;
import java.util.List;

import entity.Movie;

/**
 * The state for the Movie Detail View Model.
 */
public class MovieDetailState {
    private int movieID;
    private String name = "";
    private String description = "";
    private int rating;
    private String releaseDate = "";
    private String posterPath = "";
    private String netflixUrl = "https://www.netflix.com";
    private List<Movie> similarMovies = Collections.emptyList();
    private String errorMessage;

    public MovieDetailState() {
    }

    public int getMovieID() {
        return movieID;
    }

    public void setMovieID(int movieID) {
        this.movieID = movieID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(String releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    public String getNetflixUrl() {
        return netflixUrl;
    }

    public void setNetflixUrl(String netflixUrl) {
        this.netflixUrl = netflixUrl;
    }

    public List<Movie> getSimilarMovies() {
        return similarMovies;
    }

    public void setSimilarMovies(List<Movie> similarMovies) {
        this.similarMovies = similarMovies == null ? Collections.emptyList() : similarMovies;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}