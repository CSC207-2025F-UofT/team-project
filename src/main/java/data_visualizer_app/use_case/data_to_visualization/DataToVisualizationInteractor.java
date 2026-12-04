package data_visualizer_app.use_case.data_to_visualization;

import data_visualizer_app.entity.CategoryStyle;
import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.InvalidOperationException;
import data_visualizer_app.entity.StyleMapping;
import data_visualizer_app.entity.WorkingSet;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns two columns of the current data into (x, y) points for a scatter plot.
 * If a category column is given, points are grouped by its values and each group
 * gets the colour and shape the user chose for it in the customize data use case.
 */
public class DataToVisualizationInteractor implements DataToVisualizationInputBoundary {
    static final String DEFAULT_SERIES_NAME = "Data";

    private final DataToVisualizationDataAccessInterface dataAccessObject;
    private final ChartStyleDataAccessInterface styleDataAccessObject;
    private final DataToVisualizationOutputBoundary presenter;

    public DataToVisualizationInteractor(DataToVisualizationDataAccessInterface dataAccessObject,
                                         ChartStyleDataAccessInterface styleDataAccessObject,
                                         DataToVisualizationOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.styleDataAccessObject = styleDataAccessObject;
        this.presenter = presenter;
    }

    @Override
    public void execute(DataToVisualizationInputData inputData) {
        final WorkingSet workingSet = dataAccessObject.getWorkingSet();
        if (workingSet == null || workingSet.getData() == null) {
            presenter.prepareFailView("No dataset loaded. Import a CSV file first.");
            return;
        }

        final DataTable table = workingSet.getData();
        if (table.isEmpty()) {
            presenter.prepareFailView("The dataset has no rows to plot.");
            return;
        }

        final List<String> columnNames = table.getColumnNames();
        if (columnNames.size() < 2) {
            presenter.prepareFailView("The dataset needs at least two columns to plot.");
            return;
        }

        // Blank columns default to the first two columns, so a chart can be drawn straight away.
        final String xColumn = isBlank(inputData.getXColumn()) ? columnNames.get(0) : inputData.getXColumn().trim();
        final String yColumn = isBlank(inputData.getYColumn()) ? columnNames.get(1) : inputData.getYColumn().trim();
        final String categoryColumn = isBlank(inputData.getCategoryColumn())
                ? null : inputData.getCategoryColumn().trim();

        final int xIndex;
        final int yIndex;
        final int categoryIndex;
        try {
            xIndex = table.indexOf(xColumn);
            yIndex = table.indexOf(yColumn);
            categoryIndex = categoryColumn == null ? -1 : table.indexOf(categoryColumn);
        } catch (InvalidOperationException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        // Group the points by category, keeping the order categories first appear in.
        final Map<String, List<List<Double>>> pointsByCategory = new LinkedHashMap<>();
        for (List<Double> row : table.getRows()) {
            final String category = categoryIndex < 0 ? DEFAULT_SERIES_NAME : categoryLabel(row.get(categoryIndex));
            final List<Double> point = new ArrayList<>();
            point.add(row.get(xIndex));
            point.add(row.get(yIndex));
            pointsByCategory.computeIfAbsent(category, key -> new ArrayList<>()).add(point);
        }

        final StyleMapping styles = categoryColumn == null ? null : styleDataAccessObject.load(categoryColumn);
        final List<ChartSeriesData> series = new ArrayList<>();
        for (Map.Entry<String, List<List<Double>>> entry : pointsByCategory.entrySet()) {
            final CategoryStyle style = styles == null ? null : styles.getStyle(entry.getKey());
            series.add(new ChartSeriesData(
                    entry.getKey(),
                    entry.getValue(),
                    style == null ? null : style.getColourHex(),
                    style == null ? null : style.getShape().name()));
        }

        presenter.prepareSuccessView(new DataToVisualizationOutputData(
                xColumn, yColumn, categoryColumn, columnNames, series));
    }

    @Override
    public void switchToCustomizeView() {
        presenter.prepareSwitchToCustomizeView();
    }

    /**
     * The label a category value is matched on: whole numbers have no ".0" (2.0 becomes "2"),
     * so the user can type "2" when choosing its style.
     */
    static String categoryLabel(double value) {
        if (value == Math.rint(value) && !Double.isInfinite(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private static boolean isBlank(String text) {
        return text == null || text.trim().isEmpty();
    }
}
