package use_case.daily_summary;

import entity.NutritionTotals;

import java.time.LocalDate;
import java.util.List;

/**
 * Data transfer object for the daily summary output.
 */
public class DailySummaryOutputData {

    private final LocalDate date;
    private final List<MealSummaryData> mealSummaries;
    private final NutritionTotals plannedTotal;
    private final NutritionTotals actualTotal;

    public DailySummaryOutputData(
            LocalDate date,
            List<MealSummaryData> mealSummaries,
            NutritionTotals plannedTotal,
            NutritionTotals actualTotal) {

        this.date = date;
        this.mealSummaries = List.copyOf(mealSummaries);
        this.plannedTotal = plannedTotal;
        this.actualTotal = actualTotal;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<MealSummaryData> getMealSummaries() {
        return mealSummaries;
    }

    public NutritionTotals getPlannedTotal() {
        return plannedTotal;
    }

    public NutritionTotals getActualTotal() {
        return actualTotal;
    }
}
