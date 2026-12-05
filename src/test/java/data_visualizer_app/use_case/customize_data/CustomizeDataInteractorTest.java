package data_visualizer_app.use_case.customize_data;

import data_visualizer_app.data_access.InMemoryStyleDataAccessObject;
import data_visualizer_app.entity.DataTable;
import data_visualizer_app.entity.MarkerShape;
import data_visualizer_app.entity.StyleMapping;
import data_visualizer_app.entity.WorkingSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CustomizeDataInteractorTest
{
    private InMemoryStyleDataAccessObject dataAccessObject;
    private WorkingSet workingSet;
    private RecordingPresenter presenter;
    private CustomizeDataInteractor interactor;

    @BeforeEach
    void setUp()
    {
        dataAccessObject = new InMemoryStyleDataAccessObject();
        presenter = new RecordingPresenter();
        workingSet = null;
        interactor = new CustomizeDataInteractor(dataAccessObject, () -> workingSet, presenter);
    }

    @Test
    void successSavesStylesAndReportsThem()
    {
        final Map<String, String> colours = new LinkedHashMap<>();
        colours.put("men", "#0000ff");
        colours.put("women", "#FF0000");
        final Map<String, String> shapes = new LinkedHashMap<>();
        shapes.put("men", "Square");
        shapes.put("women", "circle");

        interactor.execute(new CustomizeDataInputData("gender", colours, shapes));

        assertNull(presenter.error);
        assertNotNull(presenter.output);
        assertEquals("gender", presenter.output.getColumnName());
        assertEquals("#0000FF", presenter.output.getColourByCategory().get("men"));
        assertEquals("CIRCLE", presenter.output.getShapeByCategory().get("women"));

        final StyleMapping saved = dataAccessObject.load("gender");
        assertNotNull(saved);
        assertEquals(2, saved.getStyles().size());
        assertEquals(MarkerShape.SQUARE, saved.getStyle("men").getShape());
    }

    @Test
    void blankColumnFails()
    {
        interactor.execute(new CustomizeDataInputData("  ", Map.of("men", "#0000FF"), Map.of("men", "Circle")));

        assertFailedWith("Please choose a column to customize.");
    }

    @Test
    void noCategoriesFails()
    {
        interactor.execute(new CustomizeDataInputData("gender", Map.of(), Map.of()));

        assertFailedWith("Add a style for at least one category.");
    }

    @Test
    void missingShapeFails()
    {
        interactor.execute(new CustomizeDataInputData("gender", Map.of("men", "#0000FF"), Map.of()));

        assertFailedWith("Choose a shape for category \"men\".");
    }

    @Test
    void unknownShapeFails()
    {
        interactor.execute(new CustomizeDataInputData("gender", Map.of("men", "#0000FF"), Map.of("men", "Star")));

        assertFailedWith("Unknown shape \"Star\".");
    }

    @Test
    void invalidColourFails()
    {
        interactor.execute(new CustomizeDataInputData("gender", Map.of("men", "blue"), Map.of("men", "Circle")));

        assertNotNull(presenter.error);
        assertTrue(presenter.error.startsWith("Invalid style for category \"men\""));
        assertNull(presenter.output);
        assertNull(dataAccessObject.load("gender"));
    }

    private void assertFailedWith(String expectedMessage)
    {
        assertEquals(expectedMessage, presenter.error);
        assertNull(presenter.output, "success should not be reported after a failure");
        assertNull(dataAccessObject.load("gender"), "nothing should be saved after a failure");
    }

    private static class RecordingPresenter implements CustomizeDataOutputBoundary
    {
        private CustomizeDataOutputData output;
        private String error;
        private boolean switchedToGraph;
        private CategoryOptionsOutputData options;

        @Override
        public void prepareSuccessView(CustomizeDataOutputData outputData)
        {
            output = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage)
        {
            error = errorMessage;
        }

        @Override
        public void prepareCategoryOptionsView(CategoryOptionsOutputData outputData)
        {
            options = outputData;
        }

        @Override
        public void prepareSwitchToGraphView()
        {
            switchedToGraph = true;
        }
    }

    @Test
    void loadCategoryOptionsListsColumnsWithFewValues()
    {
        // "gender" has 2 values, "height" has 13 (more than the limit), "group" has 3.
        final List<List<Double>> rows = new ArrayList<>();
        for (int i = 0; i < 13; i++)
        {
            rows.add(List.of(150.0 + i, i % 2 == 0 ? 2.0 : 1.0, (double) (i % 3)));
        }
        workingSet = new WorkingSet(new DataTable(List.of("height", "gender", "group"), rows));

        interactor.loadCategoryOptions();

        assertNull(presenter.error);
        final Map<String, List<String>> expected = new LinkedHashMap<>();
        expected.put("gender", List.of("1", "2"));
        expected.put("group", List.of("0", "1", "2"));
        assertEquals(expected, presenter.options.getValuesByColumn());
    }

    @Test
    void loadCategoryOptionsWithoutDataFails()
    {
        interactor.loadCategoryOptions();

        assertEquals("No dataset loaded. Import a CSV file first.", presenter.error);
        assertNull(presenter.options);
    }

    @Test
    void loadCategoryOptionsWithNoCategoryColumnFails()
    {
        final List<List<Double>> rows = new ArrayList<>();
        for (int i = 0; i < 13; i++)
        {
            rows.add(List.of((double) i));
        }
        workingSet = new WorkingSet(new DataTable(List.of("id"), rows));

        interactor.loadCategoryOptions();

        assertEquals("No column has few enough different values (at most 12) to use as categories.",
                presenter.error);
        assertNull(presenter.options);
    }

    @Test
    void switchToGraphViewTellsPresenter()
    {
        interactor.switchToGraphView();

        assertTrue(presenter.switchedToGraph);
    }
}
