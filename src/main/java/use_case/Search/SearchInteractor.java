package use_case.Search;


import entities.Movie;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;


/**
 * The Search use case Interactor.
 */
public class SearchInteractor implements SearchInputBoundary {
    /**
     * The SearchMovieDataAccessInterface.
     */
    private final SearchMovieDataAccessInterface searchDataAccessObject;

    /**
     * The SearchOutputBoundary.
     */
    private final SearchOutputBoundary searchPresenter;

    /**
     * Class constructor
     * @param searchDataAccessInterface the SearchMovieDataAccessInterface
     * @param searchOutputBoundary the SearchOutputBoundary (Presenter)
     */
    public SearchInteractor(
            final SearchMovieDataAccessInterface searchDataAccessInterface,
                            final SearchOutputBoundary searchOutputBoundary) {
        this.searchDataAccessObject = searchDataAccessInterface;
        this.searchPresenter = searchOutputBoundary;

    }

    /**
     * executes the core logic of use case using the input data passed in
     * @param searchInputData the input data
     */
    @Override
    public void execute(final SearchInputData searchInputData) {
        if ("".equals(searchInputData.getTitle())
                || searchInputData.getTitle().isBlank()) {
            searchPresenter.prepareFailView("Please enter a valid movie title");
        } else {
            final List<Movie> movies = getMovies(searchInputData);

            if (movies.isEmpty()) {
                searchPresenter.prepareFailView("No Movies Found!");
                return;
            }

            String[][] outputList = createOutputList(movies);
            final SearchOutputData searchOutputData =
                    new SearchOutputData(outputList);
            searchPresenter.prepareSuccessView(searchOutputData);
        }
    }

    /**
     * Takes the input data, retrieves the relevant movie
     * details from the DAO, and creates a List of Movie
     * from the retrieved data.
     * @param searchInputData the input data
     * @return a list of movies
     */
    @NotNull
    private List<Movie> getMovies(final SearchInputData searchInputData) {
        final List<String[]> movieDataOutput =
                searchDataAccessObject.getMovie(searchInputData.getTitle());
        final List<Movie> movies = new ArrayList<>();
        for (String[] movie: movieDataOutput) {
            movies.add(
                    new Movie(
                            movie[0],
                            movie[1],
                            movie[2],
                            Integer.parseInt(movie[3]), movie[4]));
        }
        return movies;
    }

    /**
     * converts the obtained list of movies, into appropriate String[][]
     * format to be so that it can effectively be converted into output data
     * @param movies a list of movies
     * @return a String[][] of the output list
     */
    @NotNull
    private static String[][] createOutputList(final List<Movie> movies) {
        String[][] outputList = new String[movies.size()][];
        int index = 0;
        for (Movie movie: movies) {
            outputList[index] = new String[] {
                    movie.getName(),
                    movie.getReleaseDate(),
                    movie.getPosterPath(),
                    String.valueOf(movie.getMovieID())};
            index++;
        }
        return outputList;
    }
}
