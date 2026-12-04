package data_visualizer_app.use_case.data_to_visualization;

import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.InvalidOperationException;
import data_visualizer_app.entity.WorkingSet;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns two columns of the current data into (x, y) points for a scatter plot.
 */
public class DataToVisualizationInteractor implements DataToVisualizationInputBoundary {
    private final DataToVisualizationDataAccessInterface dataAccessObject;
    private final DataToVisualizationOutputBoundary presenter;

    public DataToVisualizationInteractor(DataToVisualizationDataAccessInterface dataAccessObject,
                                         DataToVisualizationOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(DataToVisualizationInputData inputData) {
        final WorkingSet workingSet = dataAccessObject.getWorkingSet();
        if (workingSet == null || workingSet.getData() == null) {
            presenter.prepareFailView("No dataset loaded.");
            return;
        }

        final DataTable table = workingSet.getData();
        if (table.isEmpty()) {
            presenter.prepareFailView("The dataset has no rows to plot.");
            return;
        }

        final int xIndex;
        final int yIndex;
        try {
            xIndex = table.indexOf(inputData.getXColumn());
            yIndex = table.indexOf(inputData.getYColumn());
        } catch (InvalidOperationException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        final List<List<Double>> points = new ArrayList<>();
        for (List<Double> row : table.getRows()) {
            final List<Double> point = new ArrayList<>();
            point.add(row.get(xIndex));
            point.add(row.get(yIndex));
            points.add(point);
        }

        presenter.prepareSuccessView(new DataToVisualizationOutputData(
                inputData.getXColumn(), inputData.getYColumn(), points));
    }
}
