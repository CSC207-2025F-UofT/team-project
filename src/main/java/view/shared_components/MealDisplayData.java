package view.shared_components;

import entity.FoodPortion;
import entity.NutritionTotals;

import java.util.List;
import java.util.Objects;

/**
 * Stores the display data for an individual meal slot.
 *
 * <p>This class allows meal display components to be reused
 * independently of any specific use case.</p>
 */
public class MealDisplayData {

    private final String slotId;
    private final String mealName;
    private final List<FoodPortion> portions;
    private final NutritionTotals total;

    /**
     * Creates the display data for a meal slot.
     *
     * @param slotId the unique meal slot identifier
     * @param mealName the display name of the meal
     * @param portions the food portions in the meal
     * @param total the total nutrition of the meal
     */
    public MealDisplayData(
            String slotId,
            String mealName,
            List<FoodPortion> portions,
            NutritionTotals total) {

        this.slotId = Objects.requireNonNull(slotId);
        this.mealName = Objects.requireNonNull(mealName);
        this.portions = List.copyOf(portions);
        this.total = Objects.requireNonNull(total);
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
     * Returns the meal name.
     *
     * @return the meal name
     */
    public String getMealName() {
        return mealName;
    }

    /**
     * Returns the portions.
     *
     * @return the portions
     */
    public List<FoodPortion> getPortions() {
        return portions;
    }

    /**
     * Returns the total.
     *
     * @return the total
     */
    public NutritionTotals getTotal() {
        return total;
    }
}
