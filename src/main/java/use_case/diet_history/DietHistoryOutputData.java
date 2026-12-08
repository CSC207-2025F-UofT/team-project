package use_case.diet_history;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Contains the nutritional comparison for a selected week.
 * Null statistical values indicate insufficient data.
 */
public final class DietHistoryOutputData {

    private final LocalDate weekStart;
    private final List<DailyNutritionHistoryData> dailyRecords;

    private final Double averagePlannedCalories;
    private final Double averageActualCalories;
    private final Double calorieIntakePercentage;

    /**
     * Creates a new diet history output data instance.
     *
     * @param weekStart the Sunday of the selected week
     * @param dailyRecords the chronological daily nutrition records
     * @param averagePlannedCalories the average planned daily calories
     * @param averageActualCalories the average actual daily calories
     * @param calorieIntakePercentage the actual-to-planned calorie percentage
     */
    public DietHistoryOutputData(
            LocalDate weekStart,
            List<DailyNutritionHistoryData> dailyRecords,
            Double averagePlannedCalories,
            Double averageActualCalories,
            Double calorieIntakePercentage) {

        this.weekStart = Objects.requireNonNull(weekStart);
        this.dailyRecords = List.copyOf(dailyRecords);
        this.averagePlannedCalories = averagePlannedCalories;
        this.averageActualCalories = averageActualCalories;
        this.calorieIntakePercentage = calorieIntakePercentage;
    }

    /**
     * Returns the week start.
     *
     * @return the week start
     */
    public LocalDate getWeekStart() {
        return weekStart;
    }

    /**
     * Returns the week end.
     *
     * @return the week end
     */
    public LocalDate getWeekEnd() {
        return weekStart.plusDays(6);
    }

    /**
     * Returns the daily records.
     *
     * @return the daily records
     */
    public List<DailyNutritionHistoryData> getDailyRecords() {
        return dailyRecords;
    }

    /**
     * Returns the average planned calories.
     *
     * @return the average planned calories
     */
    public Double getAveragePlannedCalories() {
        return averagePlannedCalories;
    }

    /**
     * Returns the average actual calories.
     *
     * @return the average actual calories
     */
    public Double getAverageActualCalories() {
        return averageActualCalories;
    }

    /**
     * Returns the calorie intake percentage.
     *
     * @return the calorie intake percentage
     */
    public Double getCalorieIntakePercentage() {
        return calorieIntakePercentage;
    }
}
