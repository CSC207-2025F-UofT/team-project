package use_case.generate_palette;

/**
 * The Output Boundary for the Generate Colour Palette Use Case.
 */
public interface GeneratePaletteOutputBoundary {

    /**
     * Prepares the success view for the Generate Colour Palette Use Case.
     * @param outputData the output data
     */
    void prepareSuccessView(GeneratePaletteOutputData outputData);

    /**
     * Prepares the failure view for the Generate Colour Palette Use Case.
     * @param errorMessage the explanation of the failure
     */
    void prepareFailView(String errorMessage);
}
