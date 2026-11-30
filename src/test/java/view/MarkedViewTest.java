package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.swing.JButton;
import javax.swing.JLabel;

import org.junit.jupiter.api.Test;

import interface_adapter.SwitchViewController;
import interface_adapter.ViewManagerModel;
import interface_adapter.list_marked_pets.MarkedCardData;
import interface_adapter.list_marked_pets.MarkedState;
import interface_adapter.list_marked_pets.MarkedViewModel;
import interface_adapter.view_pet_details.ViewPetDetailsController;

class MarkedViewTest {
    private final MarkedViewModel viewModel = new MarkedViewModel();
    private final List<String> shown = new ArrayList<>();
    private final List<String> removed = new ArrayList<>();
    private final List<String> logIns = new ArrayList<>();
    private final MarkedView view = new MarkedView(viewModel,
            new ViewPetDetailsController(input -> shown.add(input.getPetId())),
            new SwitchViewController(new ViewManagerModel()), "gallery", () -> logIns.add("login"));

    private List<Component> all(Container container) {
        final List<Component> found = new ArrayList<>();
        for (Component child : container.getComponents()) {
            found.add(child);
            if (child instanceof Container) {
                found.addAll(all((Container) child));
            }
        }
        return found;
    }

    private JButton button(String text) {
        for (Component component : all(view)) {
            if (component instanceof JButton && text.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
        }
        throw new AssertionError("No button " + text);
    }

    private boolean hasLabel(String text) {
        for (Component component : all(view)) {
            if (component instanceof JLabel && text.equals(((JLabel) component).getText())) {
                return true;
            }
        }
        return false;
    }

    private void show(MarkedState state) {
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Test
    void showsACardForEachMarkedCatAndPassesButtonPressesOn() {
        view.setMarkHandler(removed::add);
        final MarkedState state = new MarkedState();
        state.setCards(List.of(new MarkedCardData("7", "Miso", "Cat, Tabby, 2 years old", "Status: Available", "")));
        state.setMarkedIds(Set.of("7"));
        show(state);

        assertTrue(hasLabel("Miso"));
        button("View details").doClick();
        button("Remove").doClick();

        assertEquals(List.of("7"), shown);
        assertEquals(List.of("7"), removed);
    }

    @Test
    void anEmptyListShowsTheMessage() {
        final MarkedState state = new MarkedState();
        state.setMessage("You have not marked any cats yet.");
        show(state);

        assertTrue(hasLabel("You have not marked any cats yet."));
        assertFalse(button("Log in").isVisible());
    }

    @Test
    void aVisitorIsOfferedTheLoginScreen() {
        final MarkedState state = new MarkedState();
        state.setNeedsLogin(true);
        state.setMessage("Log in to see them.");
        show(state);

        assertTrue(button("Log in").isVisible());
        button("Log in").doClick();
        assertEquals(List.of("login"), logIns);
    }

    @Test
    void removingWithoutAHandlerDoesNothing() {
        final MarkedState state = new MarkedState();
        state.setCards(List.of(new MarkedCardData("7", "Miso", "s", "t", "")));
        show(state);

        button("Remove").doClick();

        assertTrue(removed.isEmpty());
    }
}
