package interface_adapter.Search;

/**
 * The state for the Search View Model.
 */
public class SearchState {
    private String[][] outputMovieData;
    private String searchError;
    private String title = "";

    /**
     * Returns the output data.
     */
    public String[][] getOutputMovieData() {
        return outputMovieData;
    }

    /**
     * Returns the error message.
     */
    public String getSearchError() {
        return searchError;
    }

    /**
     * Sets the error message.
     */
    public void setTitleError(String titleError) {
        this.searchError = titleError;
    }

    /**
     * Returns the title.
     */
    public String getTitle() { return title;}

    /**
     * Sets the title.
     */
    public void setTitle(String title) { this.title = title;}

    /**
     * Stores the output data.
     */
    public void setOutputMovieData(String[][] outputMovieData) {
        this.outputMovieData = outputMovieData;
    }

}
