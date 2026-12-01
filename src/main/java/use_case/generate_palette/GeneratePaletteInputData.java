package use_case.generate_palette;

/**
 * The Input Data for the Generate Colour Palette Use Case.
 */
public class GeneratePaletteInputData {

    private final String baseColour;
    private final String schemeType;

    /**
     * @param baseColour the base colour as a hex code, e.g. "#3366CC"
     * @param schemeType the scheme mode, e.g. "analogic"
     */
    public GeneratePaletteInputData(String baseColour, String schemeType) {
        this.baseColour = baseColour;
        this.schemeType = schemeType;
    }

    String getBaseColour() {
        return baseColour;
    }

    String getSchemeType() {
        return schemeType;
    }
}
