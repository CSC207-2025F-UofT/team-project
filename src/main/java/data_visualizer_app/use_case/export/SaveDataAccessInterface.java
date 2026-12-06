package data_visualizer_app.use_case.export;

import data_visualizer_app.entity.DataTable;

import java.util.List;
import java.awt.image.BufferedImage;

/**
 * Data access interface for exporting data and charts to files.
 */
public interface SaveDataAccessInterface {

    /**
     * Saves the data table as a CSV file.
     *
     * @param dataTable the entity containing column headers and data rows
     * @param filepath  where to save the file
     */
    void saveCsv(DataTable dataTable, String filepath);

    /**
     * Saves the chart image as a JPG file.
     *
     * @param chartImage the chart image
     * @param filepath   where to save the file
     */
    void saveJpg(BufferedImage chartImage, String filepath);

    /**
     * Saves the data table and chart image as a PDF file.
     *
     * @param dataTable  the entity containing column headers and data rows
     * @param chartImage the chart image
     * @param filepath   where to save the file
     */
    void savePdf(DataTable dataTable,
                 BufferedImage chartImage, String filepath);
}
