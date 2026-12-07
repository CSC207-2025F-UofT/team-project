package use_case.actual_meal.actual_portion.change_actual_portion;

/** Result of resizing one consumed food portion. */
public final class ChangeActualPortionOutputData {
    private final String slotName;
    private final String foodName;
    private final double grams;

    public ChangeActualPortionOutputData(String slotName, String foodName,
                                         double grams) {
        this.slotName = slotName;
        this.foodName = foodName;
        this.grams = grams;
    }

    public String getSlotName() {
        return slotName;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getGrams() {
        return grams;
    }
}
