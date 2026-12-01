package use_case.generate_palette;

import java.util.List;

/**
 * DAO interface for the Generate Colour Palette Use Case.
 */
public interface GeneratePaletteDataAccessInterface {

    /**
     * Gets colours that form a scheme around the base colour.
     * @param baseColour the base colour as a hex code, e.g. "#3366CC"
     * @param schemeType the scheme mode, e.g. "analogic"
     * @param count how many colours to return
     * @return the generated colours as hex codes like "#3366CC"
     * @throws RuntimeException if the colours can't be fetched
     */
    List<String> getScheme(String baseColour, String schemeType, int count);
}
