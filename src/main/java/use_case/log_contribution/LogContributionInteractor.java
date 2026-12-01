package use_case.log_contribution;

import entity.Trip;
import entity.Contribution;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


/** Interactor for Use Case 2: Log a Savings Contribution
 * Validates contribution inputs against the open {@link Trip},
 * performs calculations to retrieve output data information,
 * saves resulting {@link Contribution} through {@link LogContributionUserDataAccessInterface} and
 * {@link LogContributionTripDataAccessInterface}
 */
public class LogContributionInteractor implements LogContributionInputBoundary {

    // creates output data object and passes it through output boundary
    private final LogContributionUserDataAccessInterface userDataAccessObject;
    private final LogContributionTripDataAccessInterface tripDataAccessObject;
    private final LogContributionOutputBoundary logContributionPresenter;
    /**
     * Creates a {@link LogContributionInteractor}
     *
     * @param userDataAccessObject data access for user
     * @param tripDataAccessObject data access for trip
     * @param logContributionPresenter output boundary for presenting success or failure
     */
    public LogContributionInteractor(LogContributionUserDataAccessInterface userDataAccessObject,
                                     LogContributionTripDataAccessInterface tripDataAccessObject,
                                     LogContributionOutputBoundary logContributionPresenter) {

        this.userDataAccessObject = userDataAccessObject;
        this.tripDataAccessObject = tripDataAccessObject;
        this.logContributionPresenter = logContributionPresenter;
    }

    /**
     * Executes Use Case 2: validates positive numeric amount and savings goal, contribution date range,
     * and saves a contribution.
     *
     * @param inputData the input data
     */
    @Override
    public void execute(LogContributionInputData inputData) {
        // Check if trip exists
        final String requested = inputData.getTripId();
        final String tripID = (requested == null || requested.isBlank())
                            ? tripDataAccessObject.getCurrentTripId()
                            : requested;
        final Trip trip = (tripID == null || tripID.isBlank())
                        ? null
                        : tripDataAccessObject.getTrip(tripID);
        if (trip == null) {
            logContributionPresenter.prepareFailView("No trip is currently open");
            return;
        }
        final String username = userDataAccessObject.getCurrentUsername();
        if (username == null || !trip.hasMember(username)) {
            logContributionPresenter.prepareFailView("You are not a member of this trip");
            return;
        }

        // Retrieve trip information
        final String amountText = inputData.getAmount();
        final String dateText = inputData.getDate();
        final String savingsGoalText = inputData.getSavingsGoal();
        final boolean hasGoal = trip.hasSavingsGoal(username);

        // Extensions:
        // 2a. The amount is not a number, or is zero or negative.
        final double amount;
        try {
            if (amountText == null || amountText.isBlank()) {
                logContributionPresenter.prepareFailView("Enter an amount first");
                return;
            }
            amount = Double.parseDouble(inputData.getAmount().trim());
        } catch (NumberFormatException ex) {
            logContributionPresenter.prepareFailView("Amount must be a number");
            return;
        }
        if (amount <= 0 || !Double.isFinite(amount)) {
            logContributionPresenter.prepareFailView("Amount must be greater than 0");
            return;
        }

        // 2c. The date is on or after the trip's start date.
        final LocalDate date;
        try {
            if (dateText == null || dateText.isBlank()) {
                logContributionPresenter.prepareFailView("Enter a date first");
                return;
            }
            date = LocalDate.parse(inputData.getDate().trim());
        } catch (DateTimeParseException ex) {
            logContributionPresenter.prepareFailView("Date must be in YYYY-MM-DD format");
            return;
        }
        if (!date.isBefore(trip.getStartDate())) {
            logContributionPresenter.prepareFailView("Savings are for before the trip starts");
            return;
        }

        // 2b. The user has no savings goal and did not provide a valid one.
        final double savingsGoal;
        if (!hasGoal) {
            try {
                if (savingsGoalText == null || savingsGoalText.isBlank()) {
                    logContributionPresenter.prepareFailView("Enter a savings goal first");
                    return;
                }
                savingsGoal = Double.parseDouble(inputData.getSavingsGoal().trim());
            } catch (NumberFormatException ex) {
                logContributionPresenter.prepareFailView("Savings goal must be a number");
                return;
            }
            if (savingsGoal <= 0 || !Double.isFinite(savingsGoal)) {
                logContributionPresenter.prepareFailView("Savings goal must be greater than 0");
                return;
            }
            // 3. The system records the goal
            trip.setSavingsGoal(username, savingsGoal);
        }


        // 3. the system records the contribution
        final Contribution contribution = new Contribution(UUID.randomUUID().toString(), tripID, username, amount, date);
        tripDataAccessObject.saveContribution(contribution);

        // Output Data
        logContributionPresenter.prepareSuccessView(buildOutputData(trip, username, date));
    }

