package use_case.meal_generator.generate;

/** Holds a Food Bank item's ID, name, and calories per 100 grams for the ingredient picker. */
public final class MealGeneratorOption {
    private final String foodId;
    private final String name;
    private final double caloriesPer100g;

    public MealGeneratorOption(String foodId, String name, double caloriesPer100g) {
        this.foodId = foodId;
        this.name = name;
        this.caloriesPer100g = caloriesPer100g;
    }

    public String getFoodId() {
        return foodId;
    }

    public String getName() {
        return name;
    }

    public double getCaloriesPer100g() {
        return caloriesPer100g;
    }
}
