package use_case.actual_meal.food;

/** Result of resizing one consumed food portion. */
public final class ChangeActualFoodOutputData {
    private final String slotName;
    private final String foodName;
    private final double grams;

    public ChangeActualFoodOutputData(String slotName, String foodName,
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
