package use_case.daily_summary;

import entity.NutritionTotals;

import java.time.LocalDate;
import java.util.List;

/**
 * Data transfer object for the daily summary output.
 */
public class DailySummaryOutputData {

    private final LocalDate date;
    private final List<MealSummaryData> plannedMeals;
    private final List<MealSummaryData> actualMeals;
    private final NutritionTotals plannedTotal;
    private final NutritionTotals actualTotal;
    private final boolean planExists;

    public DailySummaryOutputData(
            LocalDate date,
            List<MealSummaryData> plannedMeals,
            List<MealSummaryData> actualMeals,
            NutritionTotals plannedTotal,
            NutritionTotals actualTotal,
            boolean planExists) {

        this.date = date;
        this.plannedMeals = List.copyOf(plannedMeals);
        this.actualMeals = List.copyOf(actualMeals);
        this.plannedTotal = plannedTotal;
        this.actualTotal = actualTotal;
        this.planExists = planExists;
    }

    public LocalDate getDate() {
        return date;
    }

    public List<MealSummaryData> getPlannedMeals() {
        return plannedMeals;
    }

    public List<MealSummaryData> getActualMeals() {
        return actualMeals;
    }

    public NutritionTotals getPlannedTotal() {
        return plannedTotal;
    }

    public NutritionTotals getActualTotal() {
        return actualTotal;
    }

    public boolean isPlanExists() {
        return planExists;
    }
}