    /**
     * Opens Use case 2: Log a Savings Contribution
     */
    @Override
    public void open() {

        final String username = userDataAccessObject.getCurrentUsername();
        // The user is not a member of the trip (this may be a redundant case, check after updating)
        if (username == null ) {
            logContributionPresenter.prepareFailView("Please log in first");
            return;
        }

        final List<LogContributionTripOption> options = new ArrayList<>();
        final String currentTripID = tripDataAccessObject.getCurrentTripId();

        for (Trip trip : tripDataAccessObject.getTripsForMember(username)) {
            final LogContributionTripOption option =
                    new LogContributionTripOption(
                            trip.getId(),
                            trip.getName() + " — " + trip.getDestination());

            if(trip.getId().equals(currentTripID)) {
                options.add(0, option);
            } else {
                options.add(option);
            }
        }
        logContributionPresenter.showTrips(options);

        if (options.isEmpty()) {
            logContributionPresenter.prepareFailView(
                    "You don't have any trips yet. Create or join a trip first");
            return;
        }
        selectTrip(options.get(0).getID());
    }

    @Override
    public void selectTrip(String tripID) {
        final Trip trip = tripDataAccessObject.getTrip(tripID);

        if (trip == null) {
            logContributionPresenter.prepareFailView("Trip not found");
            return;
        }

        final String username = userDataAccessObject.getCurrentUsername();
        if (username == null || !trip.hasMember(username)) {
            logContributionPresenter.prepareFailView("Choose a trip you are a member of");
            return;
        }

        logContributionPresenter.prepareTripView(buildOutputData(trip, username, LocalDate.now()));
    }

    /**
     * Helper function that calculates and returns the necessary output data
     *
     * Covers success scenarios:
     * 4. The system works out how much the user has saved in total, how much is left to reach the goal,
     *    and how many weeks there are from the contribution's date to the trip's start date.
     * 5. The system works out how much the user needs to save per week from now to reach the goal in time, and how
     *    much per week they have saved so far.
     *
     * @param trip the trip
     * @param username the user's username
     * @param asOf the date the contribution was logged
     * @return output data
     */
    private LogContributionOutputData buildOutputData(Trip trip, String username, LocalDate asOf) {

        // Retrieve this trip's savings information.
        final String tripID = trip.getId();
        final boolean hasGoal = trip.hasSavingsGoal(username);
        final double savingsGoal = trip.getSavingsGoal(username);

        final List<Contribution> userContributions = tripDataAccessObject.getContributions(tripID, username);
        final List<Contribution> groupContributions = tripDataAccessObject.getContributions(tripID);

        // Total user savings
        double totalSaved = 0;
        for (Contribution c : userContributions) {
            totalSaved += c.getAmount();
        }

        // Total group savings: sum member total savings
        double groupSaved = 0;
        for (Contribution c : groupContributions) {
            groupSaved += c.getAmount();
        }

        // Group savings goal
        final double groupGoal = trip.getTotalSavingsGoal();

        // Goal reached
        final boolean userGoalReached = hasGoal && totalSaved >= savingsGoal;
        final boolean groupGoalReached = (groupGoal > 0) && (groupSaved >= groupGoal);

        // Progress bars
        final double userProgress = hasGoal ? totalSaved / savingsGoal : 0.0;
        final double groupProgress = groupGoal > 0 ? groupSaved / groupGoal : 0.0;

        // Weekly info
        final long daysRemaining = ChronoUnit.DAYS.between(asOf, trip.getStartDate());
        final int weeksRemaining = (int) Math.max(1, (daysRemaining + 6) / 7);
        double weeklyRequired = 0;
        double weeklyPace = 0;
        boolean onTrack = true;

        // Remaining amount
        final double amountRemaining = savingsGoal - totalSaved;

        // User has a goal and it is not yet reached
        if (hasGoal && !userGoalReached) {
            // Required weekly savings to reach goal
            final BigDecimal weeklyRequiredBig = BigDecimal.valueOf(amountRemaining / weeksRemaining)
                    .setScale(2, RoundingMode.HALF_UP);
            weeklyRequired = weeklyRequiredBig.doubleValue();

            // User has not made any contributions
            if (userContributions.isEmpty()) {
                onTrack = false;
            } else {
                // Weekly pace
                final long daysElapsed = ChronoUnit.DAYS.between(userContributions.get(0).getDate(), asOf);
                final long weeksElapsed = (int) Math.max(1, (daysElapsed + 6) / 7);
                final BigDecimal weeklyPaceBig = BigDecimal.valueOf(totalSaved / weeksElapsed)
                        .setScale(2, RoundingMode.HALF_UP);
                weeklyPace = weeklyPaceBig.doubleValue();
                onTrack = weeklyPace >= weeklyRequired;
            }
        }

        // Output data
        return new LogContributionOutputData(
                tripID,
                trip.getName(),
                trip.getHomeCurrency(),
                hasGoal,
                savingsGoal,
                totalSaved,
                weeksRemaining,
                weeklyRequired,
                weeklyPace,
                onTrack,
                groupSaved,
                groupGoal,
                userGoalReached,
                groupGoalReached,
                userProgress,
                groupProgress);
    }
}