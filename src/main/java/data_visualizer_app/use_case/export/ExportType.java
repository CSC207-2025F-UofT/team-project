package data_visualizer_app.use_case.export;

/**
 * Defines the available formats for exporting data and charts.
 */
public enum ExportType {
    /** Export as a plain CSV data table. */
    CSV_DATA,

    /** Export as a PDF containing both the data table and the chart. */
    PDF_WITH_CHART,

    /** Export only the chart as a JPG image. */
    JPG_CHART_ONLY
}
