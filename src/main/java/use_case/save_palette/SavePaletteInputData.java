package use_case.save_palette;

import java.util.List;

/**
 * The Input Data for the Save Colour Palette Use Case.
 */
public class SavePaletteInputData {

    private final String baseColour;
    private final String schemeType;
    private final List<String> colours;

    public SavePaletteInputData(String baseColour, String schemeType, List<String> colours) {
        this.baseColour = baseColour;
        this.schemeType = schemeType;
        this.colours = colours;
    }

    String getBaseColour() {
        return baseColour;
    }

    String getSchemeType() {
        return schemeType;
    }

    List<String> getColours() {
        return colours;
    }
}
