package interface_adapter.colour_palette;

import use_case.generate_palette.GeneratePaletteOutputBoundary;
import use_case.generate_palette.GeneratePaletteOutputData;

/**
 * The Presenter for the Generate Colour Palette Use Case.
 */
public class GeneratePalettePresenter implements GeneratePaletteOutputBoundary {

    private final ColourPaletteViewModel colourPaletteViewModel;

    public GeneratePalettePresenter(ColourPaletteViewModel colourPaletteViewModel) {
        this.colourPaletteViewModel = colourPaletteViewModel;
    }

    @Override
    public void prepareSuccessView(GeneratePaletteOutputData outputData) {
        final ColourPaletteState state = colourPaletteViewModel.getState();
        state.setBaseColour(outputData.getBaseColour());
        state.setSchemeType(outputData.getSchemeType());
        state.setPreviewColours(outputData.getColours());
        state.setError(null);
        state.setMessage(null);
        colourPaletteViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final ColourPaletteState state = colourPaletteViewModel.getState();
        state.setError(error);
        colourPaletteViewModel.notifyStateChanged();
    }
}
