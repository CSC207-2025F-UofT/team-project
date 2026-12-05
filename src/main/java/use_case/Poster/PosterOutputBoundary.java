package use_case.Poster;

/**
 * Output Boundary for the View Movie Poster Use Case.
 */
public interface PosterOutputBoundary {
    /**
     * Prepares the view with the retrieved poster (or fallback placeholder).
     * @param outputData the output data containing the image
     */
    void preparePosterView(PosterOutputData outputData);
}