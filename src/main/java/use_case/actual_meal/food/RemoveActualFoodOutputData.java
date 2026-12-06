package use_case.actual_meal.food;

/** Result of removing one consumed food portion. */
public final class RemoveActualFoodOutputData {
    private final String slotName;
    private final String foodName;

    public RemoveActualFoodOutputData(String slotName, String foodName) {
        this.slotName = slotName;
        this.foodName = foodName;
    }

    public String getSlotName() {
        return slotName;
    }

    public String getFoodName() {
        return foodName;
    }
}
