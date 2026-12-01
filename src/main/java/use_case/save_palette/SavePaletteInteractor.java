package use_case.save_palette;

import entity.ColourPalette;
import entity.Project;

import java.util.List;

/**
 * The Save Colour Palette Interactor. Stores the generated colours in the open project's
 * ColourPalette, so they can be used for drawing. The project is kept in memory for now;
 * when Save Project is implemented, it will write the palette to a file with the rest of the project.
 */
public class SavePaletteInteractor implements SavePaletteInputBoundary {
    private final SavePaletteDataAccessInterface projectDataAccessObject;
    private final SavePaletteOutputBoundary savePalettePresenter;

    public SavePaletteInteractor(SavePaletteDataAccessInterface savePaletteDataAccessInterface,
                                 SavePaletteOutputBoundary savePaletteOutputBoundary) {
        this.projectDataAccessObject = savePaletteDataAccessInterface;
        this.savePalettePresenter = savePaletteOutputBoundary;
    }

    @Override
    public void execute(SavePaletteInputData savePaletteInputData) {
        final Project project = projectDataAccessObject.getCurrentProject();
        final List<String> colours = savePaletteInputData.getColours();

        if (project == null) {
            savePalettePresenter.prepareFailView("No project is open.");
        }
        else if (colours == null || colours.isEmpty()) {
            savePalettePresenter.prepareFailView("Generate a palette before saving it.");
        }
        else {
            final ColourPalette palette = project.getPalette();
            try {
                palette.generate(savePaletteInputData.getBaseColour(), savePaletteInputData.getSchemeType(),
                        colours);
            }
            catch (IllegalArgumentException ex) {
                savePalettePresenter.prepareFailView(ex.getMessage());
                return;
            }
            projectDataAccessObject.save(project);

            final SavePaletteOutputData savePaletteOutputData = new SavePaletteOutputData(palette.getColours());
            savePalettePresenter.prepareSuccessView(savePaletteOutputData);
        }
    }
}
