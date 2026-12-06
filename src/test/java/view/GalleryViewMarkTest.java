package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.swing.JLabel;
import javax.swing.JPanel;

import org.junit.jupiter.api.Test;

import data_access.InMemoryPetDataAccess;
import entity.ExternalPetListing;
import entity.Pet;
import entity.PetAgeGroup;
import entity.PetProfileDetails;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;
import interface_adapter.ViewManagerModel;
import interface_adapter.browse_pets.BrowsePetsController;
import interface_adapter.browse_pets.BrowsePetsPresenter;
import interface_adapter.browse_pets.FilterSpec;
import interface_adapter.browse_pets.FilterSpecs;
import interface_adapter.browse_pets.GalleryViewModel;
import interface_adapter.list_marked_pets.MarkedState;
import interface_adapter.list_marked_pets.MarkedViewModel;
import interface_adapter.view_pet_details.PetDetailViewModel;
import interface_adapter.view_pet_details.ViewPetDetailsController;
import interface_adapter.view_pet_details.ViewPetDetailsPresenter;
import use_case.browse_pets.BrowsePetsInteractor;
import use_case.view_pet_details.ViewPetDetailsInteractor;

class GalleryViewMarkTest {
    private final MarkedViewModel markedViewModel = new MarkedViewModel();
    private final List<String> marked = new ArrayList<>();
    private GalleryView view;

    private void open() {
        open(new Pet("1", "Miso", Species.CAT, "Tabby", 2, PetSex.FEMALE, List.of(), "", false, true, true,
                java.math.BigDecimal.TEN, "", PetStatus.AVAILABLE));
    }

    private void open(Pet pet) {
        final InMemoryPetDataAccess data = new InMemoryPetDataAccess(List.of(pet));
        final GalleryViewModel viewModel = new GalleryViewModel();
        final List<FilterSpec> specs = FilterSpecs.loadRegistered();
        final BrowsePetsController controller = new BrowsePetsController(
                new BrowsePetsInteractor(data, new BrowsePetsPresenter(viewModel)), specs);
        final ViewPetDetailsController details = new ViewPetDetailsController(new ViewPetDetailsInteractor(data,
                new ViewPetDetailsPresenter(new PetDetailViewModel(), new ViewManagerModel())));
        view = new GalleryView(controller, viewModel, details, specs);
        view.setMarkHandler(marked::add);
        view.setMarkedViewModel(markedViewModel);
        view.loadAll();
    }

    @Test
    void rescueGroupsCardsCanBeMarked() {
        final ExternalPetListing source = new ExternalPetListing("Sample Rescue", "", "", "Adult", false,
                PetAgeGroup.ADULT, null, null);
        open(new Pet("2", "Fern", Species.CAT, "Tabby", 0, PetSex.FEMALE, List.of(), "", false, false, false,
                null, "", PetStatus.AVAILABLE, PetProfileDetails.UNLISTED, source));

        markButton(view).doClick();

        assertEquals(List.of("2"), marked);
    }

    private MarkButton markButton(Container container) {
        for (Component child : container.getComponents()) {
            if (child instanceof MarkButton) {
                return (MarkButton) child;
            }
            if (child instanceof Container) {
                final MarkButton found = markButton((Container) child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    @Test
    void eachCardHasAMarkButtonThatPassesTheCatOn() {
        open();

        markButton(view).doClick();

        assertEquals(List.of("1"), marked);
    }

    @Test
    void theMarkButtonFollowsTheMarkedCats() {
        open();
        assertTrue(markButton(view).getText().contains("Mark"));

        final MarkedState state = new MarkedState();
        state.setMarkedIds(Set.of("1"));
        markedViewModel.setState(state);
        markedViewModel.notifyStateChanged();

        assertTrue(markButton(view).getText().contains("Marked"));
    }

    @Test
    void aCardDrawnAfterTheMarksLoadedStartsMarked() {
        final MarkedState state = new MarkedState();
        state.setMarkedIds(Set.of("1"));
        markedViewModel.setState(state);

        open();

        assertTrue(markButton(view).getText().contains("Marked"));
    }

    @Test
    void theSidebarHeaderSitsAboveTheFilters() {
        open();
        final JPanel header = new JPanel();
        header.add(new JLabel("Sidebar header"));

        view.setSidebarHeader(header);

        assertTrue(header.getParent() != null);
    }

    @Test
    void theMarkButtonSitsToTheRightOfViewDetailsInsideTheCard() {
        open();
        final MarkButton mark = markButton(view);
        final java.awt.Container row = mark.getParent();
        final java.awt.Container card = row.getParent();
        card.setSize(card.getPreferredSize());
        card.doLayout();
        row.doLayout();
        final Component details = row.getComponent(0);

        assertEquals(details.getY() + details.getHeight() / 2, mark.getY() + mark.getHeight() / 2, 2);
        assertTrue(mark.getX() >= details.getX() + details.getWidth());
        assertTrue(row.getX() + mark.getX() + mark.getWidth() <= card.getWidth() - card.getInsets().right);
        assertTrue(row.getY() + row.getHeight() <= card.getHeight() - card.getInsets().bottom);
    }
}
