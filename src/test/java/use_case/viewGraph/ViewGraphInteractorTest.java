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
    void largeSetTest() {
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



}
