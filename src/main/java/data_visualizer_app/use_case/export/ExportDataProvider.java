package data_visualizer_app.use_case.export;

/**
 * Interface to provide exportable data.
 * Acts as a boundary to keep View/Controller away from Entity and Data Access implementations.
 */

public interface ExportDataProvider {

    /**
     * Retrieves the exportable data.
     *
     * @return an ExportData container holding the column names and data rows
     */
    ExportData getExportData();
}
