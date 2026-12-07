package interface_adapter.search;

/**
 * The state for the Search View Model.
 */
public class SearchState {

    /**
     * the outputMovieData
     */
    private String[][] outputMovieData;

    /**
     * the search error
     */
    private String searchError;

    /**
     * the title
     */
    private String title = "";

    /**
     * Returns the output data.
     * @return the output data
     */
    public String[][] getOutputMovieData() {
        return outputMovieData;
    }

    /**
     * Returns the error message.
     * @return the search error
     */
    public String getSearchError() {
        return searchError;
    }

    /**
     * Sets the error message.
     * @param newTitleError the search error
     */
    public void setTitleError(final String newTitleError) {
        this.searchError = newTitleError;
    }

    /**
     * Returns the title.
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title.
     * @param newTitle the title
     */
    public void setTitle(final String newTitle) {
        this.title = newTitle; }

    /**
     * Stores the output data.
     * @param newOutputMovieData the output movie data
     */
    public void setOutputMovieData(final String[][] newOutputMovieData) {
        this.outputMovieData = newOutputMovieData;
    }

}
