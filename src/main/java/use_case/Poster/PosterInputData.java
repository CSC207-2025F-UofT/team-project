package use_case.Poster;

/**
 * Input Data for the View Movie Poster Use Case.
 */
public class PosterInputData {
    private final String movieTitle;
    private final String posterPath;

    public PosterInputData(String movieTitle, String posterPath) {
        this.movieTitle = movieTitle;
        this.posterPath = posterPath;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public String getPosterPath() {
        return posterPath;
    }
}