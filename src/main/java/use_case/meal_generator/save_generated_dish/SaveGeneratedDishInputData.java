package use_case.meal_generator.save_generated_dish;

import entity.NutritionTotals;

import java.time.LocalDate;

/** Identifies the meal-plan destination and generated dish to save. */
public final class SaveGeneratedDishInputData {
    public final LocalDate date;
    public final String mealSlotId;
    public final DishSnapshot dish;

    public SaveGeneratedDishInputData(LocalDate date, String mealSlotId, DishSnapshot dish) {
        this.date = date;
        this.mealSlotId = mealSlotId;
        this.dish = dish;
    }

    /** The title, weight, and nutrition of a generated dish at the time it was generated. */
    public static final class DishSnapshot {
        public final String title;
        public final double grams;
        public final NutritionTotals nutrition;

        public DishSnapshot(String title, double grams, NutritionTotals nutrition) {
            this.title = title;
            this.grams = grams;
            this.nutrition = nutrition;
        }
    }
}
