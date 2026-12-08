package data_access.user_history.persistence;

import entity.DailyFoodLog;
import entity.DailyMealPlan;
import entity.MealSchedule;
import entity.PlannedMeal;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Maintains the in-memory state of the user history repository.
 *
 * Converts between persisted JSON data and validated domain entities.
 */
public final class UserHistoryState {

    private final Map<LocalDate, DailyMealPlan> plansByDate =
            new HashMap<>();

    private final Map<String, MealSchedule> schedulesByPlanId =
            new HashMap<>();

    private final Map<LocalDate, DailyFoodLog> logsByDate =
            new HashMap<>();

    /**
     * Restores repository state from persisted JSON data.
     *
     * @param data persisted user history
     * @return validated repository state
     */
    public static UserHistoryState fromJsonData(
            UserHistoryJsonData data) {

        UserHistoryState state = new UserHistoryState();

        if (data == null || data.days == null
                || !Integer.valueOf(1).equals(data.schemaVersion)) {
            throw new IllegalArgumentException(
                    "Invalid user history data.");
        }

        Set<LocalDate> existingDates = new HashSet<>();

        for (UserHistoryJsonData.DayData day : data.days) {

            if (day == null || day.date == null) {
                throw new IllegalArgumentException(
                        "History date is required.");
            }

            LocalDate date = LocalDate.parse(day.date);

            if (!existingDates.add(date)) {
                throw new IllegalArgumentException(
                        "Duplicate history date: " + date);
            }

            if ((day.plan == null) != (day.schedule == null)) {
                throw new IllegalArgumentException(
                        "Plan and schedule must exist together.");
            }

            if (day.plan != null) {

                DailyMealPlan plan =
                        UserHistoryJsonMapper.toDailyMealPlan(
                                date, day.plan);

                MealSchedule schedule =
                        UserHistoryJsonMapper.toMealSchedule(
                                day.schedule);

                state.createPlan(plan, schedule);
            }

            if (day.foodLog != null) {

                MealSchedule plannedSchedule =
                        day.plan == null
                                ? null
                                : state.findScheduleByPlanId(day.plan.id);

                DailyFoodLog log =
                        UserHistoryJsonMapper.toDailyFoodLog(
                                date,
                                day.foodLog,
                                plannedSchedule);

                state.putFoodLog(log);
            }
        }

        return state;
    }

    /**
     * Converts the current repository state to JSON-compatible data.
     *
     * @return complete user history data
     */
    public UserHistoryJsonData toJsonData() {

        UserHistoryJsonData data =
                UserHistoryJsonStorage.createEmptyData();

        Set<LocalDate> dates = new TreeSet<>();

        dates.addAll(plansByDate.keySet());
        dates.addAll(logsByDate.keySet());

        for (LocalDate date : dates) {

            UserHistoryJsonData.DayData day =
                    new UserHistoryJsonData.DayData();

            day.date = date.toString();

            DailyMealPlan plan = plansByDate.get(date);

            if (plan != null) {

                day.plan =
                        UserHistoryJsonMapper.toPlanData(plan);

                day.schedule =
                        UserHistoryJsonMapper.toScheduleData(
                                schedulesByPlanId.get(plan.getId()));
            }

            DailyFoodLog log = logsByDate.get(date);

            if (log != null) {
                day.foodLog =
                        UserHistoryJsonMapper.toFoodLogData(log);
            }

            data.days.add(day);
        }

        return data;
    }

    /**
     * Creates an independent copy of the repository state.
     *
     * @return copied repository state
     */
    public UserHistoryState copy() {
        return fromJsonData(toJsonData());
    }

    /**
     * Checks whether a meal plan exists for the specified date.
     *
     * @param date the selected calendar date
     * @return whether the condition is satisfied
     */
    public boolean existsByDate(LocalDate date) {
        return plansByDate.containsKey(date);
    }

    /**
     * Retrieves the meal plan for the specified date.
     *
     * @param date the selected calendar date
     * @return the resulting daily meal plan
     */
    public DailyMealPlan findPlanByDate(LocalDate date) {

        DailyMealPlan plan = plansByDate.get(date);

        return plan == null ? null : copyPlan(plan);
    }

    /**
     * Retrieves the schedule associated with a meal plan.
     *
     * @param planId the meal plan identifier
     * @return the resulting meal schedule
     */
    public MealSchedule findScheduleByPlanId(String planId) {

        MealSchedule schedule = schedulesByPlanId.get(planId);

        return schedule == null ? null : copySchedule(schedule);
    }

