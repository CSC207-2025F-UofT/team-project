package integration;

import data_access.InMemoryFoodDataAccessObject;
import entity.FoodItem;
import entity.NutritionTotals;
import interface_adapter.meal_generator.MealGeneratorController;
import interface_adapter.meal_generator.MealGeneratorPresenter;
import interface_adapter.meal_generator.MealGeneratorViewModel;
import org.junit.jupiter.api.Test;
import use_case.meal_generator.MealGeneratorInteractor;
import use_case.meal_generator.RecipeCuisine;
import use_case.meal_generator.RecipeGateway;
import use_case.meal_generator.RecipeSearch;
import use_case.meal_generator.RecipeSearchService;

import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeSearchFlowTest {
    private final MealGeneratorViewModel viewModel = new MealGeneratorViewModel();

    @Test
    void sendsCuisineAndShowsMissingIngredientsWithScaledRecipe() throws Exception {
        MealGeneratorController controller = controllerWith(service((terms, cuisine) -> {
            assertEquals(List.of("salmon"), terms);
            assertEquals(RecipeCuisine.JAPANESE, cuisine);
            return List.of(recipe(new RecipeGateway.Ingredient("Olive Oil", "10 g", null)));
        }));

        searchAndWait(controller, 200, RecipeCuisine.JAPANESE);

        assertTrue(viewModel.getStatus().contains("Grilled Salmon"));
        assertTrue(viewModel.getStatus().contains("Missing ingredients: Olive Oil"));
        assertTrue(viewModel.getStatus().contains("Main ingredients: 200 kcal"));
        assertEquals("100 g", viewModel.getRows().get(0).amount);
        assertEquals("5 g", viewModel.getRows().get(1).amount);
    }

    @Test
    void omitsMissingWarningWhenAllIngredientsAreSelected() throws Exception {
        RecipeSearchService search = service((terms, cuisine) -> List.of(recipe()));
        searchAndWait(controllerWith(search), 200, RecipeCuisine.ANY);
        assertFalse(viewModel.getStatus().contains("Missing ingredients:"));
        assertEquals("200", viewModel.getRows().get(0).calories);
    }

    @Test
    void retainsOriginalPortionsWhenNutritionIsUnknown() throws Exception {
        RecipeGateway source = gateway("Spoonacular", (terms, cuisine) ->
                List.of(recipe(new RecipeGateway.Ingredient("Avocado", "50 g", null))));
        RecipeSearchService search = new RecipeSearchService(List.of(source), null);

        searchAndWait(controllerWith(search), 500, RecipeCuisine.ANY);

        assertEquals("Original recipe amounts", viewModel.getTableTitle());
        assertTrue(viewModel.getStatus().contains("Complete nutrition unavailable."));
        assertEquals("200 g", viewModel.getRows().get(0).amount);
        assertEquals("50 g", viewModel.getRows().get(1).amount);
        assertEquals("—", viewModel.getRows().get(1).calories);
    }

    @Test
    void publishesSuccessfulAndFailedSearchResultsOnEdt() throws Exception {
        AtomicInteger updates = new AtomicInteger();
        AtomicBoolean updatedOffEdt = new AtomicBoolean();
        viewModel.addResultListener(event -> {
            if (!SwingUtilities.isEventDispatchThread()) {
                updatedOffEdt.set(true);
            }
            updates.incrementAndGet();
        });
        AtomicInteger requests = new AtomicInteger();
        RecipeSearchService search = service((terms, cuisine) ->
                requests.getAndIncrement() == 0 ? List.of(recipe()) : List.of());
        MealGeneratorController controller = controllerWith(search);
        searchAndWait(controller, 200, RecipeCuisine.ANY);
        assertEquals(1, viewModel.getRows().size());

        searchAndWait(controller, 200, RecipeCuisine.ANY);

        assertTrue(viewModel.getRows().isEmpty());
        assertTrue(viewModel.getStatus().contains("No recipes found"));
        assertEquals(2, updates.get());
        assertFalse(updatedOffEdt.get(), "ViewModel results must be published on the EDT");
    }

    private MealGeneratorController controllerWith(RecipeSearch search) {
        InMemoryFoodDataAccessObject foodBank = new InMemoryFoodDataAccessObject();
        foodBank.addFood(salmon());
        return new MealGeneratorController(new MealGeneratorInteractor(
                foodBank, new MealGeneratorPresenter(viewModel), search));
    }

    private static void searchAndWait(MealGeneratorController controller, double target, RecipeCuisine cuisine)
            throws Exception {
        controller.searchRecipes(List.of("salmon"), target, cuisine);
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static RecipeSearchService service(
            BiFunction<List<String>, RecipeCuisine, List<RecipeGateway.Match>> find) {
        return new RecipeSearchService(List.of(gateway("TheMealDB", find)), null);
    }

    private static RecipeGateway gateway(
            String source, BiFunction<List<String>, RecipeCuisine, List<RecipeGateway.Match>> find) {
        return new RecipeGateway() {
            @Override
            public String source() {
                return source;
            }

            @Override
            public List<Match> findRecipes(List<String> terms, RecipeCuisine cuisine) {
                return find.apply(terms, cuisine);
            }
        };
    }

    private static FoodItem salmon() {
        return new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10));
    }

    private static RecipeGateway.Match recipe(RecipeGateway.Ingredient... extras) {
        List<RecipeGateway.Ingredient> ingredients = new ArrayList<>();
        ingredients.add(new RecipeGateway.Ingredient("Salmon", "200 g", null));
        ingredients.addAll(List.of(extras));
        return new RecipeGateway.Match("123", "Grilled Salmon", 1, List.of(), ingredients);
    }
}
