package data_visualizer_app.use_case.export;

import java.util.List;

/**
 * A pure data container used to pass the data across application layers.
 * This class prevents the View and Interface Adapter layers from directly depending
 * on the Entity or Data Access layers, strictly adhering to Clean Architecture principles.
 */

public class ExportData {

    /** The names of the columns to be exported. */
    private final List<String> columnNames;

    /** The rows of numerical data to be exported. */
    private final List<List<Double>> rows;

    /**
     * Constructs a new ExportData instance.
     *
     * @param columnNames the list of column headers
     * @param rows        the list of data rows, where each row is a list of doubles
     */
    public ExportData(List<String> columnNames, List<List<Double>> rows) {
        this.columnNames = columnNames;
        this.rows = rows;
    }

    /**
     * Retrieves the column names.
     *
     * @return a list of column headers
     */
    public List<String> getColumnNames() {
        return columnNames;
    }

    /**
     * Retrieves the data rows.
     *
     * @return a list of data rows
     */
    public List<List<Double>> getRows() {
        return rows;
    }
}

