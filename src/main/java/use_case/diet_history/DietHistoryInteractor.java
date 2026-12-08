package use_case.diet_history;

import entity.DailyFoodLog;
import entity.DailyMealPlan;
import entity.NutritionTotals;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Retrieves and compares planned and actual nutritional
 * information for a selected calendar week.
 *
 * Each week begins on Sunday and ends on Saturday.
 * Missing records are excluded from statistical calculations.
 */
public final class DietHistoryInteractor
        implements DietHistoryInputBoundary {

    private static final int DAYS_PER_WEEK = 7;

    private final DietHistoryDataAccessInterface dataAccess;
    private final DietHistoryOutputBoundary presenter;
    private final Clock clock;

    /**
     * Creates a new diet history interactor instance.
     *
     * @param dataAccess the repository used to retrieve data
     * @param presenter the output boundary for the use case
     */
    public DietHistoryInteractor(
            DietHistoryDataAccessInterface dataAccess,
            DietHistoryOutputBoundary presenter) {

        this(dataAccess, presenter, Clock.systemDefaultZone());
    }

    /**
     * Allows a fixed clock to be supplied for deterministic testing.
     */
    public DietHistoryInteractor(
            DietHistoryDataAccessInterface dataAccess,
            DietHistoryOutputBoundary presenter,
            Clock clock) {

        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.presenter = Objects.requireNonNull(presenter);
        this.clock = Objects.requireNonNull(clock);
    }

    /**
     * Executes the requested use case.
     *
     * @param inputData the use case request
     */
    @Override
    public void execute(DietHistoryInputData inputData) {

        if (inputData == null || inputData.getWeekStart() == null) {
            presenter.prepareFailView("Please select a valid week.");
            return;
        }

        LocalDate weekStart = inputData.getWeekStart();
        LocalDate today = LocalDate.now(clock);

        if (weekStart.getDayOfWeek() != DayOfWeek.SUNDAY) {
            presenter.prepareFailView("The week must start on Sunday.");
            return;
        }

        if (weekStart.isAfter(today)) {
            presenter.prepareFailView("Future weeks cannot be selected.");
            return;
        }

        DietHistoryOutputData outputData;

        try {
            List<DailyNutritionHistoryData> records =
                    loadWeeklyRecords(weekStart, today);

            outputData = calculateWeeklySummary(
                    weekStart, records);

        } catch (RuntimeException exception) {
            presenter.prepareFailView(
                    "Unable to retrieve the selected diet history.");
            return;
        }

        presenter.prepareSuccessView(outputData);
    }

    /**
     * Retrieves seven chronological daily records.
     * Future dates and empty meal records remain unavailable.
     */
    private List<DailyNutritionHistoryData> loadWeeklyRecords(
            LocalDate weekStart,
            LocalDate today) {

        List<DailyNutritionHistoryData> records = new ArrayList<>();

        for (int day = 0; day < DAYS_PER_WEEK; day++) {

            LocalDate date = weekStart.plusDays(day);

            NutritionTotals plannedNutrition = null;
            NutritionTotals actualNutrition = null;

            if (!date.isAfter(today)) {

                DailyMealPlan plan =
                        dataAccess.findPlanByDate(date);

                DailyFoodLog log =
                        dataAccess.findLogByDate(date);

                if (plan != null && plan.getPlannedMeals()
                        .stream()
                        .anyMatch(meal -> !meal.getPortions().isEmpty())) {

                    plannedNutrition = knownNutrition(plan.getTotalNutrition());
                }

                if (log != null && log.getRecordedMeals()
                        .stream()
                        .anyMatch(meal -> !meal.getPortions().isEmpty())) {

                    actualNutrition = knownNutrition(log.getTotalNutrition());
                }
            }

            records.add(new DailyNutritionHistoryData(
                    date, plannedNutrition, actualNutrition));
        }

        return records;
    }

    /**
     * Calculates averages from available records and the calorie
     * intake percentage from dates with comparable records.
     */
    private NutritionTotals knownNutrition(NutritionTotals nutrition) {
        return new NutritionTotals(
                nutrition.getCalories(),
                nutrition.getProtein(),
                nutrition.getCarbs(),
                nutrition.getFat());
    }

    private DietHistoryOutputData calculateWeeklySummary(
            LocalDate weekStart,
            List<DailyNutritionHistoryData> records) {

        double totalPlannedCalories = 0;
        double totalActualCalories = 0;

        int plannedDays = 0;
        int actualDays = 0;

        double comparablePlannedCalories = 0;
        double comparableActualCalories = 0;

        for (DailyNutritionHistoryData record : records) {

            if (record.hasPlannedCalories()) {
                totalPlannedCalories += record
                        .getPlannedNutrition().getCalories();
                plannedDays++;
            }

            if (record.hasActualCalories()) {
                totalActualCalories += record
                        .getActualNutrition().getCalories();
                actualDays++;
            }

            if (record.hasComparableData()) {
                comparablePlannedCalories += record
                        .getPlannedNutrition().getCalories();

                comparableActualCalories += record
                        .getActualNutrition().getCalories();
            }
        }

        Double averagePlanned = plannedDays == 0
                ? null
                : totalPlannedCalories / plannedDays;

        Double averageActual = actualDays == 0
                ? null
                : totalActualCalories / actualDays;

        Double percentage = comparablePlannedCalories == 0
                ? null
                : comparableActualCalories
                / comparablePlannedCalories * 100.0;

        return new DietHistoryOutputData(
                weekStart,
                records,
                averagePlanned,
                averageActual,
                percentage);
    }
}
