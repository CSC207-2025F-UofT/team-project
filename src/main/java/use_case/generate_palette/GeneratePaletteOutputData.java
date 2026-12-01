package use_case.generate_palette;

import java.util.List;

/**
 * Output Data for the Generate Colour Palette Use Case.
 */
public class GeneratePaletteOutputData {

    private final String baseColour;
    private final String schemeType;
    private final List<String> colours;

    public GeneratePaletteOutputData(String baseColour, String schemeType, List<String> colours) {
        this.baseColour = baseColour;
        this.schemeType = schemeType;
        this.colours = colours;
    }

    public String getBaseColour() {
        return baseColour;
    }

    public String getSchemeType() {
        return schemeType;
    }

    public List<String> getColours() {
        return colours;
    }
}
