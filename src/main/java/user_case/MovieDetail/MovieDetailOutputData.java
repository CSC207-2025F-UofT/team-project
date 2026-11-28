package user_case.MovieDetail;

import java.util.Collections;
import java.util.List;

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
        this.similarMovieNames = similarMovieNames == null ? Collections.emptyList() : similarMovieNames;
        this.similarMovieDescriptions = similarMovieDescriptions == null
                ? Collections.emptyList()
                : similarMovieDescriptions;
        this.similarMovieRatings = similarMovieRatings == null ? Collections.emptyList() : similarMovieRatings;
        this.similarMovieReleaseDates = similarMovieReleaseDates == null
                ? Collections.emptyList()
                : similarMovieReleaseDates;
        this.similarMoviePosterPaths = similarMoviePosterPaths == null
                ? Collections.emptyList()
                : similarMoviePosterPaths;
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

    public List<String> getSimilarMovieNames() {
        return similarMovieNames;
    }

    public List<String> getSimilarMovieDescriptions() {
        return similarMovieDescriptions;
    }

    public List<Integer> getSimilarMovieRatings() {
        return similarMovieRatings;
    }

    public List<String> getSimilarMovieReleaseDates() {
        return similarMovieReleaseDates;
    }

    public List<String> getSimilarMoviePosterPaths() {
        return similarMoviePosterPaths;
    }
}