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

    public MealSummaryData(
            String slotId,
            String slotName,
            List<FoodPortion> plannedPortions,
            List<FoodPortion> actualPortions,
            NutritionTotals plannedTotal,
            NutritionTotals actualTotal) {

        this.slotId = slotId;
        this.slotName = slotName;
        this.plannedPortions = List.copyOf(plannedPortions);
        this.actualPortions = List.copyOf(actualPortions);
        this.plannedTotal = plannedTotal;
        this.actualTotal = actualTotal;
    }

    public String getSlotId() {
        return slotId;
    }

    public String getSlotName() {
        return slotName;
    }

    public List<FoodPortion> getPlannedPortions() {
        return plannedPortions;
    }

    public List<FoodPortion> getActualPortions() {
        return actualPortions;
    }

    public NutritionTotals getPlannedTotal() {
        return plannedTotal;
    }

    public NutritionTotals getActualTotal() {
        return actualTotal;
    }
}