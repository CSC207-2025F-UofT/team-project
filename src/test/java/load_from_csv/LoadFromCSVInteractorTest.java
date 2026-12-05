package load_from_csv;

import data_visualizer_app.entity.WorkingSet;
import data_visualizer_app.interface_adapter.load_from_csv.LoadFromCSVOutputBoundary;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVDataAccessInterface;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVInputBoundary;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVInputData;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVInteractor;
import data_visualizer_app.use_case.load_from_csv.LoadFromCSVOutputData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

public class LoadFromCSVInteractorTest
{
    private WorkingSet savedWorkingSet;
    private final LoadFromCSVDataAccessInterface testDataAccessObject = workingSet -> savedWorkingSet = workingSet;

    @Test
    void successTest()
    {
        LoadFromCSVInputData filePathPayload = new LoadFromCSVInputData("src/main/resources/fake_data.csv");
        LoadFromCSVOutputBoundary testPresenter = new LoadFromCSVOutputBoundary()
        {
            @Override
            public void prepareSuccessView(LoadFromCSVOutputData csvContentPayload)
            {
                Assertions.assertEquals(List.of("force_N", "extension_cm"), csvContentPayload.getColumnNames());
                Assertions.assertTrue(csvContentPayload.getRowCount() > 0);
            }

            @Override
            public void prepareFailView(String msg)
            {
                Assertions.fail("Use case failure is unexpected.");
            }
        };

        LoadFromCSVInputBoundary interactor = new LoadFromCSVInteractor(testDataAccessObject, testPresenter);
        interactor.execute(filePathPayload);

        Assertions.assertNotNull(savedWorkingSet, "The loaded data should be saved.");
        Assertions.assertEquals(List.of(0.49, 2.1), savedWorkingSet.getData().getRows().get(0));
    }

    @Test
    void notCSVFailTest()
    {
        LoadFromCSVInputData filePathPayload = new LoadFromCSVInputData("data.txt");
        LoadFromCSVOutputBoundary testPresenter = new LoadFromCSVOutputBoundary()
        {
            @Override
            public void prepareSuccessView(LoadFromCSVOutputData csvContentPayload)
            {
                Assertions.fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String msg)
            {
                Assertions.assertEquals("File is not of type .csv.", msg);
            }
        };

        LoadFromCSVInputBoundary interactor = new LoadFromCSVInteractor(testDataAccessObject, testPresenter);
        interactor.execute(filePathPayload);

        Assertions.assertNull(savedWorkingSet, "Nothing should be saved after a failure.");
    }

    @Test
    void missingFileFailTest()
    {
        LoadFromCSVInputData filePathPayload = new LoadFromCSVInputData("does_not_exist.csv");
        LoadFromCSVOutputBoundary testPresenter = new LoadFromCSVOutputBoundary()
        {
            @Override
            public void prepareSuccessView(LoadFromCSVOutputData csvContentPayload)
            {
                Assertions.fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String msg)
            {
                Assertions.assertEquals("Failed to load contents from .csv.", msg);
            }
        };

        LoadFromCSVInputBoundary interactor = new LoadFromCSVInteractor(testDataAccessObject, testPresenter);
        interactor.execute(filePathPayload);

        Assertions.assertNull(savedWorkingSet, "Nothing should be saved after a failure.");
    }
}
