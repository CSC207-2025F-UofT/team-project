package use_case.viewGraph;
import org.junit.jupiter.api.*;
import use_case.view_graph.ViewGraphInputBoundry;
import use_case.view_graph.ViewGraphInputData;
import use_case.view_graph.ViewGraphInteractor;
import use_case.view_graph.ViewGraphOutputBoundry;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ViewGraphInteractorTest {
    private FauxDB fauxDB;
    private FauxPresenter fauxPresenter;
    private ViewGraphInputBoundry interactor;
    private ViewGraphInputData inputData;

    @BeforeEach
    void setUp() {
        fauxDB = new FauxDB();
        fauxPresenter = new FauxPresenter();
        interactor = new ViewGraphInteractor(fauxDB, fauxPresenter);

    }

    @Test
    void largeSetTestBar() {
        inputData = new ViewGraphInputData("bob", "mood");
        fauxDB.setLarge();
        interactor.execute(inputData);

        // test for correct char type
        assertEquals("bar", fauxPresenter.outputType());

        // test for all moods
        assertEquals("happy", fauxPresenter.outputxValues().get(0));
        assertEquals("sad", fauxPresenter.outputxValues().get(1));
        assertEquals("mad", fauxPresenter.outputxValues().get(2));

        // test for correct y values
        assertEquals(fauxDB.getAvgProductivityMood()[0], fauxPresenter.outputyValue(0));
        assertEquals(fauxDB.getAvgProductivityMood()[1], fauxPresenter.outputyValue(1));
        assertEquals(fauxDB.getAvgProductivityMood()[2], fauxPresenter.outputyValue(2));
    }

    @Test
    void largeSetTestLine() {
        inputData = new ViewGraphInputData("bob", "score");
        fauxDB.setLarge();
        interactor.execute(inputData);

        // test for correct char type
        assertEquals("line", fauxPresenter.outputType());

        // test for all scores
        assertEquals(9.0, fauxPresenter.outputxValues().get(0));
        assertEquals(7.0, fauxPresenter.outputxValues().get(1));
        assertEquals(5.0, fauxPresenter.outputxValues().get(2));
        assertEquals(1.0, fauxPresenter.outputxValues().get(3));

        // test for correct y values
        assertEquals(fauxDB.getAvgProductivityTest()[0], fauxPresenter.outputyValue(0));
        assertEquals(fauxDB.getAvgProductivityTest()[1], fauxPresenter.outputyValue(1));
        assertEquals(fauxDB.getAvgProductivityTest()[2], fauxPresenter.outputyValue(2));
        assertEquals(fauxDB.getAvgProductivityTest()[3], fauxPresenter.outputyValue(3));
    }

    @Test
    void emptyMoodTest() {
        inputData = new ViewGraphInputData("bob", "mood");
        fauxDB.setEmptyMood();
        interactor.execute(inputData);

        // test for correct char type
        assertEquals("bar", fauxPresenter.outputType());

        // test for all moods
        assertEquals("happy", fauxPresenter.outputxValues().get(0));
        assertEquals("sad", fauxPresenter.outputxValues().get(1));
        assertEquals("mad", fauxPresenter.outputxValues().get(2));

        // ensure none is not included
        assertEquals(3, fauxPresenter.outputxValues().size());

        // test for correct y values
        assertEquals(fauxDB.getAvgProductivityMood()[0], fauxPresenter.outputyValue(0));
        assertEquals(fauxDB.getAvgProductivityMood()[1], fauxPresenter.outputyValue(1));
        assertEquals(fauxDB.getAvgProductivityMood()[2], fauxPresenter.outputyValue(2));
    }

    @Test
    void emptyTestTest() {
        inputData = new ViewGraphInputData("bob", "score");
        fauxDB.setEmptyTest();
        interactor.execute(inputData);

        // test for correct char type
        assertEquals("line", fauxPresenter.outputType());

        // test for all scores
        assertEquals(9.0, fauxPresenter.outputxValues().get(0));
        assertEquals(7.0, fauxPresenter.outputxValues().get(1));
        assertEquals(5.0, fauxPresenter.outputxValues().get(2));
        assertEquals(1.0, fauxPresenter.outputxValues().get(3));

        // ensure 0.0 is not included (when not a score result)
        assertEquals(4, fauxPresenter.outputxValues().size());

        // test for correct y values
        assertEquals(fauxDB.getAvgProductivityTest()[0], fauxPresenter.outputyValue(0));
        assertEquals(fauxDB.getAvgProductivityTest()[1], fauxPresenter.outputyValue(1));
        assertEquals(fauxDB.getAvgProductivityTest()[2], fauxPresenter.outputyValue(2));
        assertEquals(fauxDB.getAvgProductivityTest()[3], fauxPresenter.outputyValue(3));
    }

    @Test
    void IncompleteTest() {
        inputData = new ViewGraphInputData("bob", "score");
        fauxDB.setIncompleteTest();
        interactor.execute(inputData);

        assertEquals("Incomplete Data", fauxPresenter.getMessage());
    }
}
