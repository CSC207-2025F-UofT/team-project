package use_case.daily_summary;

import entity.DailyFoodLog;
import entity.DailyMealPlan;
import entity.FoodPortion;
import entity.MealSchedule;
import entity.MealSlot;
import entity.NutritionTotals;
import entity.PlannedMeal;
import entity.RecordedMeal;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Interactor for viewing planned and actual daily nutrition.
 */
public class DailySummaryInteractor
        implements DailySummaryInputBoundary {

    private final DailySummaryDataAccessInterface dataAccess;
    private final DailySummaryOutputBoundary presenter;

    /**
     * Creates a new daily summary interactor instance.
     *
     * @param dataAccess the repository used to retrieve data
     * @param presenter the output boundary for the use case
     */
    public DailySummaryInteractor(
            DailySummaryDataAccessInterface dataAccess,
            DailySummaryOutputBoundary presenter) {

        this.dataAccess = Objects.requireNonNull(dataAccess);
        this.presenter = Objects.requireNonNull(presenter);
    }

    /**
     * Executes the requested use case.
     *
     * @param inputData the use case request
     */
    @Override
    public void execute(DailySummaryInputData inputData) {

        if (inputData == null || inputData.getDate() == null) {
            presenter.prepareFailView("Please select a valid date.");
            return;
        }

        LocalDate date = inputData.getDate();
        DailySummaryOutputData outputData;

        try {
            DailyMealPlan plan = dataAccess.findPlanByDate(date);
            DailyFoodLog log = dataAccess.findLogByDate(date);

            MealSchedule schedule = plan == null
                    ? null
                    : dataAccess.findScheduleByPlanId(plan.getId());

            List<MealSummaryData> plannedMeals =
                    buildPlannedMeals(plan, schedule);
            List<MealSummaryData> actualMeals =
                    buildActualMeals(log);

            NutritionTotals plannedTotal = plan == null
                    ? new NutritionTotals(0, 0, 0, 0)
                    : plan.getTotalNutrition();

            NutritionTotals actualTotal = log == null
                    ? new NutritionTotals(0, 0, 0, 0)
                    : log.getTotalNutrition();

            outputData = new DailySummaryOutputData(
                    date,
                    plannedMeals,
                    actualMeals,
                    plannedTotal,
                    actualTotal,
                    plan != null
            );

        } catch (RuntimeException e) {
            presenter.prepareFailView(
                    "Unable to retrieve the daily summary.");
            return;
        }

        presenter.prepareSuccessView(outputData);
    }

    /**
     * Builds nutritional summaries for planned meal slots.
     *
     * @param plan the daily meal plan
     * @param schedule the meal schedule
     * @return the resulting list<meal summary data>
     */
    private List<MealSummaryData> buildPlannedMeals(
            DailyMealPlan plan,
            MealSchedule schedule) {

        Map<String, String> slots = new LinkedHashMap<>();

        if (schedule != null) {
            for (MealSlot slot : schedule.getSlots()) {
                slots.put(slot.getId(), slot.getName());
            }
        }

        if (plan != null) {
            for (PlannedMeal meal : plan.getPlannedMeals()) {
                slots.putIfAbsent(
                        meal.getMealSlotId(),
                        meal.getMealSlotId()
                );
            }
        }

        List<MealSummaryData> summaries = new ArrayList<>();

        for (Map.Entry<String, String> slot : slots.entrySet()) {
            summaries.add(buildPlannedMealSummary(
                    slot.getKey(),
                    slot.getValue(),
                    plan
            ));
        }

        return summaries;
    }

    /**
     * Builds nutritional summaries for recorded meal slots.
     *
     * @param log the daily food log
     * @return the resulting list<meal summary data>
     */
    private List<MealSummaryData> buildActualMeals(DailyFoodLog log) {
        Map<String, String> slots = new LinkedHashMap<>();

        if (log != null) {
            for (MealSlot slot : log.getActualSlots()) {
                slots.put(slot.getId(), slot.getName());
            }
            for (RecordedMeal meal : log.getRecordedMeals()) {
                slots.putIfAbsent(meal.getMealSlotId(), meal.getMealSlotId());
            }
        }

        List<MealSummaryData> summaries = new ArrayList<>();
        for (Map.Entry<String, String> slot : slots.entrySet()) {
            summaries.add(buildActualMealSummary(slot.getKey(), slot.getValue(), log));
        }
        return summaries;
    }

    /**
     * Creates the planned nutrition summary for one meal slot.
     *
     * @param slotId the meal slot identifier
     * @param slotName the meal slot display name
     * @param plan the daily meal plan
     * @return the resulting meal summary data
     */
    private MealSummaryData buildPlannedMealSummary(
            String slotId,
            String slotName,
            DailyMealPlan plan) {

        List<FoodPortion> plannedPortions = new ArrayList<>();
        NutritionTotals plannedTotal =
                new NutritionTotals(0, 0, 0, 0);

        if (plan != null) {
            PlannedMeal meal = plan.getMealBySlotId(slotId);

            if (meal != null) {
                plannedPortions.addAll(meal.getPortions());
                plannedTotal = meal.getTotalNutrition();
            }
        }

        return new MealSummaryData(
                slotId, slotName, plannedPortions, List.of(), plannedTotal,
                new NutritionTotals(0, 0, 0, 0)
        );
    }

    /**
     * Aggregates recorded portions and nutrition for one meal slot.
     *
     * @param slotId the meal slot identifier
     * @param slotName the meal slot display name
     * @param log the daily food log
     * @return the resulting meal summary data
     */
    private MealSummaryData buildActualMealSummary(
            String slotId, String slotName, DailyFoodLog log) {
        List<FoodPortion> actualPortions = new ArrayList<>();
        NutritionTotals actualTotal = new NutritionTotals(0, 0, 0, 0);

        if (log != null) {
            for (RecordedMeal meal : log.getRecordedMeals()) {
                if (slotId.equals(meal.getMealSlotId())) {
                    actualPortions.addAll(meal.getPortions());
                    actualTotal =
                            actualTotal.add(meal.getTotalNutrition());
                }
            }
        }

        return new MealSummaryData(
                slotId,
                slotName,
                List.of(),
                actualPortions,
                new NutritionTotals(0, 0, 0, 0),
                actualTotal
        );
    }
}
