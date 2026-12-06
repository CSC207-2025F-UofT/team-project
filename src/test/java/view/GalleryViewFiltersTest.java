package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JTextField;

import org.junit.jupiter.api.Test;

import data_access.InMemoryPetDataAccess;
import entity.Pet;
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
import interface_adapter.view_pet_details.PetDetailViewModel;
import interface_adapter.view_pet_details.ViewPetDetailsController;
import interface_adapter.view_pet_details.ViewPetDetailsPresenter;
import use_case.browse_pets.BrowsePetsInteractor;
import use_case.view_pet_details.ViewPetDetailsInteractor;

/**
 * Use Case 3: the controls on the gallery's filter panel narrow the cards, and Clear filters brings them back.
 */
class GalleryViewFiltersTest {
    private final GalleryView view = openGallery();

    private static Pet cat(String id, String breed, PetSex sex, String color, String hair) {
        return new Pet(id, "Cat" + id, Species.CAT, breed, 3, sex, List.of(), "", false, true, true,
                BigDecimal.TEN, "", PetStatus.AVAILABLE, new PetProfileDetails(color, hair, null));
    }

    private GalleryView openGallery() {
        final InMemoryPetDataAccess data = new InMemoryPetDataAccess(List.of(
                cat("1", "Tabby", PetSex.FEMALE, "Brown", "Short"),
                cat("2", "Siamese", PetSex.MALE, "Cream", "Long"),
                cat("3", "Snowshoe", PetSex.MALE, "Black", "Short")));
        final GalleryViewModel viewModel = new GalleryViewModel();
        final List<FilterSpec> specs = FilterSpecs.loadRegistered();
        final BrowsePetsController controller = new BrowsePetsController(
                new BrowsePetsInteractor(data, new BrowsePetsPresenter(viewModel)), specs);
        final ViewPetDetailsController details = new ViewPetDetailsController(new ViewPetDetailsInteractor(data,
                new ViewPetDetailsPresenter(new PetDetailViewModel(), new ViewManagerModel())));
        final GalleryView gallery = new GalleryView(controller, viewModel, details, specs);
        gallery.loadAll();
        return gallery;
    }

    private <T extends Component> List<T> descendants(Container container, Class<T> type) {
        final List<T> found = new ArrayList<>();
        for (Component child : container.getComponents()) {
            if (type.isInstance(child)) {
                found.add(type.cast(child));
            }
            if (child instanceof Container) {
                found.addAll(descendants((Container) child, type));
            }
        }
        return found;
    }

    private int cards() {
        return (int) descendants(view, JButton.class).stream()
                .filter(button -> "View details".equals(button.getText())).count();
    }

    private <T extends JComponent> T control(Class<T> type, String accessibleName) {
        for (T candidate : descendants(view, type)) {
            if (accessibleName.equals(candidate.getAccessibleContext().getAccessibleName())) {
                return candidate;
            }
        }
        throw new AssertionError("No control named " + accessibleName);
    }

    private void pick(JComboBox<?> box, String label) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (label.equals(box.getItemAt(i).toString())) {
                box.setSelectedIndex(i);
                return;
            }
        }
        throw new AssertionError("No option " + label);
    }

    @Test
    void sexBoxNarrowsTheCards() {
        assertEquals(3, cards());

        pick(control(JComboBox.class, "Sex filter"), "Male");

        assertEquals(2, cards());
    }

    @Test
    void breedTextNarrowsTheCards() {
        final JTextField breed = control(JTextField.class, "Breed filter");

        breed.setText("persian");
        assertEquals(0, cards());
        breed.setText("snow");
        assertEquals(1, cards());
    }

    @Test
    void colorAndHairLengthWorkTogether() {
        control(JTextField.class, "Color filter").setText("BLACK");
        final JComboBox<?> hair = control(JComboBox.class, "Hair length filter");

        pick(hair, "Long");
        assertEquals(0, cards());
        pick(hair, "Short");
        assertEquals(1, cards());
    }

    @Test
    void clearFiltersBringsEveryCatBack() {
        pick(control(JComboBox.class, "Sex filter"), "Female");
        control(JTextField.class, "Breed filter").setText("siamese");
        assertEquals(0, cards());

        descendants(view, JButton.class).stream()
                .filter(button -> "Clear filters".equals(button.getText()))
                .findFirst().orElseThrow().doClick();

        assertEquals(3, cards());
        assertTrue(control(JTextField.class, "Breed filter").getText().isEmpty());
    }
}
