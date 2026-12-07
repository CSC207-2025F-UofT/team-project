package use_case.actual_meal.actual_portion.add_actual_portion;

/** Result of adding a consumed food portion. */
public final class AddActualPortionOutputData {
    private final String slotName;
    private final String foodName;

    public AddActualPortionOutputData(String slotName, String foodName) {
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
