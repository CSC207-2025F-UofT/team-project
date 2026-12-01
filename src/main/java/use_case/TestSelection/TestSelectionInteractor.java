package use_case.TestSelection;

/**
 * The Test Selection Interactor.
 */

public class TestSelectionInteractor implements TestSelectionInputBoundary {

    private final TestSelectionOutputBoundary testSelectionPresenter;
    private final TestSelectionDataAccessInterface userDataAccessObject;

    public TestSelectionInteractor(TestSelectionDataAccessInterface testSelectionDataAccessInterface,
                                   TestSelectionOutputBoundary testSelectionPresenter) {
        this.userDataAccessObject = testSelectionDataAccessInterface;
        this.testSelectionPresenter = testSelectionPresenter;
    }

    @Override
    public void execute(TestSelectionInputData CognitiveDataInput) {

        final String username = CognitiveDataInput.getUsername();
        final boolean doneTest = userDataAccessObject.hasUserDoneTest(username);

        if (doneTest)
        {
            this.testSelectionPresenter.prepareFailView("You have already done a test today");
        }
        else
        {
            final TestSelectionOutputData OutputData = new TestSelectionOutputData(username,
                    CognitiveDataInput.getTestType());

            this.testSelectionPresenter.prepareSuccessView(OutputData);
        }
    }

    public void executeReturnHome(TestSelectionInputData CognitiveDataInput)
    {
        final String username = CognitiveDataInput.getUsername();
        final TestSelectionOutputData OutputData = new TestSelectionOutputData(username);
        this.testSelectionPresenter.prepareChangeToHomeView(OutputData);
    }
}
