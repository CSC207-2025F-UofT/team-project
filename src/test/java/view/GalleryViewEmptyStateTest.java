package view;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JTextField;

import org.junit.jupiter.api.Test;

import data_access.InMemoryPetDataAccess;
import interface_adapter.ViewManagerModel;
import interface_adapter.browse_pets.BrowsePetsController;
import interface_adapter.browse_pets.BrowsePetsPresenter;
import interface_adapter.browse_pets.FilterSpec;
import interface_adapter.browse_pets.FilterSpecs;
import interface_adapter.browse_pets.GalleryViewModel;
import interface_adapter.view_pet_details.PetDetailViewModel;
import interface_adapter.view_pet_details.ViewPetDetailsController;
import interface_adapter.view_pet_details.ViewPetDetailsPresenter;
import use_case.browse_pets.BrowsePetsInteractor;
import use_case.view_pet_details.ViewPetDetailsInteractor;

class GalleryViewEmptyStateTest {

    private GalleryView view(InMemoryPetDataAccess data) {
        final GalleryViewModel viewModel = new GalleryViewModel();
        final List<FilterSpec> specs = FilterSpecs.loadRegistered();
        final BrowsePetsController controller = new BrowsePetsController(
                new BrowsePetsInteractor(data, new BrowsePetsPresenter(viewModel)), specs);
        final ViewPetDetailsController details = new ViewPetDetailsController(new ViewPetDetailsInteractor(data,
                new ViewPetDetailsPresenter(new PetDetailViewModel(), new ViewManagerModel())));
        return new GalleryView(controller, viewModel, details, specs);
    }

    private entity.Pet oneCat() {
        return new entity.Pet("1", "Miso", entity.Species.CAT, "Tabby", 2, entity.PetSex.FEMALE, List.of(), "",
                false, true, true, java.math.BigDecimal.TEN, "", entity.PetStatus.AVAILABLE);
    }

    private List<String> labels(GalleryView view) {
        final List<String> texts = new ArrayList<>();
        collect(view, texts);
        return texts;
    }

    private void collect(java.awt.Container container, List<String> texts) {
        for (java.awt.Component child : container.getComponents()) {
            if (child instanceof JLabel && ((JLabel) child).getText() != null) {
                texts.add(((JLabel) child).getText());
            }
            if (child instanceof java.awt.Container) {
                collect((java.awt.Container) child, texts);
            }
        }
    }

    @Test
    void aShelterWithNoCatsSaysNoCatsAreAvailable() {
        final GalleryView gallery = view(new InMemoryPetDataAccess(List.of()));

        gallery.loadAll();

        assertTrue(labels(gallery).contains(
                "There are no cats available for adoption right now. Please check back soon."));
    }

    @Test
    void filtersThatMatchNothingBlameTheFilters() {
        final GalleryView gallery = view(new InMemoryPetDataAccess(List.of(oneCat())));
        gallery.loadAll();

        final List<JTextField> fields = new ArrayList<>();
        collectFields(gallery, fields);
        fields.get(0).setText("no such breed");

        assertTrue(labels(gallery).contains("No cats match your filters. Try clearing some filters."));
    }

    private void collectFields(java.awt.Container container, List<JTextField> fields) {
        for (java.awt.Component child : container.getComponents()) {
            if (child instanceof JTextField) {
                fields.add((JTextField) child);
            }
            if (child instanceof java.awt.Container) {
                collectFields((java.awt.Container) child, fields);
            }
        }
    }
}
