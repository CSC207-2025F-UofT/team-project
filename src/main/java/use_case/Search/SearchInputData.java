package use_case.Search;

/**
 * The input data for the Search Use Case.
 */
public class SearchInputData {

    /**
     * The title of the movie
     */
    private final String title;

    /**
     * Takes in user data and converts into input data.
     * @param movieTitle the user inputted "title"
     */
    public SearchInputData(final String movieTitle) {
        this.title = movieTitle;
    }

    /**
     * Getter method to return the store movie title.
     * @return the title of the movie
     */
    String getTitle() {
        return title;
    }

}
