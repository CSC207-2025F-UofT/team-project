package data_visualizer_app.entity.operation;

import data_visualizer_app.entity.DataTable;

import java.util.ArrayList;
import java.util.List;

/**
 * Keeps only the rows whose value in a column satisfies a comparison, e.g. {@code x > 2}.
 */
public class ThresholdFilterOperation implements DataOperation {
    private final String column;
    private final ComparisonOperator operator;
    private final double value;

    public ThresholdFilterOperation(String column, ComparisonOperator operator, double value) {
        this.column = column;
        this.operator = operator;
        this.value = value;
    }

    @Override
    public DataTable apply(DataTable input) {
        final int columnIndex = input.indexOf(column);

        final List<List<Double>> keptRows = new ArrayList<>();
        for (List<Double> row : input.getRows()) {
            if (operator.test(row.get(columnIndex), value)) {
                keptRows.add(row);
            }
        }
        return new DataTable(input.getColumnNames(), keptRows);
    }
}
