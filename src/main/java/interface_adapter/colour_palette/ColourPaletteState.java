package interface_adapter.colour_palette;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The state for the Colour Palette View Model.
 */
public class ColourPaletteState {
    // What the user picked in the palette dialog
    private String baseColour = "#3366CC";
    private String schemeType = "analogic";

    // Colours from the last Generate, shown as a preview (not saved yet)
    private List<String> previewColours = new ArrayList<>();

    // Colours saved to the project, shown in the sidebar and used for drawing
    private List<String> savedColours = new ArrayList<>();

    private String error;
    private String message;

    public String getBaseColour() {
        return baseColour;
    }

    public void setBaseColour(String baseColour) {
        this.baseColour = baseColour;
    }

    public String getSchemeType() {
        return schemeType;
    }

    public void setSchemeType(String schemeType) {
        this.schemeType = schemeType;
    }

    public List<String> getPreviewColours() {
        return Collections.unmodifiableList(previewColours);
    }

    public void setPreviewColours(List<String> previewColours) {
        this.previewColours = new ArrayList<>(previewColours);
    }

    public List<String> getSavedColours() {
        return Collections.unmodifiableList(savedColours);
    }

    public void setSavedColours(List<String> savedColours) {
        this.savedColours = new ArrayList<>(savedColours);
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
