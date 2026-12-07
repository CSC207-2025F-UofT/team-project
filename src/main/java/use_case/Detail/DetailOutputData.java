package use_case.Detail;

import java.util.Collections;
import java.util.List;

/**
 * Output data for the Movie Detail use case.
 * Holds the selected movie's details, streaming link, and lists of similar
 * movie attributes passed from the interactor to the presenter.
 */
public class DetailOutputData {

    /** The unique identifier of the movie. */
    private final int movieID;

    /** The title of the movie. */
    private final String name;

    /** The plot summary of the movie. */
    private final String description;

    /** The rating score of the movie. */
    private final int rating;

    /** The release date string of the movie. */
    private final String releaseDate;

    /** The poster image path of the movie. */
    private final String posterPath;

    /** The Netflix URL for the movie. */
    private final String netflixUrl;

    /** The list of similar movie titles. */
    private final List<String> similarMovieNames;

    /** The list of similar movie descriptions. */
    private final List<String> similarMovieDescriptions;

    /** The list of similar movie ratings. */
    private final List<Integer> similarMovieRatings;

    /** The list of similar movie release dates. */
    private final List<String> similarMovieReleaseDates;

    /** The list of similar movie poster paths. */
    private final List<String> similarMoviePosterPaths;

    /**
     * Constructs a DetailOutputData instance with basic movie fields,
     * defaulting the Netflix URL and similar movie lists to empty values.
     *
     * @param inputMovieID the unique identifier of the movie
     * @param inputName the title of the movie
     * @param inputDescription the plot summary of the movie
     * @param inputRating the rating score of the movie
     * @param inputReleaseDate the release date string of the movie
     * @param inputPosterPath the poster image path of the movie
     */
    public DetailOutputData(final int inputMovieID,
                            final String inputName,
                            final String inputDescription,
                            final int inputRating,
                            final String inputReleaseDate,
                            final String inputPosterPath) {
        this(
                inputMovieID,
                inputName,
                inputDescription,
                inputRating,
                inputReleaseDate,
                inputPosterPath,
                new ExtraMovieDetails(
                        "https://www.netflix.com",
                        Collections.emptyList(),
                        Collections.emptyList(),
                        Collections.emptyList(),
                        Collections.emptyList(),
                        Collections.emptyList()
                )
        );
    }

    /**
     * Constructs a DetailOutputData instance with full movie details and
     * similar movie collections.
     *
     * @param inputMovieID the unique identifier of the movie
     * @param inputName the title of the movie
     * @param inputDescription the plot summary of the movie
     * @param inputRating the rating score of the movie
     * @param inputReleaseDate the release date string of the movie
     * @param inputPosterPath the poster image path of the movie
     * @param extraDetails streaming link and similar movie lists
     */
    public DetailOutputData(final int inputMovieID,
                            final String inputName,
                            final String inputDescription,
                            final int inputRating,
                            final String inputReleaseDate,
                            final String inputPosterPath,
                            final ExtraMovieDetails extraDetails) {
        this.movieID = inputMovieID;
        this.name = inputName;
        this.description = inputDescription;
        this.rating = inputRating;
        this.releaseDate = inputReleaseDate;
        this.posterPath = inputPosterPath;
        this.netflixUrl = extraDetails.netflixUrl;
        this.similarMovieNames = extraDetails.similarMovieNames;
        this.similarMovieDescriptions = extraDetails.similarMovieDescriptions;
        this.similarMovieRatings = extraDetails.similarMovieRatings;
        this.similarMovieReleaseDates = extraDetails.similarMovieReleaseDates;
        this.similarMoviePosterPaths = extraDetails.similarMoviePosterPaths;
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

    /**
     * Holds streaming link and similar movie collections to keep constructor
     * parameter count within Checkstyle limits.
     */
    public static class ExtraMovieDetails {

        /** The Netflix URL for the movie. */
        private final String netflixUrl;

        /** The list of similar movie titles. */
        private final List<String> similarMovieNames;

        /** The list of similar movie descriptions. */
        private final List<String> similarMovieDescriptions;

        /** The list of similar movie ratings. */
        private final List<Integer> similarMovieRatings;

        /** The list of similar movie release dates. */
        private final List<String> similarMovieReleaseDates;

        /** The list of similar movie poster paths. */
        private final List<String> similarMoviePosterPaths;

        /**
         * Constructs an ExtraMovieDetails instance.
         *
         * @param inputNetflixUrl the Netflix URL for the movie
         * @param inputNames the list of similar movie titles
         * @param inputDescriptions the list of similar movie descriptions
         * @param inputRatings the list of similar movie ratings
         * @param inputReleaseDates the list of similar movie release dates
         * @param inputPosterPaths the list of similar movie poster paths
         */
        public ExtraMovieDetails(final String inputNetflixUrl,
                                 final List<String> inputNames,
                                 final List<String> inputDescriptions,
                                 final List<Integer> inputRatings,
                                 final List<String> inputReleaseDates,
                                 final List<String> inputPosterPaths) {
            this.netflixUrl = inputNetflixUrl;
            this.similarMovieNames = safeList(inputNames);
            this.similarMovieDescriptions = safeList(inputDescriptions);
            this.similarMovieRatings = safeList(inputRatings);
            this.similarMovieReleaseDates = safeList(inputReleaseDates);
            this.similarMoviePosterPaths = safeList(inputPosterPaths);
        }

        private static <T> List<T> safeList(final List<T> list) {
            if (list == null) {
                return Collections.emptyList();
            }
            return list;
        }
    }
}
