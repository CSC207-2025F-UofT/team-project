package interface_adapter.colour_palette;

import use_case.save_palette.SavePaletteInputBoundary;
import use_case.save_palette.SavePaletteInputData;

import java.util.List;

/**
 * Controller for the Save Colour Palette Use Case.
 */
public class SavePaletteController {
    private final SavePaletteInputBoundary savePaletteUseCaseInteractor;

    public SavePaletteController(SavePaletteInputBoundary savePaletteUseCaseInteractor) {
        this.savePaletteUseCaseInteractor = savePaletteUseCaseInteractor;
    }

    /**
     * Executes the Save Colour Palette Use Case. Called by the View when the user clicks Save Palette.
     * @param baseColour the base colour the palette was generated from
     * @param schemeType the scheme the palette was generated with
     * @param colours the generated colours, as hex codes
     */
    public void execute(String baseColour, String schemeType, List<String> colours) {
        final SavePaletteInputData savePaletteInputData = new SavePaletteInputData(baseColour, schemeType, colours);

        savePaletteUseCaseInteractor.execute(savePaletteInputData);
    }
}
