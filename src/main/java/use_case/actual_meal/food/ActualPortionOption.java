package use_case.actual_meal.food;

/** Identifies one consumed portion, including duplicates of the same food. */
public final class ActualPortionOption {
    private final String recordedMealId;
    private final int portionIndex;
    private final String foodName;
    private final double grams;

    public ActualPortionOption(String recordedMealId, int portionIndex,
                               String foodName, double grams) {
        this.recordedMealId = recordedMealId;
        this.portionIndex = portionIndex;
        this.foodName = foodName;
        this.grams = grams;
    }

    public String getRecordedMealId() {
        return recordedMealId;
    }

    public int getPortionIndex() {
        return portionIndex;
    }

    public String getFoodName() {
        return foodName;
    }

    public double getGrams() {
        return grams;
    }
}
