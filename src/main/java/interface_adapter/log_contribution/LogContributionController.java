package interface_adapter.log_contribution;

import use_case.log_contribution.LogContributionInputBoundary;
import use_case.log_contribution.LogContributionInputData;

import java.time.LocalDate;

/** Controller for Use Case 2: Log a Contribution */
public class LogContributionController {

    private final LogContributionInputBoundary logContributionUseCaseInteractor;

    /**
     * creates a {@link LogContributionController}
     *
     * @param logContributionUseCaseInteractor the input boundary for logging a savings contribution
     */
    public LogContributionController(LogContributionInputBoundary logContributionUseCaseInteractor) {
        this.logContributionUseCaseInteractor = logContributionUseCaseInteractor;
    }

    /**
     * Executes Log Contribution use case
     *
     * @param tripID the id of the trip the contribution is for
     * @param amountText the amount contributed towards the goal as entered
     * @param dateText the date logged as entered
     * @param savingsGoalText the user's savings goal as entered
     */
    public void execute(String tripID, String amountText, String dateText, String savingsGoalText) {
        final LogContributionInputData inputData =
                new LogContributionInputData(tripID, amountText, dateText, savingsGoalText);

        logContributionUseCaseInteractor.execute(inputData);
    }

    /**
     * Opens the Log Contribution use case
     */
    public void open() {
        logContributionUseCaseInteractor.open();
    }

    /**
     * Selects the trip the user selects from the dropdown menu
     *
     * @param tripID the id of the trip the contribution is for
     */
    public void selectTrip(String tripID) {
        logContributionUseCaseInteractor.selectTrip(tripID);
    }
}
