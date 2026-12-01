package app;

import data_access.InMemoryRecipeDataAccessObject;
import entity.Recipe;
import interface_adapter.meal_plan.MealPlanViewModel;
import interface_adapter.view_saved_recipes.ViewSavedRecipesController;
import org.junit.jupiter.api.Test;
import data_access.InMemoryMealPlanDataAccessObject;
import entity.MealPlanEntry;
import entity.MealType;
import interface_adapter.meal_plan.ViewMealPlanController;
import java.time.DayOfWeek;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MealPlanUseCaseFactoryTest {

    @Test
    void recipeLoaderListsWhatIsSavedNow() {
        InMemoryRecipeDataAccessObject recipes = new InMemoryRecipeDataAccessObject();
        MealPlanViewModel viewModel = new MealPlanViewModel();
        ViewSavedRecipesController loader =
                MealPlanUseCaseFactory.createRecipeOptionsLoader(viewModel, recipes);

        recipes.save(new Recipe("52854", "Pancakes", "", List.of(), "", ""));
        loader.execute();
        assertEquals(Map.of("52854", "Pancakes"), viewModel.getState().getRecipeOptions());

        recipes.save(new Recipe("52772", "Teriyaki Chicken Casserole", "", List.of(), "", ""));
        loader.execute();
        assertEquals(List.of("52854", "52772"),
                List.copyOf(viewModel.getState().getRecipeOptions().keySet()));
    }
    @Test
    void planLoaderShowsTheStoredPlan() {
        InMemoryMealPlanDataAccessObject plans = new InMemoryMealPlanDataAccessObject();
        plans.saveEntry(new MealPlanEntry(DayOfWeek.TUESDAY, MealType.LUNCH,
                new Recipe("52854", "Pancakes", "", List.of(), "", "")));
        MealPlanViewModel viewModel = new MealPlanViewModel();
        ViewMealPlanController loader = MealPlanUseCaseFactory.createPlanLoader(viewModel, plans);

        loader.execute();

        assertEquals("Pancakes", viewModel.getState().getRecipeName("TUESDAY", "LUNCH"));
    }
}

