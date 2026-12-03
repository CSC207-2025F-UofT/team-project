package use_case.Search;

/**
 * The input data for the Search Use Case.
 */
public class SearchInputData {

    private final String title;

    /**
     * Takes in user data and converts into input data.
     * @param title the user inputted "title"
     */
    public SearchInputData(String title) {
        this.title = title;
    }

    /**
     * Getter method to return the store movie title.
     */
    String getTitle() {
        return title;
    }

}
