package use_case.export_stats;

import use_case.view_profile.ViewProfileOutputData;

import java.io.IOException;

/**
 * Draws a stats card and saves it as an image file.
 */
public interface StatsImageExporter {

    /**
     * Draws the user's stats card and saves it as a PNG image.
     *
     * @param stats the user's stats
     * @param filePath where to save the image
     * @throws IOException if the image can't be saved
     */
    void export(ViewProfileOutputData stats, String filePath) throws IOException;
}
