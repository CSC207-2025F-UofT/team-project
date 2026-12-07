package use_case.Search;


/**
 * Output Data for the Search Use Case.
 */
public class SearchOutputData {


    /**
     * the output list
     */
    private final String[][] outputList;

    /**
     * Class constructor - stores the output movie data in the form of
     * an array of String arrays with each inner array having these
     * values: {movie title, description, movie title,
     * release date, poster path, movie ID}
     * @param newOutputList the output data for search use case
     */
    public SearchOutputData(final String[][] newOutputList) {
        this.outputList = newOutputList;
    }

    /**
     * returns the outputList value
     * @return the output list
     */
    public String[][] getOutputList() {
        return outputList;
    }
}


