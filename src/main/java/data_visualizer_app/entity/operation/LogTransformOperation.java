package data_visualizer_app.entity.operation;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.InvalidOperationException;

import java.util.ArrayList;
import java.util.List;

/**
 * Replaces every value in a column with its natural logarithm.
 * All values in the column must be positive.
 */
public class LogTransformOperation implements DataOperation {
    private final String column;

    public LogTransformOperation(String column) {
        this.column = column;
    }

    @Override
    public DataTable apply(DataTable input) {
        final int columnIndex = input.indexOf(column);

        final List<List<Double>> transformedRows = new ArrayList<>();
        for (List<Double> row : input.getRows()) {
            final double original = row.get(columnIndex);
            if (original <= 0) {
                throw new InvalidOperationException(
                        "Cannot apply log to column '" + column + "': it contains the non-positive value " + original + ".");
            }
            final List<Double> newRow = new ArrayList<>(row);
            newRow.set(columnIndex, Math.log(original));
            transformedRows.add(newRow);
        }
        return new DataTable(input.getColumnNames(), transformedRows);
    }
}
