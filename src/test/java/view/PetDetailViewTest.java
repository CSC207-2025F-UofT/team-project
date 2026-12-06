package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;

import org.junit.jupiter.api.Test;

import interface_adapter.SwitchViewController;
import interface_adapter.ViewManagerModel;
import interface_adapter.list_marked_pets.MarkedState;
import interface_adapter.list_marked_pets.MarkedViewModel;
import interface_adapter.view_pet_details.PetDetailState;
import interface_adapter.view_pet_details.PetDetailViewModel;

class PetDetailViewTest {
    private final PetDetailViewModel viewModel = new PetDetailViewModel();
    private final PetDetailView view =
            new PetDetailView(viewModel, new SwitchViewController(new ViewManagerModel()), "gallery");

    private JButton applyButton() {
        for (java.awt.Component component : allComponents(view)) {
            if (component instanceof JButton && ((JButton) component).getText().startsWith("Apply")) {
                return (JButton) component;
            }
        }
        throw new AssertionError("Apply button not found");
    }

    private List<java.awt.Component> allComponents(java.awt.Container container) {
        final List<java.awt.Component> found = new ArrayList<>();
        for (java.awt.Component child : container.getComponents()) {
            found.add(child);
            if (child instanceof java.awt.Container) {
                found.addAll(allComponents((java.awt.Container) child));
            }
        }
        return found;
    }

    private void show(String id, String name, String error) {
        final PetDetailState state = new PetDetailState();
        state.setPetId(id);
        state.setName(name);
        state.setErrorMessage(error);
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Test
    void applyButtonIsHiddenUntilAHandlerIsSet() {
        show("7", "Miso", "");

        assertFalse(applyButton().isVisible());
    }

    @Test
    void applyButtonPassesTheCatToTheHandler() {
        final List<String> received = new ArrayList<>();
        view.setApplyHandler((id, name) -> received.add(id + ":" + name));
        show("7", "Miso", "");

        assertTrue(applyButton().isVisible());
        applyButton().doClick();

        assertEquals(List.of("7:Miso"), received);
    }

    @Test
    void applyButtonIsHiddenWhenTheCatCannotBeShown() {
        view.setApplyHandler((id, name) -> { });
        show("", "", "This cat is no longer available.");

        assertFalse(applyButton().isVisible());
    }

    @Test
    void petShownHandlerIsCalledWithTheCatId() {
        final List<String> shown = new ArrayList<>();
        view.setPetShownHandler(shown::add);

        show("p1", "Miso", "");

        assertEquals(List.of("p1"), shown);
    }

    @Test
    void petShownHandlerIsNotCalledWhenTheCatCannotBeShown() {
        final List<String> shown = new ArrayList<>();
        view.setPetShownHandler(shown::add);

        show("", "", "This cat is no longer available.");

        assertTrue(shown.isEmpty());
    }

    private JButton markButton() {
        for (java.awt.Component component : allComponents(view)) {
            if (component instanceof MarkButton) {
                return (JButton) component;
            }
        }
        throw new AssertionError("Mark button not found");
    }

    @Test
    void markButtonIsHiddenUntilAHandlerIsSet() {
        show("7", "Miso", "");

        assertFalse(markButton().isVisible());
    }

    @Test
    void markButtonPassesTheCatToTheHandlerAndShowsTheMarkedState() {
        final List<String> marked = new ArrayList<>();
        final MarkedViewModel markedViewModel = new MarkedViewModel();
        view.setMarkHandler(marked::add);
        view.setMarkedViewModel(markedViewModel);
        show("7", "Miso", "");

        assertTrue(markButton().isVisible());
        assertTrue(markButton().getText().contains("Mark"));
        markButton().doClick();
        assertEquals(List.of("7"), marked);

        final MarkedState state = new MarkedState();
        state.setMarkedIds(java.util.Set.of("7"));
        markedViewModel.setState(state);
        markedViewModel.notifyStateChanged();

        assertTrue(markButton().getText().contains("Marked"));
    }

    @Test
    void markButtonIsHiddenWhenTheCatCannotBeShown() {
        view.setMarkHandler(id -> { });
        show("", "", "This cat is no longer available.");

        assertFalse(markButton().isVisible());
    }

    @Test
    void rescueGroupsProfileKeepsItsCreditAndCanBeMarked() {
        final List<String> marked = new ArrayList<>();
        view.setMarkHandler(marked::add);
        final PetDetailState state = new PetDetailState();
        state.setPetId("rescuegroups:42");
        state.setName("Fern");
        state.setOrganization("Sample Rescue");
        state.setWebsite("https://rescue.example.test");
        viewModel.setState(state);
        viewModel.notifyStateChanged();

        assertTrue(markButton().isVisible());
        markButton().doClick(0);
        assertEquals(List.of("rescuegroups:42"), marked);
        assertTrue(allComponents(view).stream().filter(JButton.class::isInstance).map(JButton.class::cast)
                .anyMatch(button -> "Sample Rescue".equals(button.getText()) && !button.isContentAreaFilled()));
    }

    @Test
    void aRescueCatCanBeAppliedForLikeAShelterCat() {
        final List<String> applied = new ArrayList<>();
        final List<String> shown = new ArrayList<>();
        view.setApplyHandler((id, name) -> applied.add(id));
        view.setPetShownHandler(shown::add);
        final PetDetailState state = new PetDetailState();
        state.setPetId("rescuegroups:42");
        state.setName("Fern");
        state.setOrganization("Sample Rescue");
        viewModel.setState(state);
        viewModel.notifyStateChanged();

        assertTrue(applyButton().isVisible());
        applyButton().doClick();

        assertEquals(List.of("rescuegroups:42"), applied);
        assertEquals(List.of("rescuegroups:42"), shown);
    }
}
