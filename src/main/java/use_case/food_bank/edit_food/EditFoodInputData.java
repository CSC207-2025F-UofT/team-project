package use_case.food_bank.edit_food;

/**
 * Input data for the Edit Food use case.
 *
 * <p>Transfers the information required to update an existing
 * food item from the controller to the interactor.</p>
 *
 * <p>The food ID identifies the existing record and must remain
 * unchanged during editing. The name and nutritional values
 * represent the user's requested updates.</p>
 *
 * <p>All nutritional values are expressed per 100 grams.</p>
 *
 * <p>This class is immutable and contains no business logic.
 * Validation is performed by the EditFoodInteractor.</p>
 */
public class EditFoodInputData {

    private final String foodId;
    private final String name;
    private final double calories;
    private final double protein;
    private final double carbs;
    private final double fat;

    /**
     * Constructs input data for updating an existing food.
     *
     * @param foodId unique identifier of the existing food
     * @param name updated food name
     * @param calories updated calories per 100 grams
     * @param protein updated protein in grams per 100 grams
     * @param carbs updated carbohydrates in grams per 100 grams
     * @param fat updated fat in grams per 100 grams
     */
    public EditFoodInputData(
            String foodId,
            String name,
            double calories,
            double protein,
            double carbs,
            double fat) {

        this.foodId = foodId;
        this.name = name;
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }

    /**
     * Returns the ID of the food being edited.
     *
     * @return existing food ID
     */
    public String getFoodId() {
        return foodId;
    }

    /**
     * Returns the requested food name.
     *
     * @return updated food name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the requested calorie value.
     *
     * @return calories per 100 grams
     */
    public double getCalories() {
        return calories;
    }

    /**
     * Returns the requested protein value.
     *
     * @return protein in grams per 100 grams
     */
    public double getProtein() {
        return protein;
    }

    /**
     * Returns the requested carbohydrate value.
     *
     * @return carbohydrates in grams per 100 grams
     */
    public double getCarbs() {
        return carbs;
    }

    /**
     * Returns the requested fat value.
     *
     * @return fat in grams per 100 grams
     */
    public double getFat() {
        return fat;
    }
}