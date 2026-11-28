package use_case.meal_generator;

import java.util.List;

public enum RecipeCuisine {
    ANY("All cuisines", ""),
    CHINESE("Chinese", "Chinese", "Chinese"),
    JAPANESE("Japanese", "Japanese", "Japanese"),
    WESTERN("Western", "American,British,French,Italian,Spanish",
            "American", "British", "French", "Italian", "Spanish"),
    THAI("Thai", "Thai", "Thai");

    private final String label;
    final String spoonacularCuisine;
    final List<String> mealDbAreas;

    RecipeCuisine(String label, String spoonacularCuisine, String... mealDbAreas) {
        this.label = label;
        this.spoonacularCuisine = spoonacularCuisine;
        this.mealDbAreas = List.of(mealDbAreas);
    }

    @Override
    public String toString() {
        return label;
    }
}