    /**
     * Retrieves the actual food log for the specified date.
     *
     * @param date the selected calendar date
     * @return the resulting daily food log
     */
    public DailyFoodLog findLogByDate(LocalDate date) {

        DailyFoodLog log = logsByDate.get(date);

        return log == null ? null : copyLog(log);
    }

    /**
     * Creates a new daily plan together with its schedule.
     */
    public void createPlan(
            DailyMealPlan plan,
            MealSchedule schedule) {

        validatePlanAndSchedule(plan, schedule);

        if (existsByDate(plan.getDate())) {
            throw new IllegalArgumentException(
                    "A plan already exists for this date.");
        }

        if (schedulesByPlanId.containsKey(plan.getId())) {
            throw new IllegalArgumentException(
                    "A plan with this ID already exists.");
        }

        DailyMealPlan copiedPlan = copyPlan(plan);
        MealSchedule copiedSchedule = copySchedule(schedule);

        plansByDate.put(plan.getDate(), copiedPlan);

        schedulesByPlanId.put(
                plan.getId(), copiedSchedule);
    }

    /**
     * Updates an existing plan while retaining its schedule.
     */
    public void updatePlan(DailyMealPlan plan) {

        requireExistingPlan(plan);

        MealSchedule schedule =
                schedulesByPlanId.get(plan.getId());

        validatePlanAndSchedule(plan, schedule);

        plansByDate.put(
                plan.getDate(), copyPlan(plan));
    }

    /**
     * Updates an existing plan and its associated schedule together.
     */
    public void updatePlanAndSchedule(
            DailyMealPlan plan,
            MealSchedule schedule) {

        requireExistingPlan(plan);

        validatePlanAndSchedule(plan, schedule);

        DailyMealPlan copiedPlan = copyPlan(plan);
        MealSchedule copiedSchedule = copySchedule(schedule);

        plansByDate.put(plan.getDate(), copiedPlan);

        schedulesByPlanId.put(
                plan.getId(), copiedSchedule);
    }

    /**
     * Stores a daily food log independently of its meal plan.
     */
    public void putFoodLog(DailyFoodLog log) {

        if (log == null) {
            throw new IllegalArgumentException(
                    "Daily food log is required.");
        }

        logsByDate.put(
                log.getDate(), copyLog(log));
    }

    /**
     * Validates that the supplied plan matches an existing plan.
     *
     * @param plan the daily meal plan
     */
    private void requireExistingPlan(DailyMealPlan plan) {

        if (plan == null) {
            throw new IllegalArgumentException(
                    "Daily meal plan is required.");
        }

        DailyMealPlan existing =
                plansByDate.get(plan.getDate());

        if (existing == null
                || !existing.getId().equals(plan.getId())) {

            throw new IllegalArgumentException(
                    "The plan to update does not exist.");
        }
    }

    /**
     * Validates the relationship between a plan and its meal schedule.
     *
     * @param plan the daily meal plan
     * @param schedule the meal schedule
     */
    private static void validatePlanAndSchedule(
            DailyMealPlan plan,
            MealSchedule schedule) {

        if (plan == null || schedule == null) {
            throw new IllegalArgumentException(
                    "Plan and schedule are required.");
        }

        for (PlannedMeal meal : plan.getPlannedMeals()) {

            if (schedule.getSlotById(
                    meal.getMealSlotId()) == null) {

                throw new IllegalArgumentException(
                        "A planned meal has no matching slot.");
            }
        }
    }

    /**
     * Creates an independent copy of a daily meal plan.
     *
     * @param plan the daily meal plan
     * @return the resulting daily meal plan
     */
    private static DailyMealPlan copyPlan(
            DailyMealPlan plan) {

        return UserHistoryJsonMapper.toDailyMealPlan(
                plan.getDate(),
                UserHistoryJsonMapper.toPlanData(plan));
    }

    /**
     * Creates an independent copy of a meal schedule.
     *
     * @param schedule the meal schedule
     * @return the resulting meal schedule
     */
    private static MealSchedule copySchedule(
            MealSchedule schedule) {

        return UserHistoryJsonMapper.toMealSchedule(
                UserHistoryJsonMapper.toScheduleData(schedule));
    }

    /**
     * Creates an independent copy of a daily food log.
     *
     * @param log the daily food log
     * @return the resulting daily food log
     */
    private static DailyFoodLog copyLog(
            DailyFoodLog log) {

        return UserHistoryJsonMapper.toDailyFoodLog(
                log.getDate(),
                UserHistoryJsonMapper.toFoodLogData(log));
    }
}
