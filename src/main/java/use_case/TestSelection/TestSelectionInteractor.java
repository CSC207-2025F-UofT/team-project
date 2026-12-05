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
    public void execute(TestSelectionInputData cognitiveDataInput) {

        final String username = cognitiveDataInput.getUsername();
        final boolean doneTest = userDataAccessObject.hasUserDoneTest(username);

        if (doneTest)
        {
            this.testSelectionPresenter.prepareFailView("You have already done a test today. " +
                    "Come back tomorrow.");
        }
        else
        {
            final TestSelectionOutputData OutputData = new TestSelectionOutputData(username,
                    cognitiveDataInput.getTestType());

            this.testSelectionPresenter.prepareSuccessView(OutputData);
        }
    }

    @Override
    public void executeReturnHome(TestSelectionInputData cognitiveDataInput)
    {
        final String username = cognitiveDataInput.getUsername();
        final TestSelectionOutputData OutputData = new TestSelectionOutputData(username);
        this.testSelectionPresenter.prepareChangeToHomeView(OutputData);
    }
}
