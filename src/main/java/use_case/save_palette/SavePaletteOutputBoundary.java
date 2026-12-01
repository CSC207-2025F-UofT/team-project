package use_case.save_palette;

/**
 * The Output Boundary for the Save Colour Palette Use Case.
 */
public interface SavePaletteOutputBoundary {

    /**
     * Prepares the success view for the Save Colour Palette Use Case.
     * @param outputData the output data
     */
    void prepareSuccessView(SavePaletteOutputData outputData);

    /**
     * Prepares the failure view for the Save Colour Palette Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
