package use_case.actual_meal.food;

/** Result of adding a consumed food portion. */
public final class AddActualFoodOutputData {
    private final String slotName;
    private final String foodName;

    public AddActualFoodOutputData(String slotName, String foodName) {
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
