package data_visualizer_app.use_case.filter;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.InvalidOperationException;
import data_visualizer_app.entity.WorkingSet;
import data_visualizer_app.entity.operation.DataOperation;

/**
 * Applies one operation to the working set. A failed operation leaves the
 * working set unchanged.
 */
public class ApplyOperationInteractor implements ApplyOperationInputBoundary {
    private final WorkingSetDataAccessInterface dataAccessObject;
    private final DataOperationFactory operationFactory;
    private final ApplyOperationOutputBoundary presenter;

    public ApplyOperationInteractor(WorkingSetDataAccessInterface dataAccessObject,
                                    DataOperationFactory operationFactory,
                                    ApplyOperationOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.operationFactory = operationFactory;
        this.presenter = presenter;
    }

    @Override
    public void execute(ApplyOperationInputData inputData) {
        final WorkingSet workingSet = dataAccessObject.getWorkingSet();
        if (workingSet == null) {
            presenter.prepareFailView("No dataset loaded.");
            return;
        }

        final DataTable result;
        try {
            final DataOperation operation = operationFactory.create(inputData);
            result = operation.apply(workingSet.getData());
        } catch (InvalidOperationException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        workingSet.setData(result);
        dataAccessObject.saveWorkingSet(workingSet);
        presenter.prepareSuccessView(toOutputData(result));
    }

    private static ApplyOperationOutputData toOutputData(DataTable table) {
        final String message;
        if (table.isEmpty()) {
            message = "No matching records found.";
        } else {
            message = "Operation applied: " + table.getRowCount() + " rows.";
        }
        return new ApplyOperationOutputData(table.getColumnNames(), table.getRows(), message);
    }
}
