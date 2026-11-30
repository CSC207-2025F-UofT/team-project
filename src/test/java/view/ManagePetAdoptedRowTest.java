package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.awt.Color;
import java.awt.Component;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import javax.swing.JList;
import javax.swing.ListModel;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import data_access.FilePetDataAccessObject;
import entity.Pet;
import entity.PetSex;
import entity.PetStatus;
import entity.Species;
import interface_adapter.manage_pet.ManagePetController;
import interface_adapter.manage_pet.ManagePetPresenter;
import interface_adapter.manage_pet.ManagePetViewModel;
import interface_adapter.manage_pet.PetViewData;
import use_case.manage_pet.ManagePetInteractor;

class ManagePetAdoptedRowTest {
    private static final Color RED_ROW = new Color(255, 205, 205);

    @TempDir
    Path folder;

    private static Pet pet(String id, String name, PetStatus status) {
        return new Pet(id, name, Species.CAT, "Tabby", 2, PetSex.FEMALE, List.of(), "", false, true, true,
                BigDecimal.ZERO, "", status);
    }

    @SuppressWarnings("unchecked")
    private static JList<PetViewData> list(ManagePetView view, String fieldName) throws ReflectiveOperationException {
        final Field field = ManagePetView.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return (JList<PetViewData>) field.get(view);
    }

    private static Component row(JList<PetViewData> list, String name, boolean selected) {
        final ListModel<PetViewData> model = list.getModel();
        for (int i = 0; i < model.getSize(); i++) {
            if (model.getElementAt(i).getName().equals(name)) {
                return list.getCellRenderer().getListCellRendererComponent(list, model.getElementAt(i), i,
                        selected, false);
            }
        }
        throw new AssertionError(name + " is not in the list");
    }

    private ManagePetView view() {
        final FilePetDataAccessObject pets = new FilePetDataAccessObject(folder.resolve("pets.json"),
                List.of(pet("1", "Piggy", PetStatus.ADOPTED), pet("2", "Olivia", PetStatus.AVAILABLE)));
        final ManagePetViewModel viewModel = new ManagePetViewModel();
        final ManagePetController controller =
                new ManagePetController(new ManagePetInteractor(pets, new ManagePetPresenter(viewModel)));
        final ManagePetView view = new ManagePetView(controller, viewModel);
        controller.refresh();
        return view;
    }

    @Test
    void adoptedPetIsARedRow() throws ReflectiveOperationException {
        assertEquals(RED_ROW, row(list(view(), "managedPets"), "Piggy", false).getBackground());
    }

    @Test
    void availablePetIsNotRed() throws ReflectiveOperationException {
        assertNotEquals(RED_ROW, row(list(view(), "managedPets"), "Olivia", false).getBackground());
    }

    @Test
    void selectedAdoptedPetIsADarkRedRow() throws ReflectiveOperationException {
        assertEquals(new Color(190, 30, 30), row(list(view(), "managedPets"), "Piggy", true).getBackground());
    }

    @Test
    void adoptedPetIsMovedToTheBottom() throws ReflectiveOperationException {
        final ListModel<PetViewData> model = list(view(), "managedPets").getModel();

        assertEquals("Olivia", model.getElementAt(0).getName());
        assertEquals("Piggy", model.getElementAt(model.getSize() - 1).getName());
    }
}
