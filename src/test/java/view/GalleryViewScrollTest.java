package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Point;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import data_access.InMemoryPetDataAccess;
import entity.Pet;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;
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

class GalleryViewScrollTest {

    @Test
    void showingTheCatsAgainStartsAtTheFirstCat() throws Exception {
        final List<Pet> pets = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            pets.add(new Pet("p" + i, "Cat" + i, Species.CAT, "Tabby", 2, PetSex.FEMALE, List.of(), "", false, true,
                    true, BigDecimal.TEN, "", PetStatus.AVAILABLE));
        }
        final InMemoryPetDataAccess data = new InMemoryPetDataAccess(pets);
        final GalleryViewModel viewModel = new GalleryViewModel();
        final List<FilterSpec> specs = FilterSpecs.loadRegistered();
        final GalleryView view = new GalleryView(new BrowsePetsController(
                new BrowsePetsInteractor(data, new BrowsePetsPresenter(viewModel)), specs), viewModel,
                new ViewPetDetailsController(new ViewPetDetailsInteractor(data,
                        new ViewPetDetailsPresenter(new PetDetailViewModel(), new ViewManagerModel()))), specs);
        view.loadAll();
        // The card scroll pane is the one in the centre of the gallery.
        final JScrollPane scroll = (JScrollPane) ((java.awt.BorderLayout) view.getLayout())
                .getLayoutComponent(view, java.awt.BorderLayout.CENTER);
        scroll.getViewport().setViewPosition(new Point(0, 500));

        view.loadAll();
        SwingUtilities.invokeAndWait(() -> { });

        assertEquals(0, scroll.getViewport().getViewPosition().y);
    }

    private GalleryView tallGallery() {
        final List<Pet> pets = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            pets.add(new Pet("p" + i, "Cat" + i, Species.CAT, "Tabby", 2, PetSex.FEMALE, List.of(), "", false, true,
                    true, BigDecimal.TEN, "", PetStatus.AVAILABLE));
        }
        final InMemoryPetDataAccess data = new InMemoryPetDataAccess(pets);
        final GalleryViewModel viewModel = new GalleryViewModel();
        final List<FilterSpec> specs = FilterSpecs.loadRegistered();
        final GalleryView view = new GalleryView(new BrowsePetsController(
                new BrowsePetsInteractor(data, new BrowsePetsPresenter(viewModel)), specs), viewModel,
                new ViewPetDetailsController(new ViewPetDetailsInteractor(data,
                        new ViewPetDetailsPresenter(new PetDetailViewModel(), new ViewManagerModel()))), specs);
        view.setSize(1000, 600);
        view.loadAll();
        view.doLayout();
        return view;
    }

    private static JScrollPane scrollOf(GalleryView view) {
        return (JScrollPane) ((java.awt.BorderLayout) view.getLayout())
                .getLayoutComponent(view, java.awt.BorderLayout.CENTER);
    }

    private static void layoutAgain(GalleryView view) throws Exception {
        SwingUtilities.invokeAndWait(() -> { });
        view.doLayout();
        scrollOf(view).doLayout();
        scrollOf(view).getViewport().doLayout();
    }

    @Test
    void comingBackFromADetailPageKeepsTheScrollPosition() throws Exception {
        final GalleryView view = tallGallery();
        layoutAgain(view);
        final JScrollPane scroll = scrollOf(view);
        scroll.getViewport().setViewPosition(new Point(0, 400));

        final javax.swing.JButton details = findButton(view, "View details");
        details.doClick();
        view.loadAll();
        layoutAgain(view);

        assertEquals(400, scroll.getViewport().getViewPosition().y);
    }

    private static javax.swing.JButton findButton(java.awt.Container root, String text) {
        for (java.awt.Component child : root.getComponents()) {
            if (child instanceof javax.swing.JButton button && text.equals(button.getText())) {
                return button;
            }
            if (child instanceof java.awt.Container container) {
                final javax.swing.JButton found = findButton(container, text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
