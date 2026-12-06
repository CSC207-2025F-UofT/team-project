package use_case.export_stats;

import java.io.IOException;

/** Draws a stats card and saves it as an image file. */
public interface StatsImageExporter {

    /**
     * Draws the user's stats card and saves it as a PNG image.
     *
     * @param stats the user's stats
     * @param filePath where to save the image
     * @throws IOException if the image can't be saved
     */
    void export(StatsCardData stats, String filePath) throws IOException;
}
