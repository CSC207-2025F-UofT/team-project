package data_visualizer_app.use_case.export;

import java.awt.image.BufferedImage;

/**
 * Input data for the export use case.
 * Contains the pure data, target path, chart image, and export format.
 */
public class SaveDataInputData {

    /** The data container to be exported. */
    private final ExportData exportData;

    /** The path where the file will be saved. */
    private final String filePath;

    /** The chart image to be included (if applicable). */
    private final BufferedImage chartImage;

    /** The format to export (CSV, PDF, JPG). */
    private final ExportType exportType;

    /**
     * Constructs a new SaveDataInputData.
     *
     * @param exportData  the data container
     * @param filepath    the target save path
     * @param chartImage  the chart image
     * @param exportType  the export format
     */
    public SaveDataInputData(ExportData exportData, String filepath,
                             BufferedImage chartImage, ExportType exportType) {
        this.exportData = exportData;
        this.filePath = filepath;
        this.chartImage = chartImage;
        this.exportType = exportType;
    }

    /**
     * Gets the export data container.
     *
     * @return the export data
     */
    public ExportData getExportData() {
        return exportData;
    }

    /**
     * Gets the target save path.
     *
     * @return the file path
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * Gets the chart image.
     *
     * @return the chart image
     */
    public BufferedImage getChartImage() {
        return chartImage;
    }

    /**
     * Gets the export format.
     *
     * @return the export type
     */
    public ExportType getExportType() {
        return exportType;
    }
}
