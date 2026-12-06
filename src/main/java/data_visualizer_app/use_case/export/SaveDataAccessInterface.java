package data_visualizer_app.use_case.export;

import java.util.List;
import java.awt.image.BufferedImage;

/**
 * Data access interface for exporting data and charts to files.
 */
public interface SaveDataAccessInterface {

    /**
     * Saves the data table as a CSV file.
     *
     * @param columnNames the column headers
     * @param rows        the data rows
     * @param filepath    where to save the file
     */
    void saveCsv(List<String> columnNames, List<List<Double>> rows, String filepath);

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
     * @param columnNames the column headers
     * @param rows        the data rows
     * @param chartImage  the chart image
     * @param filepath    where to save the file
     */
    void savePdf(List<String> columnNames, List<List<Double>> rows,
                 BufferedImage chartImage, String filepath);
}
