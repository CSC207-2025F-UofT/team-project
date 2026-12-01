package data_visualizer_app.interface_adapter.filter;

import java.util.Collections;
import java.util.List;

/**
 * Everything the filter view displays.
 */
public class FilterState {
    private final List<String> columnNames;
    private final List<List<Double>> rows;
    private final String message;
    private final boolean success;

    /** Creates the state for when no data has been loaded. */
    public FilterState() {
        this(Collections.emptyList(), Collections.emptyList(), "", true);
    }

    public FilterState(List<String> columnNames, List<List<Double>> rows, String message, boolean success) {
        this.columnNames = columnNames;
        this.rows = rows;
        this.message = message;
        this.success = success;
    }

    public List<String> getColumnNames() {
        return columnNames;
    }

    public List<List<Double>> getRows() {
        return rows;
    }

    public String getMessage() {
        return message;
    }

    public boolean isSuccess() {
        return success;
    }
}
