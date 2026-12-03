package use_case.filter_recipe;
import entity.*;
import org.junit.jupiter.api.Test;
import use_case.recipe.RecipeDataAccessInterface;

import java.sql.Array;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class FilterRecipeInteractorTest {
    private static Recipe summary(String id, String name, String category){
        return new Recipe(id, name, category, "", "", "", new ArrayList<>());
    }

    private static Recipe fullRecipe(String id, String name, String category, String... ingredientNames){
        List<Ingredient> ingredients = new ArrayList<>();
        for (String ingredient: ingredientNames){
            ingredients.add(new Ingredient(ingredient, "1"));
        }
        return new Recipe(id, name, category, "", "", "", ingredients);
    }

    private static class RecordingPresenter implements FilterRecipeOutputBoundary{
        private FilterRecipeOutputData results;
        private String errorMessage;

        @Override
        public void prepareSuccessView(FilterRecipeOutputData outputData){
            results = outputData;
            errorMessage = null;
        }

        @Override
        public void prepareFailView(String error){
            errorMessage = error;
            results = null;
        }
    }

    private static class FakeRecipeDAO implements RecipeDataAccessInterface{
        private final Map<String, List<Recipe>> categories = new HashMap<String, List<Recipe>>();
        private final Map<String, List<Recipe>> areas = new HashMap<>();
        private final Map<String, Recipe> details = new HashMap<>();
        private final List<String> categoriesRequested = new ArrayList<>();
        private int detailLookupCount;
        private boolean failRequests;

        private void putCategory(String category, Recipe... recipes){
            categories.put(category, Arrays.asList(recipes));
        }
        private void putArea(String area, Recipe... recipes){
            categories.put(area, Arrays.asList(recipes));
        }


        private void putDetails(Recipe recipe){
            details.put(recipe.getID(), recipe);
        }

        @Override
        public List<Recipe> searchByName(String keyword){
            return new ArrayList<>();
        }

        @Override
        public List<Recipe> filterByCategory(String category){
            if (failRequests){
                throw new IllegalStateException("Simulated API failure");
            }
            categoriesRequested.add(category);
            return categories.getOrDefault(category, new ArrayList<>());
        }

        @Override
        public List<String> getCategories(){
            return new ArrayList<>(categories.keySet());
        }

        @Override
        public List<Recipe> filterByArea(String area){
            if (failRequests){
                throw new IllegalStateException("Simulated API Failure");
            }
            return areas.getOrDefault(area, new ArrayList<>());
        }

        @Override
        public List<String> getAreas(){
            return new ArrayList<>(areas.keySet());
        }

        @Override
        public Recipe getRecipeByID(String id){
            detailLookupCount ++;
            return details.get(id);
        }
    }
    @Test
    public void categoryOnlyUsesTheCategoryResults(){
        FakeRecipeDAO dao = new FakeRecipeDAO();
        dao.putCategory("Seafood", summary("1", "Fish stew", "Seafood"));
        RecordingPresenter presenter = new RecordingPresenter();
        new FilterRecipeInteractor(dao, presenter).execute(new FilterRecipeInputData("Seafood", DietaryPreference.ANY));

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.results);
        assertEquals(1, presenter.results.getMatches().size());
        assertEquals("1", presenter.results.getMatches().get(0).getRecipeID());
        assertEquals(0, dao.detailLookupCount);
    }

    @Test
    public void emptyFiltersAskForSelection(){
        FakeRecipeDAO dao = new FakeRecipeDAO();
        RecordingPresenter presenter = new RecordingPresenter();
        new FilterRecipeInteractor(dao, presenter).execute(new FilterRecipeInputData(" ", DietaryPreference.ANY));
        assertNull(presenter.results);
        assertTrue(presenter.errorMessage.contains("select"));
    }

    @Test
    public void vegetarianIncludesEligibleVeganCategoryRecipes(){
        FakeRecipeDAO dao = new FakeRecipeDAO();
        dao.putCategory("Vegetarian", summary("1", "Salad", "Vegetarian"));
        dao.putCategory("Vegan", summary("2", "Tofu bowl", "Vegan"));
        dao.putDetails(fullRecipe("1", "Salad", "Vegetarian", "lettuce", "egg"));
        dao.putDetails(fullRecipe("2", "Tofu bowl", "Vegan", "tofu", "rice"));
        RecordingPresenter presenter = new RecordingPresenter();
        new FilterRecipeInteractor(dao,presenter).execute(new FilterRecipeInputData("", DietaryPreference.VEGETARIAN));

        assertNull(presenter.errorMessage);
        assertEquals(2, presenter.results.getMatches().size());
        assertEquals(2, dao.detailLookupCount);
    }

    @Test
    public void veganExcludesRecipesWithEggs(){
        FakeRecipeDAO dao = new FakeRecipeDAO();
        dao.putCategory("Dessert", summary("1", "Egg tart", "Dessert"),
                summary("2", "Fruit bowl", "Dessert"));
        dao.putDetails(fullRecipe("1", "Egg tart", "Dessert", "egg", "flour"));
        dao.putDetails(fullRecipe("2", "Fruit bowl", "Dessert", "apple", "banana"));
        RecordingPresenter presenter = new RecordingPresenter();
        new FilterRecipeInteractor(dao,presenter).execute(new FilterRecipeInputData("Dessert", DietaryPreference.VEGAN));

        assertNull(presenter.errorMessage);
        assertEquals(1, presenter.results.getMatches().size());
        assertEquals("2", presenter.results.getMatches().get(0).getRecipeID());
    }

    @Test
    public void noMatchingDisplaysFailureMessage(){
        FakeRecipeDAO dao = new FakeRecipeDAO();
        RecordingPresenter presenter = new RecordingPresenter();
        new FilterRecipeInteractor(dao,presenter).execute(new FilterRecipeInputData("Dessert", DietaryPreference.ANY));

        assertNull(presenter.results);
        assertTrue(presenter.errorMessage.contains("No recipes match"));
    }

    @Test
    public void apiFailureDisplaysError(){
        FakeRecipeDAO dao = new FakeRecipeDAO();
        dao.failRequests = true;
        RecordingPresenter presenter = new RecordingPresenter();
        new FilterRecipeInteractor(dao,presenter).execute(new FilterRecipeInputData("Dessert", DietaryPreference.ANY));

        assertNull(presenter.results);
        assertTrue(presenter.errorMessage.contains("could not be loaded"));
    }

    @Test
    public void veganWithoutCategorySearchesVeganCategory(){
        FakeRecipeDAO dao = new FakeRecipeDAO();
        dao.putCategory("Vegan", summary("2", "Tofu bowl", "Vegan"));
        dao.putDetails(fullRecipe("2", "Tofu bowl", "Vegan", "carrot"));
        RecordingPresenter presenter = new RecordingPresenter();
        new FilterRecipeInteractor(dao,presenter).execute(new FilterRecipeInputData("", DietaryPreference.VEGAN));

        assertNotNull(presenter.results);
        assertEquals(1, presenter.results.getMatches().size());
        assertEquals(Arrays.asList("Vegan"), dao.categoriesRequested);
    }
}
