package use_case.log_contribution;

/** Output data for Use Case 2: Log a Contribution */
public class LogContributionOutputData {
    private final String tripID;
    private final String tripName;
    private final String homeCurrency;
    private final boolean hasSavingsGoal;
    private final double savingsGoal;
    private final double totalSaved;
    private final int weeksRemaining;
    private final Double weeklyRequired;
    private final Double weeklyPace;
    private final boolean onTrack;
    private final double groupSaved;
    private final double groupGoal;
    private final boolean userGoalReached;
    private final boolean groupGoalReached;
    private final double userProgress;
    private final double groupProgress;

    /**
     * Creates {@link LogContributionOutputData} containing the following objects for the trip
     *
     * @param tripID the id of the {@link entity.Trip}
     * @param tripName name of the trip
     * @param homeCurrency the trip's home ISO 4217 currency code
     * @param hasSavingsGoal whether the user has a savings goal for that trip
     * @param savingsGoal the savings goal of the user for the trip
     * @param totalSaved the total amount the user has saved so far
     * @param weeksRemaining the weeks remaining until the trip's start date
     * @param weeklyRequired the amount the user needs to save per week to reach their goal
     * @param weeklyPace the current amount the user has been saving per week
     * @param onTrack whether the user is on track to reaching their goal based on their weekly pace and required
     * @param groupSaved the amount the group has saved collectively for the trip
     * @param groupGoal the collective goal of all the group member's goals combined for the trip
     * @param userGoalReached whether the user has reached their goal
     * @param groupGoalReached whether the collective group goal has been reached
     * @param userProgress the user's percentage of completion of their goal
     * @param groupProgress the group's percentage of completion of their collective goal
     */
    public LogContributionOutputData(String tripID,
                                     String tripName,
                                     String homeCurrency,
                                     boolean hasSavingsGoal,
                                     double savingsGoal,
                                     double totalSaved,
                                     int weeksRemaining,
                                     Double weeklyRequired,
                                     Double weeklyPace,
                                     boolean onTrack,
                                     double groupSaved,
                                     double groupGoal,
                                     boolean userGoalReached,
                                     boolean groupGoalReached,
                                     double userProgress,
                                     double groupProgress) {
        this.tripID = tripID;
        this.tripName = tripName;
        this.homeCurrency = homeCurrency;
        this.hasSavingsGoal = hasSavingsGoal;
        this.savingsGoal = savingsGoal;
        this.totalSaved = totalSaved;
        this.weeksRemaining = weeksRemaining;
        this.weeklyRequired = weeklyRequired;
        this.weeklyPace = weeklyPace;
        this.onTrack = onTrack;
        this.groupSaved = groupSaved;
        this.groupGoal = groupGoal;
        this.userGoalReached = userGoalReached;
        this.groupGoalReached = groupGoalReached;
        this.userProgress = userProgress;
        this.groupProgress = groupProgress;
    }

    public String getTripID() { return tripID; }

    public String getTripName() { return tripName; }

    public String getHomeCurrency() { return homeCurrency; }

    public boolean isHasSavingsGoal() { return hasSavingsGoal; }

    public double getSavingsGoal() {
        return savingsGoal;
    }

    public double getTotalSaved() {
        return totalSaved;
    }

    public int getWeeksRemaining() {
        return weeksRemaining;
    }

    public Double getWeeklyRequired() {
        return weeklyRequired;
    }

    public Double getWeeklyPace() {
        return weeklyPace;
    }

    public boolean isOnTrack() {
        return onTrack;
    }

    public double getGroupSaved() {
        return groupSaved;
    }

    public double getGroupGoal() {
        return groupGoal;
    }

    public boolean isUserGoalReached() {
        return userGoalReached;
    }

    public boolean isGroupGoalReached() { return groupGoalReached; }

    public double getUserProgress() { return userProgress; }

    public double getGroupProgress() { return groupProgress; }
}
