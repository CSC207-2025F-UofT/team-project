package interface_adapter.MovieDetail;

import java.util.Collections;
import java.util.List;

public class MovieDetailState {

    private int movieID;
    private String name = "";
    private String description = "";
    private int rating;
    private String releaseDate = "";
    private String posterPath = "";
    private String netflixUrl = "https://www.netflix.com";
    private List<String> similarMovieNames = Collections.emptyList();
    private List<String> similarMovieDescriptions = Collections.emptyList();
    private List<Integer> similarMovieRatings = Collections.emptyList();
    private List<String> similarMovieReleaseDates = Collections.emptyList();
    private List<String> similarMoviePosterPaths = Collections.emptyList();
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

    public List<String> getSimilarMovieNames() {
        return similarMovieNames;
    }

    public void setSimilarMovieNames(List<String> similarMovieNames) {
        this.similarMovieNames = similarMovieNames == null ? Collections.emptyList() : similarMovieNames;
    }

    public List<String> getSimilarMovieDescriptions() {
        return similarMovieDescriptions;
    }

    public void setSimilarMovieDescriptions(List<String> similarMovieDescriptions) {
        this.similarMovieDescriptions = similarMovieDescriptions == null
                ? Collections.emptyList()
                : similarMovieDescriptions;
    }

    public List<Integer> getSimilarMovieRatings() {
        return similarMovieRatings;
    }

    public void setSimilarMovieRatings(List<Integer> similarMovieRatings) {
        this.similarMovieRatings = similarMovieRatings == null ? Collections.emptyList() : similarMovieRatings;
    }

    public List<String> getSimilarMovieReleaseDates() {
        return similarMovieReleaseDates;
    }

    public void setSimilarMovieReleaseDates(List<String> similarMovieReleaseDates) {
        this.similarMovieReleaseDates = similarMovieReleaseDates == null
                ? Collections.emptyList()
                : similarMovieReleaseDates;
    }

    public List<String> getSimilarMoviePosterPaths() {
        return similarMoviePosterPaths;
    }

    public void setSimilarMoviePosterPaths(List<String> similarMoviePosterPaths) {
        this.similarMoviePosterPaths = similarMoviePosterPaths == null
                ? Collections.emptyList()
                : similarMoviePosterPaths;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}