package use_case.generate_palette;

import java.util.List;

/**
 * The Generate Colour Palette Interactor. Validates the base colour and scheme, gets the
 * matching colours, and sends them to the presenter to show as a preview (nothing is saved yet).
 */
public class GeneratePaletteInteractor implements GeneratePaletteInputBoundary {

    public static final List<String> SCHEME_TYPES = List.of(
            "monochrome", "monochrome-dark", "monochrome-light", "analogic",
            "complement", "analogic-complement", "triad", "quad");

    public static final int COLOUR_COUNT = 6;

    private final GeneratePaletteDataAccessInterface colourSchemeDataAccessObject;
    private final GeneratePaletteOutputBoundary generatePalettePresenter;

    public GeneratePaletteInteractor(GeneratePaletteDataAccessInterface generatePaletteDataAccessInterface,
                                     GeneratePaletteOutputBoundary generatePaletteOutputBoundary) {
        this.colourSchemeDataAccessObject = generatePaletteDataAccessInterface;
        this.generatePalettePresenter = generatePaletteOutputBoundary;
    }

    @Override
    public void execute(GeneratePaletteInputData generatePaletteInputData) {
        final String baseColour = generatePaletteInputData.getBaseColour();
        final String schemeType = generatePaletteInputData.getSchemeType();

        if (baseColour == null || !baseColour.trim().matches("#[0-9A-Fa-f]{6}")) {
            generatePalettePresenter.prepareFailView("Base colour must be a hex code like #FFFFFF.");
        }
        else if (schemeType == null || !SCHEME_TYPES.contains(schemeType)) {
            generatePalettePresenter.prepareFailView("Please choose a scheme type.");
        }
        else {
            final String base = baseColour.trim().toUpperCase();
            try {
                final List<String> colours = colourSchemeDataAccessObject.getScheme(base, schemeType, COLOUR_COUNT);
                if (colours.isEmpty()) {
                    generatePalettePresenter.prepareFailView("No colours were returned. Please try again.");
                }
                else {
                    final GeneratePaletteOutputData generatePaletteOutputData =
                            new GeneratePaletteOutputData(base, schemeType, colours);
                    generatePalettePresenter.prepareSuccessView(generatePaletteOutputData);
                }
            }
            catch (RuntimeException ex) {
                generatePalettePresenter.prepareFailView(
                        "Couldn't reach The Color API. Check your internet connection and try again.");
            }
        }
    }
}
