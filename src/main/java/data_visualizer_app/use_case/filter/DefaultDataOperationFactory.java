package data_visualizer_app.use_case.filter;

import data_visualizer_app.entity.InvalidOperationException;
import data_visualizer_app.entity.operation.ComparisonOperator;
import data_visualizer_app.entity.operation.DataOperation;
import data_visualizer_app.entity.operation.LogTransformOperation;
import data_visualizer_app.entity.operation.SortDirection;
import data_visualizer_app.entity.operation.SortOperation;
import data_visualizer_app.entity.operation.ThresholdFilterOperation;

/**
 * Builds operations from requests, parsing their text parameters.
 * Adding a new operation means adding a case here; the interactor stays unchanged.
 */
public class DefaultDataOperationFactory implements DataOperationFactory {

    @Override
    public DataOperation create(ApplyOperationInputData inputData) {
        if (inputData.getOperationType() == null) {
            throw new InvalidOperationException("No operation selected.");
        }

        final String column = inputData.getColumn();
        switch (inputData.getOperationType()) {
            case THRESHOLD_FILTER:
                return new ThresholdFilterOperation(
                        column,
                        ComparisonOperator.fromSymbol(inputData.getParameter(ApplyOperationInputData.OPERATOR)),
                        parseNumber(inputData.getParameter(ApplyOperationInputData.VALUE)));
            case LOG_TRANSFORM:
                return new LogTransformOperation(column);
            case SORT:
                return new SortOperation(
                        column,
                        parseDirection(inputData.getParameter(ApplyOperationInputData.DIRECTION)));
            default:
                throw new InvalidOperationException("Unsupported operation: " + inputData.getOperationType());
        }
    }

    private static double parseNumber(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidOperationException("A comparison value is required.");
        }
        final double value;
        try {
            value = Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidOperationException("'" + text + "' is not a valid number.");
        }
        if (!Double.isFinite(value)) {
            throw new InvalidOperationException("'" + text + "' is not a finite number.");
        }
        return value;
    }

    private static SortDirection parseDirection(String text) {
        if ("ascending".equalsIgnoreCase(text)) {
            return SortDirection.ASCENDING;
        }
        if ("descending".equalsIgnoreCase(text)) {
            return SortDirection.DESCENDING;
        }
        throw new InvalidOperationException("Sort direction must be 'ascending' or 'descending'.");
    }
}
