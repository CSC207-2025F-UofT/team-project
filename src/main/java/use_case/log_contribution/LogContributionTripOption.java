package use_case.log_contribution;

/** Information needed to select a trip for Use Case 2: Log a Savings Contribution */
public final class LogContributionTripOption {
    private final String id;
    private final String label;

    public LogContributionTripOption(String id, String label) {
        this.id = id;
        this.label = label;
    }

    /**
     * Returns the id of the target trip
     *
     * @return the id of the target trip
     */
    public String getID() { return id; }

    @Override
    public String toString() { return label; }

}
