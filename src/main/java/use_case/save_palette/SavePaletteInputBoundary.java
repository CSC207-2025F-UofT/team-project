package use_case.save_palette;

/**
 * Input Boundary for the Save Colour Palette Use Case.
 */
public interface SavePaletteInputBoundary {

    /**
     * Executes the Save Colour Palette Use Case.
     * @param savePaletteInputData the input data for this use case
     */
    void execute(SavePaletteInputData savePaletteInputData);
}
