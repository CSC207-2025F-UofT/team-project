package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import javax.swing.JPanel;
import javax.swing.JScrollPane;

import org.junit.jupiter.api.Test;

class GalleryScrollSpeedTest {

    @Test
    void aScrollPaneStartsAtOnePixelPerStep() {
        final JScrollPane pane = new JScrollPane(new JPanel());

        assertEquals(1, pane.getVerticalScrollBar().getUnitIncrement());
    }

    @Test
    void applyMakesBothBarsMoveInBiggerSteps() {
        final JScrollPane pane = new JScrollPane(new JPanel());

        GalleryScrollSpeed.apply(pane);

        assertEquals(GalleryScrollSpeed.UNIT_INCREMENT, pane.getVerticalScrollBar().getUnitIncrement());
        assertEquals(GalleryScrollSpeed.UNIT_INCREMENT, pane.getHorizontalScrollBar().getUnitIncrement());
        assertEquals(GalleryScrollSpeed.BLOCK_INCREMENT, pane.getVerticalScrollBar().getBlockIncrement());
        assertTrue(GalleryScrollSpeed.UNIT_INCREMENT > 10);
    }

    @Test
    void everyScrollPaneOfTheGalleryUsesTheFasterSteps() {
        final data_access.InMemoryPetDataAccess data =
                new data_access.InMemoryPetDataAccess(data_access.StarterPetCatalog.createPets());
        final interface_adapter.browse_pets.GalleryViewModel viewModel =
                new interface_adapter.browse_pets.GalleryViewModel();
        final java.util.List<interface_adapter.browse_pets.FilterSpec> specs =
                interface_adapter.browse_pets.FilterSpecs.loadRegistered();
        final GalleryView gallery = new GalleryView(new interface_adapter.browse_pets.BrowsePetsController(
                new use_case.browse_pets.BrowsePetsInteractor(data,
                        new interface_adapter.browse_pets.BrowsePetsPresenter(viewModel)), specs),
                viewModel, new interface_adapter.view_pet_details.ViewPetDetailsController(
                        new use_case.view_pet_details.ViewPetDetailsInteractor(data,
                                new interface_adapter.view_pet_details.ViewPetDetailsPresenter(
                                        new interface_adapter.view_pet_details.PetDetailViewModel(),
                                        new interface_adapter.ViewManagerModel()))), specs);

        final java.util.List<JScrollPane> panes = new java.util.ArrayList<>();
        collect(gallery, panes);

        assertEquals(2, panes.size());
        for (JScrollPane pane : panes) {
            assertEquals(GalleryScrollSpeed.UNIT_INCREMENT, pane.getVerticalScrollBar().getUnitIncrement());
        }
    }

    private void collect(java.awt.Container container, java.util.List<JScrollPane> found) {
        for (java.awt.Component child : container.getComponents()) {
            if (child instanceof JScrollPane) {
                found.add((JScrollPane) child);
            }
            if (child instanceof java.awt.Container) {
                collect((java.awt.Container) child, found);
            }
        }
    }
}
