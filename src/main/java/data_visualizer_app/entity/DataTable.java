package data_visualizer_app.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * An immutable table of numeric data with named columns.
 * Every row has exactly one value per column.
 */
public final class DataTable {
    private final List<String> columnNames;
    private final List<List<Double>> rows;

    public DataTable(List<String> columnNames, List<List<Double>> rows) {
        this.columnNames = Collections.unmodifiableList(new ArrayList<>(columnNames));

        final List<List<Double>> rowsCopy = new ArrayList<>();
        for (List<Double> row : rows) {
            if (row.size() != columnNames.size()) {
                throw new IllegalArgumentException("Every row must have " + columnNames.size() + " values.");
            }
            rowsCopy.add(Collections.unmodifiableList(new ArrayList<>(row)));
        }
        this.rows = Collections.unmodifiableList(rowsCopy);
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

    public boolean isEmpty() {
        return rows.isEmpty();
    }

    /**
     * Returns the position of the given column.
     *
     * @throws InvalidOperationException if the column does not exist
     */
    public int indexOf(String columnName) {
        final int index = columnNames.indexOf(columnName);
        if (index < 0) {
            throw new InvalidOperationException("Column '" + columnName + "' does not exist.");
        }
        return index;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof DataTable)) {
            return false;
        }
        final DataTable that = (DataTable) other;
        return columnNames.equals(that.columnNames) && rows.equals(that.rows);
    }

    @Override
    public int hashCode() {
        return Objects.hash(columnNames, rows);
    }

    @Override
    public String toString() {
        return "DataTable" + columnNames + rows;
    }
}
