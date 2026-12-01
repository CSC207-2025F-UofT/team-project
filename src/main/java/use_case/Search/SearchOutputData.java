package use_case.Search;


import entities.Movie;

import java.util.List;

/**
 * Output Data for the Search Use Case.
 */
public class SearchOutputData {


    private final String[][] outputList;

    /**
     * Class constructor - stores the output movie data in the form of
     * an array of String arrays with each inner array having these
     * values: {movie title, description, movie title, release date, poster path, movie ID}
     * @param outputList the output data for search use case
     */
    public SearchOutputData(String[][] outputList) {
        this.outputList = outputList;
    }

    /**
     * returns the outputList value
     */
    public String[][] getOutputList(){return outputList;}
}

