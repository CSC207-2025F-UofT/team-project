package interface_adapter.TestSelection;

import use_case.TestSelection.TestSelectionInputBoundary;
import use_case.TestSelection.TestSelectionInputData;

/**
 * The controller for the Test Selection Use Case.
 */
public class TestSelectionController {
    private final TestSelectionInputBoundary testSelectionInteractor;

    public TestSelectionController(TestSelectionInputBoundary testSelectionInteractor)
    {
        this.testSelectionInteractor = testSelectionInteractor;
    }

    /**
     * Executes the Test Selection Use Case.
     * @param username the username of the user who is logged in
     * @param testType to determine what Cognitive Test the user chooses to do
     */
    public void execute(String username, String testType)
    {
        // creating input data
        final TestSelectionInputData inputData = new TestSelectionInputData(username, testType);
        // depending on the testType execute that use case and send input data
        testSelectionInteractor.execute(inputData);

    }


    /**
     * Executes the case of returning to home page
     * @param username the username of the user who is logged in
     */
    public void executeReturnHome(String username)
    {
        // creating input data
        final TestSelectionInputData inputData = new TestSelectionInputData(username);
        testSelectionInteractor.executeReturnHome(inputData);
    }
}
