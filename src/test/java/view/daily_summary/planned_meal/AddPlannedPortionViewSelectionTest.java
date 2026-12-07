package view.daily_summary.planned_meal;

import interface_adapter.planned_meal.planned_portion.change_planned_portion.ChangePlannedPortionController;
import interface_adapter.planned_meal.planned_portion.remove_planned_portion.RemovePlannedPortionController;
import interface_adapter.planned_meal.swap_planned_meals.SwapPlannedMealsController;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionController;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel.OptionItem;
import interface_adapter.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionViewModel.PortionItem;
import org.junit.jupiter.api.Test;
import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionInputBoundary;
import use_case.planned_meal.planned_portion.add_planned_portion.AddPlannedPortionInputData;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddPlannedPortionViewSelectionTest {

    @Test
    void sendsBothMealSlotsToSwapAction() throws Exception {
        AddPlannedPortionViewModel model = new AddPlannedPortionViewModel();
        List<String> actions = new ArrayList<>();
        AddPlannedPortionInputBoundary addUseCase = new AddPlannedPortionInputBoundary() {
            @Override
            public void execute(AddPlannedPortionInputData input) {
            }

            @Override
            public void loadOptions(LocalDate date) {
                model.updateOptions(List.of(
                        new OptionItem("breakfast", "Breakfast"),
                        new OptionItem("lunch", "Lunch")), List.of());
            }

            @Override
            public void loadPortions(LocalDate date, String slotId) {
                model.updatePortions(List.of());
            }
        };
        SwapPlannedMealsController swapController =
                new SwapPlannedMealsController(
                        input -> actions.add("swap:" + input.getFirstSlotId()
                                + ":" + input.getSecondSlotId()));

        SwingUtilities.invokeAndWait(() -> {
            AddPlannedPortionlView view = new AddPlannedPortionlView(
                    new AddPlannedPortionController(addUseCase),
                    new ChangePlannedPortionController(input -> {}),
                    new RemovePlannedPortionController(input -> {}),
                    swapController, model);
            button(view, "Load Options").doClick(0);
            button(view, "Swap Meals").doClick(0);
        });

        assertEquals(List.of("swap:breakfast:lunch"), actions);
    }

    @Test
    void keepsEditedFoodSelectedAcrossConsecutiveEdits() throws Exception {
        AddPlannedPortionViewModel model = new AddPlannedPortionViewModel();
        double[] grams = {100, 100}; // Rice, Chicken
        List<Integer> editedIndexes = new ArrayList<>();

        AddPlannedPortionInputBoundary addUseCase =
                new AddPlannedPortionInputBoundary() {
                    @Override
                    public void execute(AddPlannedPortionInputData input) {
                    }

                    @Override
                    public void loadOptions(LocalDate date) {
                        model.updateOptions(
                                List.of(new OptionItem("slot-1", "Lunch")),
                                List.of(new OptionItem("food-1", "Rice")));
                    }

                    @Override
                    public void loadPortions(LocalDate date, String slotId) {
                        model.updatePortions(List.of(
                                new PortionItem(0, "Rice", grams[0], 130),
                                new PortionItem(1, "Chicken", grams[1], 165)));
                    }
                };

        ChangePlannedPortionController changeController =
                new ChangePlannedPortionController(input -> {
                    editedIndexes.add(input.getPortionIndex());
                    grams[input.getPortionIndex()] = input.getNewGrams();
                    model.update("Saved", true);
                });

        SwingUtilities.invokeAndWait(() -> {
            AddPlannedPortionlView view = new AddPlannedPortionlView(
                    new AddPlannedPortionController(addUseCase),
                    changeController,
                    new RemovePlannedPortionController(input -> {}),
                    new SwapPlannedMealsController(input -> {}),
                    model);

            button(view, "Load Options").doClick(0);
            button(view, "Load Planned Foods").doClick(0);

            JComboBox<?> portions = find(view, JComboBox.class,
                    box -> box.getItemCount() > 0
                            && box.getItemAt(0) instanceof PortionItem);
            portions.setSelectedIndex(1); // Chicken

            JTextField newGrams = find(view, JTextField.class,
                    field -> "100.0".equals(field.getText()));
            newGrams.setText("60");
            button(view, "Change Grams").doClick(0);

            assertEquals(1, portions.getSelectedIndex());
            assertEquals(60,
                    ((PortionItem) portions.getSelectedItem()).getGrams());

            newGrams.setText("90");
            button(view, "Change Grams").doClick(0);

            assertEquals(List.of(1, 1), editedIndexes);
            assertEquals(100, grams[0]); // Rice was never edited.
            assertEquals(90, grams[1]);
            assertEquals(1, portions.getSelectedIndex());
        });
    }

    private static JButton button(Component root, String text) {
        JButton result = find(root, JButton.class,
                candidate -> text.equals(candidate.getText()));
        if (result == null) {
            throw new AssertionError("Button not found: " + text);
        }
        return result;
    }

    private static <T extends Component> T find(
            Component root, Class<T> type, Predicate<T> predicate) {
        if (type.isInstance(root) && predicate.test(type.cast(root))) {
            return type.cast(root);
        }
        if (root instanceof Container) {
            for (Component child : ((Container) root).getComponents()) {
                T result = find(child, type, predicate);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
