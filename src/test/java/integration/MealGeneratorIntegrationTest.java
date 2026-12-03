package integration;

import app.AppBuilder;
import data_access.InMemoryFoodDataAccessObject;
import entity.FoodItem;
import entity.NutritionTotals;
import interface_adapter.meal_generator.MealGeneratorController;
import interface_adapter.meal_generator.MealGeneratorPresenter;
import interface_adapter.meal_generator.MealGeneratorViewModel;
import org.junit.jupiter.api.Test;
import use_case.meal_generator.RecipeCuisine;
import use_case.meal_generator.RecipeSearch;
import use_case.meal_generator.generate.MealGeneratorInteractor;
import use_case.meal_generator.recipe.RecipeDataAccessInterface;
import use_case.meal_generator.recipe.RecipeSearchService;
import view.AddFoodView;
import view.AddPlannedMealView;
import view.CreatePlanView;
import view.FoodBankView;
import view.MealGeneratorView;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies that Meal Generator uses saved Food Bank items to generate
 * recipe portions that can be added to an existing meal plan.
 *
 * <p>The tests cover portion scaling, missing ingredient warnings,
 * and fallback to original portions when nutrition data is incomplete.
 * They also verify that successful and failed search results are
 * published on the Swing event dispatch thread.
 */
class MealGeneratorIntegrationTest {
    private final MealGeneratorViewModel viewModel = new MealGeneratorViewModel();

    /**
     * Verifies that a portion generated from a saved Food Bank item
     * can be added to an existing meal plan.
     *
     * <p>The test copies the generated weight into the meal planning
     * form, as a user would.
     */
    @Test
    void generatesFromSavedFoodAndUsesThePortionInAMealPlan() throws Exception {
        AppBuilder app = new AppBuilder();
        RecipeDataAccessInterface gateway = new RecipeDataAccessInterface() {
            @Override
            public String source() {
                return "Test source";
            }

            @Override
            public List<Match> findRecipes(List<String> terms, RecipeCuisine cuisine) {
                assertEquals(List.of("salmon"), terms);
                return List.of(new Match("1", "Grilled Salmon", 1, List.of("Olive Oil"),
                        List.of(new Ingredient("Salmon", "200 g", null),
                                new Ingredient("Olive Oil", "10 g", null))));
            }
        };
        RecipeSearchService recipeSearch = new RecipeSearchService(List.of(gateway), null);

        MealGeneratorView[] generator = new MealGeneratorView[1];
        SwingUtilities.invokeAndWait(() -> {
            generator[0] = app.buildMealGeneratorView(recipeSearch);
            assertNull(findIfPresent(generator[0], JCheckBox.class, ignored -> true));
            assertLabel(generator[0], "Use the Add Food tab to save ingredients to your Food Bank.");

            AddFoodView addFood = app.buildAddFoodView();
            setFields(addFood, List.of("Salmon", "200", "20", "0", "10"));
            click(addFood, "Add Food");

            FoodBankView foodBank = app.buildFoodBankView();
            foodBank.refreshFoodBank();
            JTable foods = find(foodBank, JTable.class, ignored -> true);
            assertEquals(1, foods.getRowCount());
            assertEquals("Salmon", foods.getValueAt(0, 0));

            generator[0].refreshIngredients();
            find(generator[0], JCheckBox.class, checkbox -> checkbox.getText().startsWith("Salmon"))
                    .setSelected(true);
            generator[0].refreshIngredients();
            assertTrue(find(generator[0], JCheckBox.class, checkbox -> checkbox.getText().startsWith("Salmon"))
                    .isSelected());
            setFields(generator[0], List.of("200"));
        });

        clickAndWait(generator[0], "Generate meal");

        SwingUtilities.invokeAndWait(() -> {
            JTable table = find(generator[0], JTable.class, ignored -> true);
            assertEquals(2, table.getRowCount());
            assertEquals("100 g", table.getValueAt(0, 1));
            assertEquals("200", table.getValueAt(0, 2));
            find(generator[0], JLabel.class, label -> label.getText().contains("Missing ingredients: Olive Oil"));

            LocalDate date = LocalDate.of(2026, 1, 15);
            CreatePlanView createPlan = app.buildCreatePlanView();
            setFields(createPlan, List.of(date.toString(), "Dinner"));
            click(createPlan, "Create Plan");
            assertLabel(createPlan, "Plan created for " + date);

            AddPlannedMealView plannedMeal = app.buildAddPlannedMealView();
            String grams = table.getValueAt(0, 1).toString().replace(" g", "");
            setFields(plannedMeal, List.of(date.toString(), grams, ""));
            click(plannedMeal, "Load Options");
            JComboBox<?> foodOptions = find(plannedMeal, JComboBox.class,
                    options -> options.getItemCount() > 0 && "Salmon".equals(options.getItemAt(0).toString()));
            assertEquals(1, foodOptions.getItemCount());
            click(plannedMeal, "Add to Planned Meal");
            assertLabel(plannedMeal, "Food added. Meal total: 200.0 kcal, 20.0 g protein.");
        });
    }

