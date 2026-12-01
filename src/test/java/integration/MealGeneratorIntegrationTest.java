package integration;

import app.AppBuilder;

import org.junit.jupiter.api.Test;
import use_case.meal_generator.RecipeCuisine;
import use_case.meal_generator.RecipeGateway;
import use_case.meal_generator.RecipeSearchService;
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
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MealGeneratorIntegrationTest {
    @Test
    void generatesFromSavedFoodAndUsesThePortionInAMealPlan() throws Exception {
        AppBuilder app = new AppBuilder();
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
