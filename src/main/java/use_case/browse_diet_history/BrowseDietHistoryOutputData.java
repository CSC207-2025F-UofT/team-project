package use_case.browse_diet_history;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Contains the nutritional comparison for a selected week.
 * Null statistical values indicate insufficient data.
 */
public final class BrowseDietHistoryOutputData {

    private final LocalDate weekStart;
    private final List<DailyNutritionHistoryData> dailyRecords;

    private final Double averagePlannedCalories;
    private final Double averageActualCalories;
    private final Double calorieIntakePercentage;

    public BrowseDietHistoryOutputData(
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

    public LocalDate getWeekStart() {
        return weekStart;
    }

    public LocalDate getWeekEnd() {
        return weekStart.plusDays(6);
    }

    public List<DailyNutritionHistoryData> getDailyRecords() {
        return dailyRecords;
    }

    public Double getAveragePlannedCalories() {
        return averagePlannedCalories;
    }

    public Double getAverageActualCalories() {
        return averageActualCalories;
    }

    public Double getCalorieIntakePercentage() {
        return calorieIntakePercentage;
    }
}
