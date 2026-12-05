package use_case.Poster;

/**
 * Input Boundary for actions related to viewing a movie poster.
 */
public interface PosterInputBoundary {
    /**
     * Executes the view movie poster use case.
     * @param inputData the input data containing movie title and poster URL/path
     */
    void execute(PosterInputData inputData);
}