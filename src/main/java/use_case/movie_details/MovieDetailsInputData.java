package use_case.movie_details;

public class MovieDetailsInputData {
    private final int movieId;

    public MovieDetailsInputData(int movieId) {
        this.movieId = movieId;
    }

    public int getMovieId() {
        return movieId;
    }
}
