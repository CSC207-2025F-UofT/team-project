package use_case.daily_summary;

import entity.FoodPortion;
import entity.NutritionTotals;

import java.util.List;

/**
 * Read-only data for comparing planned and actual
 * nutrition within a meal slot.
 */
public class MealSummaryData {

    private final String slotId;
    private final String slotName;

    private final List<FoodPortion> plannedPortions;
    private final List<FoodPortion> actualPortions;

    private final NutritionTotals plannedTotal;
    private final NutritionTotals actualTotal;

    /**
     * Creates a read-only summary of planned and actual
     * nutrition for a meal slot.
     *
     * @param slotId the unique meal slot ID
     * @param slotName the display name of the meal slot
     * @param plannedPortions the planned food portions
     * @param actualPortions the recorded food portions
     * @param plannedTotal the total planned nutrition
     * @param actualTotal the total recorded nutrition
     */
    public MealSummaryData(
            String slotId,
            String slotName,
            List<FoodPortion> plannedPortions,
            List<FoodPortion> actualPortions,
            NutritionTotals plannedTotal,
            NutritionTotals actualTotal) {

        this.slotId = slotId;
        this.slotName = slotName;
        // Create unmodifiable copies to protect the summary data.
        this.plannedPortions = List.copyOf(plannedPortions);
        this.actualPortions = List.copyOf(actualPortions);
        this.plannedTotal = plannedTotal;
        this.actualTotal = actualTotal;
    }

    /**
     * Returns the slot id.
     *
     * @return the slot id
     */
    public String getSlotId() {
        return slotId;
    }

    /**
     * Returns the slot name.
     *
     * @return the slot name
     */
    public String getSlotName() {
        return slotName;
    }

    /**
     * Returns the planned portions.
     *
     * @return the planned portions
     */
    public List<FoodPortion> getPlannedPortions() {
        return plannedPortions;
    }

    /**
     * Returns the actual portions.
     *
     * @return the actual portions
     */
    public List<FoodPortion> getActualPortions() {
        return actualPortions;
    }

    /**
     * Returns the planned total.
     *
     * @return the planned total
     */
    public NutritionTotals getPlannedTotal() {
        return plannedTotal;
    }

    /**
     * Returns the actual total.
     *
     * @return the actual total
     */
    public NutritionTotals getActualTotal() {
        return actualTotal;
    }
}