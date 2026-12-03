package use_case.filter_recipe;
import entity.*;
import use_case.recipe.RecipeDataAccessInterface;

import java.sql.Array;
import java.util.*;

public class FilterRecipeInteractor implements FilterRecipeInputBoundary {
    private static final String[] NON_VEGETARIAN_INGREDIENTS = {"beef", "pork", "chicken", "turkey", "duck", "lamb", "veal",
            "meat", "bacon", "ham", "sausage", "salami", "pepperoni", "prosciutto", "pancetta", "lard", "gelatin",
            "fish", "salmon", "tuna", "cod", "trout", "anchovy", "anchovies", "shrimp", "prawn",
    "prawns", "crab", "lobster", "oyster", "oysters", "clam", "clams", "mussel", "mussels",
    "squid", "seafood", "bone"};

    private static final String[] NON_VEGAN_INGREDIENTS = {"egg", "eggs", "milk", "cream", "butter",
    "cheese", "yogurt", "yoghurt", "ghee", "honey", "whey", "casein", "mayonnaise", "custard"};

    private final RecipeDataAccessInterface recipeDAO;
    private final FilterRecipeOutputBoundary outputBoundary;
    public FilterRecipeInteractor(RecipeDataAccessInterface recipeDAO, FilterRecipeOutputBoundary outputBoundary){
        this.recipeDAO = recipeDAO;
        this.outputBoundary = outputBoundary;
    }

    @Override
    public List<String> getAvailableAreas(){
        return recipeDAO.getAreas();
    }

    @Override
    public void execute(FilterRecipeInputData inputData) {
        if (inputData == null) {
            outputBoundary.prepareFailView("No filter information provided");
            return;
        }
        String category = inputData.getCategory();
        if (category == null) {
            category = "";
        }
        category = category.trim();

        String area = inputData.getArea();
        if (area == null){
            area = "";
        }
        area = area.trim();

        DietaryPreference preference = inputData.getDietaryPreference();
        if (preference == null){
            preference = DietaryPreference.ANY;
        }

        if (category.isEmpty() && area.isEmpty() && preference == DietaryPreference.ANY) {
            outputBoundary.prepareFailView("Please select at least one filter");
            return;
        }

        String categoryName = category.toLowerCase(Locale.ROOT);
        if (preference != DietaryPreference.ANY && Arrays.asList("beef", "chicken", "pork", "lamb", "goat", "seafood").contains(categoryName)) {
            outputBoundary.prepareFailView("No recipes match the selected filters");
            return;
        }

        try {
            List<Recipe> candidates = findCandidateRecipes(category, area, preference);
            List<FilterRecipeOutputData.Match> matches = new ArrayList<>();
            Set<String> seenIDs = new HashSet<>();

            for (Recipe candidate : candidates) {
                if (candidate == null || candidate.getID() == null || candidate.getID().trim().isEmpty()) {
                    continue;
                }
                String id = candidate.getID();
                if (!seenIDs.add(id)) {
                    continue;
                }
                Recipe recipe = candidate;
                if (preference != DietaryPreference.ANY || (category.isEmpty() && !area.isEmpty())) {
                    recipe = recipeDAO.getRecipeByID(id);
                }
                if (recipe == null) {
                    continue;
                }
                if (!area.isEmpty() && (recipe.getArea() != null) && !recipe.getArea().isEmpty() && !area.equalsIgnoreCase(recipe.getArea())) {
                    continue;
                }
                if (preference != DietaryPreference.ANY && !matchesDiet(recipe, preference)) {
                    continue;
                }
                matches.add(new FilterRecipeOutputData.Match(recipe.getID(), recipe.getName(), recipe.getImageUrl(), recipe.getCategory()));
            }
            if (matches.isEmpty()) {
                outputBoundary.prepareFailView("No recipes match the selected filters");
                return;
            }
            outputBoundary.prepareSuccessView(new FilterRecipeOutputData(matches));
        } catch (RuntimeException ex) {
            outputBoundary.prepareFailView("Filtered recipes could not be loaded, please try again:(");
        }
    }
    private List<Recipe> findCandidateRecipes(String category, String area, DietaryPreference preference){
        if (!category.isEmpty() && !area.isEmpty()){
            List<Recipe> categoryRecipes = nonNullList(recipeDAO.filterByCategory(category));
            List<Recipe> areaRecipes = nonNullList(recipeDAO.filterByCategory(area));
            Set<String> areaIDs = new HashSet<>();
            for (Recipe recipe: areaRecipes){
                if (recipe != null && recipe.getID() != null){
                    areaIDs.add(recipe.getID());
                }
            }
            List<Recipe> matches = new ArrayList<>();
            for (Recipe recipe: categoryRecipes){
                if (recipe != null && areaIDs.contains(recipe.getID())){
                    matches.add(recipe);
                }
            }
            return matches;
        }

        if (category.isEmpty()){
            return nonNullList(recipeDAO.filterByCategory(category));
        }
        if (!area.isEmpty()){
            return nonNullList(recipeDAO.filterByCategory(area));
        }

        List<Recipe> candidates = new ArrayList<>();
        if (preference == DietaryPreference.VEGETARIAN){
            candidates.addAll(nonNullList(recipeDAO.filterByCategory("Vegetarian")));
        }
        candidates.addAll(nonNullList(recipeDAO.filterByCategory("Vegan")));
        return candidates;
    }
    private List<Recipe> nonNullList(List<Recipe> recipes){
        if (recipes == null){
            return new ArrayList<>();
        }
        return recipes;
    }
    private boolean matchesDiet(Recipe recipe, DietaryPreference preference){
        if (preference == DietaryPreference.ANY){
            return true;
        }
        List<Ingredient> ingredients = recipe.getIngredients();
        if (ingredients == null || ingredients.isEmpty()){
            return false;
        }
        for (Ingredient ingredient: ingredients) {
            if (ingredient == null || ingredient.getName() == null) {
                return false;
            }
            String name = normalize(ingredient.getName());
            if (name.isEmpty()) {
                return false;
            }
            if(isPlantBasedAlternative(name)){
                continue;
            }
            for (String forbidden : NON_VEGETARIAN_INGREDIENTS){
                if (name.contains(" " + forbidden + " ")){
                    return false;
                }
            }
            if (preference == DietaryPreference.VEGAN){
                for (String forbidden: NON_VEGAN_INGREDIENTS){
                    if (name.contains(" " + forbidden + " ")){
                        return false;
                    }
                }
            }
        }
        return true;
    }
    private String normalize(String name){
        String result = name.toLowerCase(Locale.ROOT);
        result = result.replaceAll("[^a-z]+", " ").trim();
        return " " + result + " ";
    }
    private boolean isPlantBasedAlternative(String name){
        if (name.contains("vegan") || name.contains("vegetarian") || name.contains("plant based") || name.contains("meat free")){
            return true;
        }
        if (name.contains("soy milk") ||
                name.contains("almond milk")||
                        name.contains("oat milk") ||
                        name.contains("coconut milk") ||
                        name.contains("rice milk") ||
                        name.contains("cashew milk")){
            return true;
        }
        if (name.contains("peanut butter") ||
                name.contains("almond butter") ||
                name.contains("cashew butter")){
            return true;
        }
        return false;
    }

}
