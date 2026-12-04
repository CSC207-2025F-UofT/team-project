package interface_adapter.colour_palette;

import use_case.save_palette.SavePaletteOutputBoundary;
import use_case.save_palette.SavePaletteOutputData;

/**
 * The Presenter for the Save Colour Palette Use Case. Puts the saved colours in the sidebar swatches
 * and closes the Create Colour Palette window.
 */
public class SavePalettePresenter implements SavePaletteOutputBoundary {

    private final ColourPaletteViewModel colourPaletteViewModel;

    public SavePalettePresenter(ColourPaletteViewModel colourPaletteViewModel) {
        this.colourPaletteViewModel = colourPaletteViewModel;
    }

    @Override
    public void prepareSuccessView(SavePaletteOutputData outputData) {
        final ColourPaletteState state = colourPaletteViewModel.getState();
        state.setSavedColours(outputData.getColours());
        state.setError(null);
        state.setMessage("Palette saved.");   // tells the dialog to close
        colourPaletteViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String error) {
        final ColourPaletteState state = colourPaletteViewModel.getState();
        state.setError(error);
        colourPaletteViewModel.notifyStateChanged();
    }
}
