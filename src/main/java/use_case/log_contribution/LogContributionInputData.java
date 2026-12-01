package use_case.log_contribution;

/** Input data for the Use Case 2: Log a Contribution */
public class LogContributionInputData {
    private final String tripId;
    private final String amountText;
    private final String dateText;
    private final String savingsGoalText;

    /**
     * Creates the input data for logging a contribution
     *
     * @param tripId id of the {@link entity.Trip}
     * @param amountText the amount logged the user has entered
     * @param dateText the date the user has entered
     * @param savingsGoalText the savings goal the user has entered
     */
    public LogContributionInputData(String tripId, String amountText, String dateText,
                                    String savingsGoalText) {
        this.tripId = tripId;
        this.amountText = amountText;
        this.dateText = dateText;
        this.savingsGoalText = savingsGoalText;
    }

    /**
     * Returns the target trip ID
     *
     * @return the trip ID
     */
    public String getTripId() {
        return tripId;
    }

    /**
     * Returns the raw amount string the user has entered
     *
     * @return the amount text
     */
    public String getAmount() {
        return amountText;
    }

    /**
     * Returns the raw date string the user has entered
     *
     * @return the date text
     */
    public String getDate() {
        return dateText;
    }

    /**
     * Returns the raw savings goal string the user has entered
     *
     * @return the savings goal text
     */
    public String getSavingsGoal() {
        return savingsGoalText;
    }
}
