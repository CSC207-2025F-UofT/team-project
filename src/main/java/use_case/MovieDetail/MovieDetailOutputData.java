package use_case.MovieDetail;

import java.util.Collections;
import java.util.List;

/**
 * Output data for the Movie Detail use case.
 * Holds the selected movie's details, streaming link, and lists of similar
 * movie attributes passed from the interactor to the presenter.
 */
public class MovieDetailOutputData {

    private final int movieID;
    private final String name;
    private final String description;
    private final int rating;
    private final String releaseDate;
    private final String posterPath;
    private final String netflixUrl;
    private final List<String> similarMovieNames;
    private final List<String> similarMovieDescriptions;
    private final List<Integer> similarMovieRatings;
    private final List<String> similarMovieReleaseDates;
    private final List<String> similarMoviePosterPaths;

    /**
     * Constructs a MovieDetailOutputData instance with basic movie fields,
     * defaulting the Netflix URL and similar movie lists to empty values.
     *
     * @param movieID     the unique identifier of the movie
     * @param name        the title of the movie
     * @param description the plot summary of the movie
     * @param rating      the rating score of the movie
     * @param releaseDate the release date string of the movie
     * @param posterPath  the poster image path of the movie
     */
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
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList()
        );
    }

    /**
     * Constructs a MovieDetailOutputData instance with full movie details and
     * similar movie collections, replacing null lists with empty lists.
     *
     * @param movieID                    the unique identifier of the movie
     * @param name                       the title of the movie
     * @param description                the plot summary of the movie
     * @param rating                     the rating score of the movie
     * @param releaseDate                the release date string of the movie
     * @param posterPath                 the poster image path of the movie
     * @param netflixUrl                 the Netflix URL for the movie
     * @param similarMovieNames          the list of similar movie titles
     * @param similarMovieDescriptions   the list of similar movie descriptions
     * @param similarMovieRatings        the list of similar movie ratings
     * @param similarMovieReleaseDates   the list of similar movie release dates
     * @param similarMoviePosterPaths    the list of similar movie poster paths
     */
    public MovieDetailOutputData(int movieID,
                                 String name,
                                 String description,
                                 int rating,
                                 String releaseDate,
                                 String posterPath,
                                 String netflixUrl,
                                 List<String> similarMovieNames,
                                 List<String> similarMovieDescriptions,
                                 List<Integer> similarMovieRatings,
                                 List<String> similarMovieReleaseDates,
                                 List<String> similarMoviePosterPaths) {
        this.movieID = movieID;
        this.name = name;
        this.description = description;
        this.rating = rating;
        this.releaseDate = releaseDate;
        this.posterPath = posterPath;
        this.netflixUrl = netflixUrl;
        this.similarMovieNames = similarMovieNames == null
                ? Collections.emptyList()
                : similarMovieNames;
        this.similarMovieDescriptions = similarMovieDescriptions == null
                ? Collections.emptyList()
                : similarMovieDescriptions;
        this.similarMovieRatings = similarMovieRatings == null
                ? Collections.emptyList()
                : similarMovieRatings;
        this.similarMovieReleaseDates = similarMovieReleaseDates == null
                ? Collections.emptyList()
                : similarMovieReleaseDates;
        this.similarMoviePosterPaths = similarMoviePosterPaths == null
                ? Collections.emptyList()
                : similarMoviePosterPaths;
    }

    /**
     * Returns the movie ID.
     *
     * @return the unique identifier of the movie
     */
    public int getMovieID() {
        return movieID;
    }

    /**
     * Returns the movie title.
     *
     * @return the name of the movie
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the movie description.
     *
     * @return the description of the movie
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the movie rating.
     *
     * @return the rating score of the movie
     */
    public int getRating() {
        return rating;
    }

    /**
     * Returns the movie release date.
     *
     * @return the release date of the movie
     */
    public String getReleaseDate() {
        return releaseDate;
    }

    /**
     * Returns the movie poster path.
     *
     * @return the poster path of the movie
     */
    public String getPosterPath() {
        return posterPath;
    }

    /**
     * Returns the Netflix URL for the movie.
     *
     * @return the Netflix link associated with the movie
     */
    public String getNetflixUrl() {
        return netflixUrl;
    }

    /**
     * Returns the list of similar movie names.
     *
     * @return list of titles for similar movies
     */
    public List<String> getSimilarMovieNames() {
        return similarMovieNames;
    }

    /**
     * Returns the list of similar movie descriptions.
     *
     * @return list of descriptions for similar movies
     */
    public List<String> getSimilarMovieDescriptions() {
        return similarMovieDescriptions;
    }

    /**
     * Returns the list of similar movie ratings.
     *
     * @return list of ratings for similar movies
     */
    public List<Integer> getSimilarMovieRatings() {
        return similarMovieRatings;
    }

    /**
     * Returns the list of similar movie release dates.
     *
     * @return list of release dates for similar movies
     */
    public List<String> getSimilarMovieReleaseDates() {
        return similarMovieReleaseDates;
    }

    /**
     * Returns the list of similar movie poster paths.
     *
     * @return list of poster paths for similar movies
     */
    public List<String> getSimilarMoviePosterPaths() {
        return similarMoviePosterPaths;
    }
}