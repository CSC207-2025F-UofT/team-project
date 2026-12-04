package data_visualizer_app.use_case.customize_data;

import data_visualizer_app.data_access.InMemoryStyleDataAccessObject;
import data_visualizer_app.entity.MarkerShape;
import data_visualizer_app.entity.StyleMapping;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CustomizeDataInteractorTest
{
    private InMemoryStyleDataAccessObject dataAccessObject;
    private RecordingPresenter presenter;
    private CustomizeDataInteractor interactor;

    @BeforeEach
    void setUp()
    {
        dataAccessObject = new InMemoryStyleDataAccessObject();
        presenter = new RecordingPresenter();
        interactor = new CustomizeDataInteractor(dataAccessObject, presenter);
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
        public void prepareSwitchToGraphView()
        {
            switchedToGraph = true;
        }
    }

    @Test
    void switchToGraphViewTellsPresenter()
    {
        interactor.switchToGraphView();

        assertTrue(presenter.switchedToGraph);
    }
}
