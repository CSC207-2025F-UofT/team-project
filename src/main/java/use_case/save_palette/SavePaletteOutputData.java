package use_case.save_palette;

import java.util.List;

/**
 * Output Data for the Save Colour Palette Use Case.
 */
public class SavePaletteOutputData {

    private final List<String> colours;

    public SavePaletteOutputData(List<String> colours) {
        this.colours = colours;
    }

    public List<String> getColours() {
        return colours;
    }
}
