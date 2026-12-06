package data_visualizer_app.interface_adapter.filter;

import data_visualizer_app.use_case.filter.ApplyOperationInputBoundary;
import data_visualizer_app.use_case.filter.ApplyOperationInputData;
import data_visualizer_app.use_case.filter.OperationType;

import java.util.HashMap;
import java.util.Map;

/**
 * Turns the user's selections into requests for the filter use case.
 * Values are passed on as typed; the use case validates them.
 */
public class FilterController {
    private final ApplyOperationInputBoundary interactor;

    public FilterController(ApplyOperationInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void filter(String column, String operator, String value) {
        final Map<String, String> parameters = new HashMap<>();
        parameters.put(ApplyOperationInputData.OPERATOR, operator);
        parameters.put(ApplyOperationInputData.VALUE, value);
        interactor.execute(new ApplyOperationInputData(OperationType.THRESHOLD_FILTER, column, parameters));
    }

    public void logTransform(String column) {
        interactor.execute(new ApplyOperationInputData(OperationType.LOG_TRANSFORM, column, new HashMap<>()));
    }

    public void loadCurrentData() {
        interactor.loadCurrentData();
    }

    public void switchToGraphView() {
        interactor.switchToGraphView();
    }

    public void sort(String column, String direction) {
        final Map<String, String> parameters = new HashMap<>();
        parameters.put(ApplyOperationInputData.DIRECTION, direction);
        interactor.execute(new ApplyOperationInputData(OperationType.SORT, column, parameters));
    }
}
