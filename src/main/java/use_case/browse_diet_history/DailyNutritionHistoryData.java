package use_case.browse_diet_history;

import entity.NutritionTotals;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents planned and actual nutrition for a single date.
 * Null nutrition indicates unavailable data.
 */
public final class DailyNutritionHistoryData {

    private final LocalDate date;
    private final NutritionTotals plannedNutrition;
    private final NutritionTotals actualNutrition;

    public DailyNutritionHistoryData(
            LocalDate date,
            NutritionTotals plannedNutrition,
            NutritionTotals actualNutrition) {

        this.date = Objects.requireNonNull(date);
        this.plannedNutrition = plannedNutrition;
        this.actualNutrition = actualNutrition;
    }

    public LocalDate getDate() {
        return date;
    }

    public NutritionTotals getPlannedNutrition() {
        return plannedNutrition;
    }

    public NutritionTotals getActualNutrition() {
        return actualNutrition;
    }

    public boolean hasPlannedData() {
        return plannedNutrition != null;
    }

    public boolean hasActualData() {
        return actualNutrition != null;
    }

    public boolean hasPlannedCalories() {
        return hasPlannedData() && plannedNutrition.isKnown(NutritionTotals.MISSING_CALORIES);
    }

    public boolean hasActualCalories() {
        return hasActualData() && actualNutrition.isKnown(NutritionTotals.MISSING_CALORIES);
    }

    public boolean hasComparableData() {
        return hasPlannedCalories() && hasActualCalories();
    }
}
