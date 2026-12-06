package use_case.food_bank.edit_food;

/**
 * Output data for a successful Edit Food operation.
 *
 * <p>Transfers updated food information from the Edit Food
 * interactor to the presenter without exposing the data
 * access implementation or mutable application state.</p>
 *
 * <p>The food ID remains unchanged during editing, allowing
 * the Food Bank view to identify and reselect the updated
 * food after refreshing its contents.</p>
 *
 * <p>All nutritional values are expressed per 100 grams.</p>
 *
 * <p>This class is immutable and contains no presentation
 * formatting or business logic.</p>
 */
public class EditFoodOutputData {

    private final String foodId;
    private final String name;
    private final double calories;
    private final double protein;
    private final double carbs;
    private final double fat;

    /**
     * Constructs output data representing an updated food item.
     *
     * @param foodId unique identifier of the updated food
     * @param name updated food name
     * @param calories calories per 100 grams
     * @param protein protein in grams per 100 grams
     * @param carbs carbohydrates in grams per 100 grams
     * @param fat fat in grams per 100 grams
     */
    public EditFoodOutputData(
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
     * Returns the unchanged unique identifier of the updated food.
     *
     * @return food ID
     */
    public String getFoodId() {
        return foodId;
    }

    /**
     * Returns the updated food name.
     *
     * @return food name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the updated calorie value.
     *
     * @return calories per 100 grams
     */
    public double getCalories() {
        return calories;
    }

    /**
     * Returns the updated protein value.
     *
     * @return protein in grams per 100 grams
     */
    public double getProtein() {
        return protein;
    }

    /**
     * Returns the updated carbohydrate value.
     *
     * @return carbohydrates in grams per 100 grams
     */
    public double getCarbs() {
        return carbs;
    }

    /**
     * Returns the updated fat value.
     *
     * @return fat in grams per 100 grams
     */
    public double getFat() {
        return fat;
    }
}