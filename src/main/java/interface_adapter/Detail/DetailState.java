package interface_adapter.Detail;

import java.util.Collections;
import java.util.List;

/**
 * State object holding movie details and similar movie data.
 */
public class DetailState {

    /** The ID of the movie. */
    private int movieID;

    /** The title of the movie. */
    private String name = "";

    /** The overview description of the movie. */
    private String description = "";

    /** The rating value of the movie. */
    private int rating;

    /** The release date of the movie. */
    private String releaseDate = "";

    /** The poster image path of the movie. */
    private String posterPath = "";

    /** The URL used to view movie availability. */
    private String netflixUrl = "https://www.netflix.com";

    /** Names of similar movies. */
    private List<String> similarMovieNames = Collections.emptyList();

    /** Descriptions of similar movies. */
    private List<String> similarMovieDescriptions = Collections.emptyList();

    /** Ratings of similar movies. */
    private List<Integer> similarMovieRatings = Collections.emptyList();

    /** Release dates of similar movies. */
    private List<String> similarMovieReleaseDates = Collections.emptyList();

    /** Poster paths of similar movies. */
    private List<String> similarMoviePosterPaths = Collections.emptyList();

    /** Error message if loading details fails. */
    private String errorMessage;

    /**
     * Constructs an empty DetailState.
     */
    public DetailState() {
    }

    /**
     * Returns the movie ID.
     *
     * @return the movie ID
     */
    public int getMovieID() {
        return movieID;
    }

    /**
     * Sets the movie ID.
     *
     * @param newMovieID the movie ID to set
     */
    public void setMovieID(final int newMovieID) {
        this.movieID = newMovieID;
    }

    /**
     * Returns the movie name.
     *
     * @return the movie name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the movie name.
     *
     * @param newName the movie name to set
     */
    public void setName(final String newName) {
        this.name = newName;
    }

    /**
     * Returns the movie description.
     *
     * @return the movie description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the movie description.
     *
     * @param newDescription the movie description to set
     */
    public void setDescription(final String newDescription) {
        this.description = newDescription;
    }

    /**
     * Returns the movie rating.
     *
     * @return the movie rating
     */
    public int getRating() {
        return rating;
    }

    /**
     * Sets the movie rating.
     *
     * @param newRating the movie rating to set
     */
    public void setRating(final int newRating) {
        this.rating = newRating;
    }

    /**
     * Returns the movie release date.
     *
     * @return the movie release date
     */
    public String getReleaseDate() {
        return releaseDate;
    }

    /**
     * Sets the movie release date.
     *
     * @param newReleaseDate the movie release date to set
     */
    public void setReleaseDate(final String newReleaseDate) {
        this.releaseDate = newReleaseDate;
    }

    /**
     * Returns the poster path.
     *
     * @return the poster path
     */
    public String getPosterPath() {
        return posterPath;
    }

    /**
     * Sets the poster path.
     *
     * @param newPosterPath the poster path to set
     */
    public void setPosterPath(final String newPosterPath) {
        this.posterPath = newPosterPath;
    }

    /**
     * Returns the availability URL.
     *
     * @return the availability URL
     */
    public String getNetflixUrl() {
        return netflixUrl;
    }

    /**
     * Sets the availability URL.
     *
     * @param newNetflixUrl the availability URL to set
     */
    public void setNetflixUrl(final String newNetflixUrl) {
        this.netflixUrl = newNetflixUrl;
    }

    /**
     * Returns the list of similar movie names.
     *
     * @return similar movie names
     */
    public List<String> getSimilarMovieNames() {
        return similarMovieNames;
    }

    /**
     * Sets the list of similar movie names.
     *
     * @param newSimilarMovieNames similar movie names to set
     */
    public void setSimilarMovieNames(final List<String> newSimilarMovieNames) {
        this.similarMovieNames = newSimilarMovieNames == null
                ? Collections.emptyList()
                : newSimilarMovieNames;
    }

    /**
     * Returns the list of similar movie descriptions.
     *
     * @return similar movie descriptions
     */
    public List<String> getSimilarMovieDescriptions() {
        return similarMovieDescriptions;
    }

    /**
     * Sets the list of similar movie descriptions.
     *
     * @param newSimilarMovieDescriptions similar movie descriptions to set
     */
    public void setSimilarMovieDescriptions(
            final List<String> newSimilarMovieDescriptions) {
        this.similarMovieDescriptions = newSimilarMovieDescriptions == null
                ? Collections.emptyList()
                : newSimilarMovieDescriptions;
    }

    /**
     * Returns the list of similar movie ratings.
     *
     * @return similar movie ratings
     */
    public List<Integer> getSimilarMovieRatings() {
        return similarMovieRatings;
    }

    /**
     * Sets the list of similar movie ratings.
     *
     * @param newSimilarMovieRatings similar movie ratings to set
     */
    public void setSimilarMovieRatings(
            final List<Integer> newSimilarMovieRatings) {
        this.similarMovieRatings = newSimilarMovieRatings == null
                ? Collections.emptyList()
                : newSimilarMovieRatings;
    }

    /**
     * Returns the list of similar movie release dates.
     *
     * @return similar movie release dates
     */
    public List<String> getSimilarMovieReleaseDates() {
        return similarMovieReleaseDates;
    }

    /**
     * Sets the list of similar movie release dates.
     *
     * @param newSimilarMovieReleaseDates similar movie release dates to set
     */
    public void setSimilarMovieReleaseDates(
            final List<String> newSimilarMovieReleaseDates) {
        this.similarMovieReleaseDates = newSimilarMovieReleaseDates == null
                ? Collections.emptyList()
                : newSimilarMovieReleaseDates;
    }

    /**
     * Returns the list of similar movie poster paths.
     *
     * @return similar movie poster paths
     */
    public List<String> getSimilarMoviePosterPaths() {
        return similarMoviePosterPaths;
    }

    /**
     * Sets the list of similar movie poster paths.
     *
     * @param newSimilarMoviePosterPaths similar movie poster paths to set
     */
    public void setSimilarMoviePosterPaths(
            final List<String> newSimilarMoviePosterPaths) {
        this.similarMoviePosterPaths = newSimilarMoviePosterPaths == null
                ? Collections.emptyList()
                : newSimilarMoviePosterPaths;
    }

    /**
     * Returns the error message.
     *
     * @return the error message
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message.
     *
     * @param newErrorMessage the error message to set
     */
    public void setErrorMessage(final String newErrorMessage) {
        this.errorMessage = newErrorMessage;
    }
}
