package view;

import data_access.InMemoryFoodDataAccessObject;
import entity.FoodItem;
import entity.NutritionTotals;
import interface_adapter.import_food.SearchExternalFoodController;
import interface_adapter.import_food.SearchExternalFoodPresenter;
import interface_adapter.import_food.SearchExternalFoodViewModel;
import interface_adapter.meal_generator.MealGeneratorController;
import interface_adapter.meal_generator.MealGeneratorPresenter;
import interface_adapter.meal_generator.MealGeneratorViewModel;
import org.junit.jupiter.api.Test;
import use_case.import_food.FoodDataGateway;
import use_case.import_food.SearchExternalFoodInteractor;
import use_case.meal_generator.MealGeneratorInteractor;
import use_case.meal_generator.RecipeCuisine;
import use_case.meal_generator.RecipeGateway;
import use_case.meal_generator.RecipeSearchService;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MealGeneratorViewTest {
    @Test
    void searchesFoodBankAndGeneratesRecipeFromTheSelectedFood() throws Exception {
        MealGeneratorViewModel recipeModel = new MealGeneratorViewModel();
        SearchExternalFoodViewModel foodModel = new SearchExternalFoodViewModel();
        InMemoryFoodDataAccessObject foodBank = new InMemoryFoodDataAccessObject();
        foodBank.addFood(new FoodItem("salmon", "Salmon", new NutritionTotals(200, 20, 0, 10)));

        FoodDataGateway usda = new FoodDataGateway() {
            @Override
            public Map<Integer, String> search(String query) {
                throw new AssertionError("Local food should be found first");
            }

            @Override
            public FoodItem getFood(int foodId) {
                throw new AssertionError("Local nutrition does not need an external lookup");
            }
        };
        RecipeGateway gateway = new RecipeGateway() {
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
        MealGeneratorController recipeController = new MealGeneratorController(new MealGeneratorInteractor(
                new MealGeneratorPresenter(recipeModel), new RecipeSearchService(List.of(gateway), null, null)));
        SearchExternalFoodController foodController = new SearchExternalFoodController(
                new SearchExternalFoodInteractor(foodBank, usda, new SearchExternalFoodPresenter(foodModel)));

        MealGeneratorView[] view = new MealGeneratorView[1];
        SwingUtilities.invokeAndWait(() -> view[0] =
                new MealGeneratorView(recipeController, recipeModel, foodController, foodModel));
        SwingUtilities.invokeAndWait(() -> find(view[0], JTextField.class, field -> field.getColumns() == 16)
                .setText("SALMON"));

        clickAndWait(view[0], "Search ingredients");
        clickAndWait(view[0], "Add ingredient");

        SwingUtilities.invokeAndWait(() -> {
            JCheckBox salmon = find(view[0], JCheckBox.class, checkbox -> checkbox.getText().startsWith("Salmon"));
            assertTrue(salmon.isSelected());
            find(view[0], JTextField.class, field -> field.getColumns() == 8).setText("200");
        });

        clickAndWait(view[0], "Generate meal");

        SwingUtilities.invokeAndWait(() -> {
            JTable table = find(view[0], JTable.class, ignored -> true);
            assertEquals(2, table.getRowCount());
            assertEquals("100 g", table.getValueAt(0, 1));
            assertEquals("200", table.getValueAt(0, 2));
            assertTrue(recipeModel.getStatus().contains("Missing ingredients: Olive Oil"));
        });
    }

    private static void clickAndWait(MealGeneratorView view, String label) throws Exception {
        CountDownLatch requestFinished = new CountDownLatch(1);
        SwingUtilities.invokeAndWait(() -> {
            JButton button = find(view, JButton.class, candidate -> label.equals(candidate.getText()));
            assertTrue(button.isEnabled());
            button.addPropertyChangeListener("enabled", event -> {
                if (Boolean.TRUE.equals(event.getNewValue())) {
                    requestFinished.countDown();
                }
            });
            button.doClick(0);
        });
        assertTrue(requestFinished.await(5, TimeUnit.SECONDS), "Request did not complete: " + label);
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
