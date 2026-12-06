package view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Component;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import data_access.FilePetDataAccessObject;
import interface_adapter.manage_pet.ManagePetController;
import interface_adapter.manage_pet.ManagePetPresenter;
import interface_adapter.manage_pet.ManagePetViewModel;
import use_case.manage_pet.ManagePetInteractor;

class PetFormProfileDetailsTest {
    @ParameterizedTest
    @CsvSource({"true, Yes", "false, No", ", Not listed"})
    void editFormShowsCoatAndChipValuesFromTheSavedListing(Boolean microchipped, String expectedChoice,
                                                           @TempDir Path folder) throws Exception {
        final Path file = folder.resolve("pets.json");
        final ManagePetViewModel model = new ManagePetViewModel();
        final var presenter = new ManagePetPresenter(model);
        final var writer = new ManagePetController(new ManagePetInteractor(new FilePetDataAccessObject(file),
                presenter));
        writer.add("Mochi", "CAT", "Tabby", "2", "FEMALE", List.of(), "", false, true, false,
                "75", "", "Gray", "Medium", microchipped);

        SwingUtilities.invokeAndWait(() -> {
            final var reader = new ManagePetController(new ManagePetInteractor(new FilePetDataAccessObject(file),
                    presenter));
            reader.refresh();
            final PetForm form = new PetForm(reader, model, model.getPets().get(0));
            final JComboBox<?> coat = (JComboBox<?>) field(form, "Hair length");
            final JComboBox<?> chip = (JComboBox<?>) field(form, "Microchipped");
            assertEquals("Gray", ((JTextField) field(form, "Color")).getText());
            assertEquals(List.of("", "Short", "Medium", "Long", "Hairless"), items(coat));
            assertEquals(List.of("Yes", "No", "Not listed"), items(chip));
            assertEquals("Medium", coat.getSelectedItem());
            assertEquals(expectedChoice, chip.getSelectedItem());
        });
    }

    private static Component field(PetForm form, String labelText) {
        for (Component child : form.getComponents()) {
            if (child instanceof JLabel label && label.getText().equals(labelText)) {
                return label.getLabelFor();
            }
        }
        throw new AssertionError("No form field for " + labelText);
    }

    private static List<?> items(JComboBox<?> box) {
        return IntStream.range(0, box.getItemCount()).mapToObj(box::getItemAt).toList();
    }
}
