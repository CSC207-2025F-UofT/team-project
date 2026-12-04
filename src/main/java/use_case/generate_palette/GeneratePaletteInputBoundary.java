package use_case.generate_palette;

/**
 * Input Boundary for the Generate Colour Palette Use Case.
 */
public interface GeneratePaletteInputBoundary {

    /**
     * Executes the Generate Colour Palette Use Case.
     * @param generatePaletteInputData the input data for this use case
     */
    void execute(GeneratePaletteInputData generatePaletteInputData);
}
