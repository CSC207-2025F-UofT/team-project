package data_visualizer_app.use_case.data_to_visualization;

import data_visualizer_app.entity.CategoryStyle;
import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.MarkerShape;
import data_visualizer_app.entity.StyleMapping;
import data_visualizer_app.entity.WorkingSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DataToVisualizationInteractorTest
{
    private WorkingSet workingSet;
    private final Map<String, StyleMapping> savedStyles = new HashMap<>();
    private RecordingPresenter presenter;
    private DataToVisualizationInteractor interactor;

    @BeforeEach
    void setUp()
    {
        workingSet = new WorkingSet(new DataTable(
                List.of("force_N", "extension_cm", "group"),
                List.of(List.of(0.5, 2.1, 1.0),
                        List.of(1.0, 3.8, 2.0),
                        List.of(1.5, 6.1, 1.0))));
        presenter = new RecordingPresenter();
        interactor = new DataToVisualizationInteractor(() -> workingSet, savedStyles::get, presenter);
    }

    @Test
    void plotsTheChosenColumns()
    {
        interactor.execute(new DataToVisualizationInputData("extension_cm", "force_N", ""));

        assertNull(presenter.error);
        assertEquals("extension_cm", presenter.output.getXLabel());
        assertEquals("force_N", presenter.output.getYLabel());
        assertNull(presenter.output.getCategoryColumn());
        assertEquals(1, presenter.output.getSeries().size());

        final ChartSeriesData series = presenter.output.getSeries().get(0);
        assertEquals("Data", series.getName());
        assertEquals(List.of(List.of(2.1, 0.5), List.of(3.8, 1.0), List.of(6.1, 1.5)), series.getPoints());
        assertNull(series.getColourHex());
        assertNull(series.getShapeName());
    }

    @Test
    void blankColumnsDefaultToTheFirstTwoColumns()
    {
        interactor.execute(new DataToVisualizationInputData("", null, null));

        assertNull(presenter.error);
        assertEquals("force_N", presenter.output.getXLabel());
        assertEquals("extension_cm", presenter.output.getYLabel());
        assertEquals(List.of("force_N", "extension_cm", "group"), presenter.output.getColumnNames());
    }

    @Test
    void groupsPointsByCategoryAndAppliesChosenStyles()
    {
        final StyleMapping styles = new StyleMapping("group");
        styles.addStyle(new CategoryStyle("1", "#0000FF", MarkerShape.SQUARE));
        savedStyles.put("group", styles);

        interactor.execute(new DataToVisualizationInputData("force_N", "extension_cm", "group"));

        assertNull(presenter.error);
        assertEquals("group", presenter.output.getCategoryColumn());
        final List<ChartSeriesData> series = presenter.output.getSeries();
        assertEquals(2, series.size());

        assertEquals("1", series.get(0).getName());
        assertEquals(List.of(List.of(0.5, 2.1), List.of(1.5, 6.1)), series.get(0).getPoints());
        assertEquals("#0000FF", series.get(0).getColourHex());
        assertEquals("SQUARE", series.get(0).getShapeName());

        // No style was chosen for category 2, so the chart uses its default look.
        assertEquals("2", series.get(1).getName());
        assertNull(series.get(1).getColourHex());
        assertNull(series.get(1).getShapeName());
    }

    @Test
    void noDatasetFails()
    {
        workingSet = null;

        interactor.execute(new DataToVisualizationInputData("force_N", "extension_cm", ""));

        assertEquals("No dataset loaded. Import a CSV file first.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void emptyDatasetFails()
    {
        workingSet = new WorkingSet(new DataTable(List.of("a", "b"), List.of()));

        interactor.execute(new DataToVisualizationInputData("a", "b", ""));

        assertEquals("The dataset has no rows to plot.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void singleColumnFails()
    {
        workingSet = new WorkingSet(new DataTable(List.of("a"), List.of(List.of(1.0))));

        interactor.execute(new DataToVisualizationInputData("", "", ""));

        assertEquals("The dataset needs at least two columns to plot.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void unknownColumnFails()
    {
        interactor.execute(new DataToVisualizationInputData("force_N", "nope", ""));

        assertEquals("Column 'nope' does not exist.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void unknownCategoryColumnFails()
    {
        interactor.execute(new DataToVisualizationInputData("force_N", "extension_cm", "colour"));

        assertEquals("Column 'colour' does not exist.", presenter.error);
        assertNull(presenter.output);
    }

    @Test
    void categoryLabelDropsTrailingZeroForWholeNumbers()
    {
        assertEquals("2", DataToVisualizationInteractor.categoryLabel(2.0));
        assertEquals("2.5", DataToVisualizationInteractor.categoryLabel(2.5));
        assertEquals("-1", DataToVisualizationInteractor.categoryLabel(-1.0));
    }

    @Test
    void switchToCustomizeViewTellsPresenter()
    {
        interactor.switchToCustomizeView();

        assertTrue(presenter.switchedToCustomize);
    }

    private static class RecordingPresenter implements DataToVisualizationOutputBoundary
    {
        private DataToVisualizationOutputData output;
        private String error;
        private boolean switchedToCustomize;

        @Override
        public void prepareSuccessView(DataToVisualizationOutputData outputData)
        {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage)
        {
            error = errorMessage;
        }

        @Override
        public void prepareSwitchToCustomizeView()
        {
            switchedToCustomize = true;
        }
    }
}
