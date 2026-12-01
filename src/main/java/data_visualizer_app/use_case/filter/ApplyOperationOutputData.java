package data_visualizer_app.use_case.filter;

import java.util.List;

/**
 * The working set's contents after an operation, as plain data for the presenter.
 */
public class ApplyOperationOutputData {
    private final List<String> columnNames;
    private final List<List<Double>> rows;
    private final String message;

    public ApplyOperationOutputData(List<String> columnNames, List<List<Double>> rows, String message) {
        this.columnNames = columnNames;
        this.rows = rows;
        this.message = message;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }

    public List<List<Double>> getRows() {
        return rows;
    }

    public int getRowCount() {
        return rows.size();
    }

    public String getMessage() {
        return message;
    }
}
