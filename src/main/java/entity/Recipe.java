package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A recipe in the user's collection. Starts as a copy of a TheMealDB recipe,
 * then the user can edit its notes, ingredients and servings.
 *
 * <p>Identity is {@code apiId}: a recipe can be saved only once, so the
 * TheMealDB id is unique within the collection.</p>
 */
public class Recipe {
    /** TheMealDB gives no serving count, so new recipes start with this. */
    public static final int DEFAULT_SERVINGS = 1;

    private final String apiId;
    private final String name;
    private final String category;
    private final List<Ingredient> ingredients;
    private final String instructions;
    private final String imageUrl;
    private int servings;
    private String userNotes;

    /**
     * Creates a recipe fresh from the API, with default servings and no notes.
     */
    public Recipe(String apiId, String name, String category, List<Ingredient> ingredients,
                  String instructions, String imageUrl) {
        this(apiId, name, category, ingredients, instructions, imageUrl, DEFAULT_SERVINGS, "");
    }

    /**
     * Creates a recipe with every field set, for example when loading a saved,
     * edited recipe from the database.
     **/
    public Recipe(String apiId, String name, String category, List<Ingredient> ingredients,
                  String instructions, String imageUrl, int servings, String userNotes) {
        if (apiId == null || apiId.isBlank()) {
            throw new IllegalArgumentException("Recipe apiId must not be blank.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Recipe name must not be blank.");
        }
        if (ingredients == null) {
            throw new IllegalArgumentException("Ingredients must not be null.");
        }
        for (Ingredient ingredient : ingredients) {
            if (ingredient == null) {
                throw new IllegalArgumentException("Ingredients must not contain null.");
            }
        }

        checkServings(servings);
        this.apiId = apiId;
        this.name = name;
        this.category = category == null ? "" : category;
        this.ingredients = new ArrayList<>(ingredients);
        this.instructions = instructions == null ? "" : instructions;
        this.imageUrl = imageUrl == null ? "" : imageUrl;
        this.servings = servings;
        this.userNotes = userNotes == null ? "" : userNotes;
    }

    public String getApiId() {
        return apiId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    /**
     * Returns a read-only view of the ingredients. Use
     * {@link #replaceIngredientAt(int, Ingredient)} to change one.
     */
    public List<Ingredient> getIngredients() {
        return Collections.unmodifiableList(ingredients);
    }

    public String getInstructions() {
        return instructions;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getServings() {
        return servings;
    }

    public String getUserNotes() {
        return userNotes;
    }

    /**
     * Replaces the user's notes. Null clears them.
     */
    public void updateNotes(String notes) {
        this.userNotes = notes == null ? "" : notes;
    }

    /**
     * Replaces the ingredient at one position. Works when the list holds
     * identical ingredients, because it never searches the list.
     *
     * @param index       the position to replace, from 0 to size - 1
     * @param replacement the new ingredient
     * @throws IllegalArgumentException if replacement is null or index is out
     *                                  of range
     */
    public void replaceIngredientAt(int index, Ingredient replacement) {
        if (replacement == null) {
            throw new IllegalArgumentException("Replacement ingredient must not be null.");
        }
        if (index < 0 || index >= ingredients.size()) {
            throw new IllegalArgumentException("No ingredient at index " + index + ".");
        }
        ingredients.set(index, replacement);
    }

    /**
     * Sets how many servings the recipe makes.
     *
     * @throws IllegalArgumentException if servings is below 1
     */
    public void setServings(int servings) {
        checkServings(servings);
        this.servings = servings;
    }

    /**
     * Takes a snapshot of everything the user can edit: servings, notes and
     * ingredients. Used to undo an edit (Memento pattern: Recipe is the
     * originator).
     *
     * @return a snapshot of this recipe's current editable state
     */
    public Memento createMemento() {
        return new Memento(apiId, servings, userNotes, ingredients);
    }

    /**
     * Puts back the servings, notes and ingredients from a snapshot this recipe
     * made earlier. Only Recipe can read a snapshot, so this is the one place
     * that restores its private fields.
     *
     * @param memento a snapshot from {@link #createMemento()} on this recipe
     * @throws IllegalArgumentException if memento is null or was made by a
     *                                  different recipe
     */
    public void restore(Memento memento) {
        if (memento == null) {
            throw new IllegalArgumentException("Memento must not be null.");
        }
        if (!apiId.equals(memento.apiId)) {
            throw new IllegalArgumentException(
                    "This snapshot belongs to recipe " + memento.apiId + ", not " + apiId + ".");
        }
        this.servings = memento.servings;
        this.userNotes = memento.userNotes;
        this.ingredients.clear();
        this.ingredients.addAll(memento.ingredients);
    }

    private static void checkServings(int servings) {
        if (servings < 1) {
            throw new IllegalArgumentException("Servings must be at least 1.");
        }
    }

    /**
     * A snapshot of a recipe's editable state (the Memento in the Memento
     * pattern). It has no public methods: whoever stores it (the caretaker) can
     * keep it and hand it back, but only {@link Recipe} can read what is inside.
     * Immutable.
     */
    public static final class Memento {
        private final String apiId;
        private final int servings;
        private final String userNotes;
        private final List<Ingredient> ingredients;

        private Memento(String apiId, int servings, String userNotes,
                        List<Ingredient> ingredients) {
            this.apiId = apiId;
            this.servings = servings;
            this.userNotes = userNotes;
            this.ingredients = List.copyOf(ingredients);
        }
    }

}