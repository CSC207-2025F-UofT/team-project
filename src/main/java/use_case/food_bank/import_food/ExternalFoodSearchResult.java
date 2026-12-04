package use_case.food_bank.import_food;

/**
 * Data transfer object representing a food retrieved from
 * an external nutritional database.
 *
 * <p>Contains the food's external identifier, display name,
 * and nutritional values normalized to 100 grams.</p>
 *
 * <p>This class is independent of any specific API provider.
 * External data access implementations are responsible for
 * converting provider-specific responses into this format.</p>
 *
 * <p>External search results are not automatically saved to
 * the local Food Bank. A selected result must be explicitly
 * confirmed by the user and passed to the existing Add Food
 * use case before it becomes a locally stored food.</p>
 *
 * <p>All nutritional values are expressed per 100 grams:
 * calories in kilocalories and macronutrients in grams.</p>
 */
public final class ExternalFoodSearchResult {

    /** Identifier assigned by the external database. */
    private final String externalId;

    /** Name of the food returned by the external database. */
    private final String name;

    /** Energy in kilocalories per 100 grams. */
    private final double calories;

    /** Protein in grams per 100 grams. */
    private final double protein;

    /** Carbohydrates in grams per 100 grams. */
    private final double carbs;

    /** Fat in grams per 100 grams. */
    private final double fat;

    /**
     * Constructs an external food search result.
     *
     * @param externalId identifier assigned by the external provider
     * @param name display name of the food
     * @param calories kilocalories per 100 grams
     * @param protein protein in grams per 100 grams
     * @param carbs carbohydrates in grams per 100 grams
     * @param fat fat in grams per 100 grams
     * @throws IllegalArgumentException if the identifier or name
     *         is blank, or if any nutritional value is negative,
     *         infinite, or NaN
     */
    public ExternalFoodSearchResult(
            String externalId,
            String name,
            double calories,
            double protein,
            double carbs,
            double fat) {

        if (externalId == null || externalId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "External food ID cannot be empty.");
        }

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Food name cannot be empty.");
        }

        validateNutrition(calories, "Calories");
        validateNutrition(protein, "Protein");
        validateNutrition(carbs, "Carbohydrates");
        validateNutrition(fat, "Fat");

        this.externalId = externalId.trim();
        this.name = name.trim();
        this.calories = calories;
        this.protein = protein;
        this.carbs = carbs;
        this.fat = fat;
    }

    /**
     * Validates that a nutritional value is finite and
     * nonnegative.
     *
     * @param value nutritional value to validate
     * @param label name of the nutrient
     * @throws IllegalArgumentException if the value is invalid
     */
    private static void validateNutrition(
            double value,
            String label) {

        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(
                    label + " must be finite and nonnegative.");
        }
    }

    /**
     * Returns the identifier assigned by the external provider.
     *
     * @return external food identifier
     */
    public String getExternalId() {
        return externalId;
    }

    /**
     * Returns the food's display name.
     *
     * @return food name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the energy content per 100 grams.
     *
     * @return calories in kilocalories
     */
    public double getCalories() {
        return calories;
    }

    /**
     * Returns the protein content per 100 grams.
     *
     * @return protein in grams
     */
    public double getProtein() {
        return protein;
    }

    /**
     * Returns the carbohydrate content per 100 grams.
     *
     * @return carbohydrates in grams
     */
    public double getCarbs() {
        return carbs;
    }

    /**
     * Returns the fat content per 100 grams.
     *
     * @return fat in grams
     */
    public double getFat() {
        return fat;
    }
}