package interface_adapter.colour_palette;

import use_case.generate_palette.GeneratePaletteInputBoundary;
import use_case.generate_palette.GeneratePaletteInputData;

/**
 * Controller for the Generate Colour Palette Use Case.
 */
public class GeneratePaletteController {
    private final GeneratePaletteInputBoundary generatePaletteUseCaseInteractor;

    public GeneratePaletteController(GeneratePaletteInputBoundary generatePaletteUseCaseInteractor) {
        this.generatePaletteUseCaseInteractor = generatePaletteUseCaseInteractor;
    }

    /**
     * Executes the Generate Colour Palette Use Case. Called when the user clicks Generate.
     * @param baseColour the base colour as a hex code, e.g. "#FFFFFF"
     * @param schemeType the scheme mode, e.g. "analogic"
     */
    public void execute(String baseColour, String schemeType) {
        final GeneratePaletteInputData generatePaletteInputData =
                new GeneratePaletteInputData(baseColour, schemeType);

        generatePaletteUseCaseInteractor.execute(generatePaletteInputData);
    }
}
