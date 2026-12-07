package use_case.actual_meal.actual_portion.remove_actual_portion;

/** Result of removing one consumed food portion. */
public final class RemoveActualPortionOutputData {
    private final String slotName;
    private final String foodName;

    public RemoveActualPortionOutputData(String slotName, String foodName) {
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