    @Test
    void sendsCuisineAndShowsMissingIngredientsWithScaledRecipe() throws Exception {
        MealGeneratorController controller = controllerWith(service((terms, cuisine) -> {
            assertEquals(List.of("salmon"), terms);
            assertEquals(RecipeCuisine.JAPANESE, cuisine);
            return List.of(recipe(new RecipeDataAccessInterface.Ingredient("Olive Oil", "10 g", null)));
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
        RecipeDataAccessInterface source = gateway("Spoonacular", (terms, cuisine) ->
                List.of(recipe(new RecipeDataAccessInterface.Ingredient("Avocado", "50 g", null))));
        RecipeSearchService search = new RecipeSearchService(List.of(source), null);

        searchAndWait(controllerWith(search), 500, RecipeCuisine.ANY);

        assertEquals("Original recipe amounts", viewModel.getTableTitle());
        assertTrue(viewModel.getStatus().contains("Complete nutrition unavailable."));
        assertEquals("200 g", viewModel.getRows().get(0).amount);
        assertEquals("50 g", viewModel.getRows().get(1).amount);
        assertEquals("—", viewModel.getRows().get(1).calories);
    }

    /**
     * Verifies that success and failure are both published on the Swing
     * event dispatch thread.
     *
     * <p>The second search returns no matches so the test can check
     * that a failed search clears the previous result.
     */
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
        MealGeneratorController controller = controllerWith(search, SwingUtilities::invokeLater);
        searchAndWait(controller, 200, RecipeCuisine.ANY);
        assertEquals(1, viewModel.getRows().size());

        searchAndWait(controller, 200, RecipeCuisine.ANY);

        assertTrue(viewModel.getRows().isEmpty());
        assertTrue(viewModel.getStatus().contains("No recipes found"));
        assertEquals(2, updates.get());
        assertFalse(updatedOffEdt.get(), "ViewModel results must be published on the EDT");
    }

    private MealGeneratorController controllerWith(RecipeSearch search) {
        return controllerWith(search, Runnable::run);
    }

    private MealGeneratorController controllerWith(RecipeSearch search, Executor uiExecutor) {
        InMemoryFoodDataAccessObject foodBank = new InMemoryFoodDataAccessObject();
        foodBank.addFood(salmon());
        return new MealGeneratorController(new MealGeneratorInteractor(
                foodBank, new MealGeneratorPresenter(viewModel, uiExecutor), search));
    }

    /**
     * Runs a recipe search and waits for queued updates on the Swing
     * event dispatch thread before the test checks the view model.
     */
    private static void searchAndWait(MealGeneratorController controller, double target, RecipeCuisine cuisine)
            throws Exception {
        controller.searchRecipes(List.of("salmon"), target, cuisine);
        SwingUtilities.invokeAndWait(() -> { });
    }

    private static RecipeSearchService service(
            BiFunction<List<String>, RecipeCuisine, List<RecipeDataAccessInterface.Match>> find) {
        return new RecipeSearchService(List.of(gateway("TheMealDB", find)), null);
    }

    private static RecipeDataAccessInterface gateway(
            String source, BiFunction<List<String>, RecipeCuisine, List<RecipeDataAccessInterface.Match>> find) {
        return new RecipeDataAccessInterface() {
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

    private static RecipeDataAccessInterface.Match recipe(RecipeDataAccessInterface.Ingredient... extras) {
        List<RecipeDataAccessInterface.Ingredient> ingredients = new ArrayList<>();
        ingredients.add(new RecipeDataAccessInterface.Ingredient("Salmon", "200 g", null));
        ingredients.addAll(List.of(extras));
        return new RecipeDataAccessInterface.Match("123", "Grilled Salmon", 1, List.of(), ingredients);
    }

    private static void setFields(Container view, List<String> values) {
        List<JTextField> fields = new ArrayList<>();
        collectFields(view, fields);
        assertEquals(values.size(), fields.size());
        for (int index = 0; index < values.size(); index++) {
            fields.get(index).setText(values.get(index));
        }
    }

    private static void collectFields(Container parent, List<JTextField> fields) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JTextField) {
                fields.add((JTextField) child);
            } else if (child instanceof Container) {
                collectFields((Container) child, fields);
            }
        }
    }

    private static void click(Container view, String label) {
        JButton button = find(view, JButton.class, candidate -> label.equals(candidate.getText()));
        assertTrue(button.isEnabled());
        button.doClick(0);
    }

    private static void assertLabel(Container view, String text) {
        find(view, JLabel.class, label -> text.equals(label.getText()));
    }

    /**
     * Clicks Generate and waits for the search to finish.
     *
     * <p>The view re-enables the Generate button after applying the result,
     * so the test uses that event to detect completion.
     */
    private static void clickAndWait(MealGeneratorView view, String label) throws Exception {
        CountDownLatch requestFinished = new CountDownLatch(1);
        AtomicBoolean renderedOnEdt = new AtomicBoolean();
        AtomicBoolean renderedOffEdt = new AtomicBoolean();
        SwingUtilities.invokeAndWait(() -> {
            JButton button = find(view, JButton.class, candidate -> label.equals(candidate.getText()));
            assertTrue(button.isEnabled());
            JTable table = find(view, JTable.class, ignored -> true);
            table.getModel().addTableModelListener(event -> {
                if (table.getRowCount() > 0) {
                    if (SwingUtilities.isEventDispatchThread()) {
                        renderedOnEdt.set(true);
                    } else {
                        renderedOffEdt.set(true);
                    }
                }
            });
            button.addPropertyChangeListener("enabled", event -> {
                if (Boolean.TRUE.equals(event.getNewValue())) {
                    requestFinished.countDown();
                }
            });
            button.doClick(0);
        });
        assertTrue(requestFinished.await(5, TimeUnit.SECONDS), "Request did not complete: " + label);
        assertTrue(renderedOnEdt.get() && !renderedOffEdt.get(),
                "Recipe rows must be rendered on the EDT");
    }

    private static <T extends Component> T find(Component component, Class<T> type, Predicate<T> predicate) {
        T match = findIfPresent(component, type, predicate);
        if (match == null) {
            throw new AssertionError("Missing component " + type.getSimpleName());
        }
        return match;
    }

    private static <T extends Component> T findIfPresent(Component component, Class<T> type, Predicate<T> predicate) {
        if (type.isInstance(component) && predicate.test(type.cast(component))) {
            return type.cast(component);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                T match = findIfPresent(child, type, predicate);
                if (match != null) {
                    return match;
                }
            }
        }
        return null;
    }
}
