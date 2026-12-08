package use_case.diet_history;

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

    /**
     * Creates a new daily nutrition history data instance.
     *
     * @param date the selected calendar date
     * @param plannedNutrition the planned nutritional totals
     * @param actualNutrition the actual nutritional totals
     */
    public DailyNutritionHistoryData(
            LocalDate date,
            NutritionTotals plannedNutrition,
            NutritionTotals actualNutrition) {

        this.date = Objects.requireNonNull(date);
        this.plannedNutrition = plannedNutrition;
        this.actualNutrition = actualNutrition;
    }

    /**
     * Returns the date.
     *
     * @return the date
     */
    public LocalDate getDate() {
        return date;
    }

    /**
     * Returns the planned nutrition.
     *
     * @return the planned nutrition
     */
    public NutritionTotals getPlannedNutrition() {
        return plannedNutrition;
    }

    /**
     * Returns the actual nutrition.
     *
     * @return the actual nutrition
     */
    public NutritionTotals getActualNutrition() {
        return actualNutrition;
    }

    /**
     * Checks whether planned data is available.
     *
     * @return whether the condition is satisfied
     */
    public boolean hasPlannedData() {
        return plannedNutrition != null;
    }

    /**
     * Checks whether actual data is available.
     *
     * @return whether the condition is satisfied
     */
    public boolean hasActualData() {
        return actualNutrition != null;
    }

    /**
     * Checks whether planned calories is available.
     *
     * @return whether the condition is satisfied
     */
    public boolean hasPlannedCalories() {
        return hasPlannedData() && plannedNutrition.isKnown(NutritionTotals.MISSING_CALORIES);
    }

    /**
     * Checks whether actual calories is available.
     *
     * @return whether the condition is satisfied
     */
    public boolean hasActualCalories() {
        return hasActualData() && actualNutrition.isKnown(NutritionTotals.MISSING_CALORIES);
    }

    /**
     * Checks whether both planned and actual calories are available.
     *
     * @return whether the condition is satisfied
     */
    public boolean hasComparableData() {
        return hasPlannedCalories() && hasActualCalories();
    }
}
