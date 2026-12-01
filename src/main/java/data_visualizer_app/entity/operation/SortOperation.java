package data_visualizer_app.entity.operation;

import data_visualizer_app.entity.DataTable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Reorders rows by the values in a column. Rows with equal values keep their relative order.
 */
public class SortOperation implements DataOperation {
    private final String column;
    private final SortDirection direction;

    public SortOperation(String column, SortDirection direction) {
        this.column = column;
        this.direction = direction;
    }

    @Override
    public DataTable apply(DataTable input) {
        final int columnIndex = input.indexOf(column);

        Comparator<List<Double>> byColumn = Comparator.comparing(row -> row.get(columnIndex));
        if (direction == SortDirection.DESCENDING) {
            byColumn = byColumn.reversed();
        }

        final List<List<Double>> sortedRows = new ArrayList<>(input.getRows());
        sortedRows.sort(byColumn);
        return new DataTable(input.getColumnNames(), sortedRows);
    }
}
