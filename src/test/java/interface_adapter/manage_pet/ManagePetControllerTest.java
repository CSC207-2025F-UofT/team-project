package interface_adapter.manage_pet;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import data_access.FilePetDataAccessObject;
import use_case.manage_pet.BreedLookupInteractor;
import use_case.manage_pet.BreedReference;
import use_case.manage_pet.ManagePetInteractor;

class ManagePetControllerTest {
    @TempDir
    private Path folder;

    private final ManagePetViewModel viewModel = new ManagePetViewModel();

    @Test
    void editsTheSavedListingAndRemovesItFromThePublicCatalog() {
        final Path file = folder.resolve("pets.json");
        final ManagePetController controller = new ManagePetController(interactor(file));
        addCat(controller);
        final String id = viewModel.getPets().get(0).getId();

        controller.edit(id, "Maple", "CAT", "Tabby", "3", "FEMALE", List.of("CALM"), "", false, true, false,
                "80", "", "Gray", "Medium", false);

        final ManagePetController reopened = new ManagePetController(interactor(file));
        reopened.refresh();
        final PetViewData listing = viewModel.getAvailablePets().get(0);
        assertEquals(id, listing.getId());
        assertEquals("Maple", listing.getName());
        assertEquals("Gray", listing.getColor());
        assertEquals("Medium", listing.getHairLength());
        assertEquals(Boolean.FALSE, listing.getMicrochipped());

        reopened.remove(id);

        assertEquals("Pet listing removed.", viewModel.getMessage());
        assertTrue(viewModel.getPets().isEmpty());
        assertTrue(viewModel.getAvailablePets().isEmpty());
        assertTrue(new FilePetDataAccessObject(file).getAvailablePets().isEmpty());
    }

    @Test
    void invalidEditShowsAnErrorAndPreservesTheDisplayedAndStoredListing() {
        final Path file = folder.resolve("pets.json");
        final ManagePetController controller = new ManagePetController(interactor(file));
        addCat(controller);
        final PetViewData original = viewModel.getPets().get(0);

        controller.edit(original.getId(), "Maple", "CAT", "Tabby", "2.5", "FEMALE", List.of(), "", false,
                true, false, "80", "", "Gray", "Medium", false);

        assertTrue(viewModel.hasError());
        assertEquals("Enter the age in whole years.", viewModel.getMessage());
        assertEquals(List.of("Mochi"), viewModel.getPets().stream().map(PetViewData::getName).toList());
        assertEquals(List.of("Mochi"), viewModel.getAvailablePets().stream().map(PetViewData::getName).toList());
        assertEquals("Mochi", new FilePetDataAccessObject(file).findById(original.getId()).getName());

        controller.refresh();
        assertFalse(viewModel.hasError());
        assertEquals("", viewModel.getMessage());
    }

    @Test
    void providesTheReferencePhotoAndTemperamentWithoutAddingAListing() {
        final Path file = folder.resolve("pets.json");
        final byte[] photo = {1, 2, 3};
        final var lookup = new BreedLookupInteractor(name -> {
            assertEquals("Siamese", name);
            return Optional.of(new BreedReference("Siamese", "Social, curious", photo));
        });
        final var controller = new ManagePetController(interactor(file), lookup);

        final BreedReferenceViewData suggestion = controller.lookupBreed(" Siamese ").orElseThrow();

        assertEquals("Siamese", suggestion.getName());
        assertEquals("Social, curious", suggestion.getTemperament());
        assertArrayEquals(photo, suggestion.getPhoto());
        assertTrue(new FilePetDataAccessObject(file).getPets().isEmpty());
    }

    @Test
    void canSaveManuallyAfterTheBreedProviderFails() {
        final Path file = folder.resolve("pets.json");
        final var lookup = new BreedLookupInteractor(name -> {
            throw new IllegalStateException("Breed lookup is unavailable.");
        });
        final var controller = new ManagePetController(interactor(file), lookup);

        assertThrows(IllegalStateException.class, () -> controller.lookupBreed("Tabby"));
        addCat(controller);

        assertFalse(viewModel.hasError());
        assertEquals("Tabby", viewModel.getAvailablePets().get(0).getBreed());
    }

    private ManagePetInteractor interactor(Path file) {
        return new ManagePetInteractor(new FilePetDataAccessObject(file), new ManagePetPresenter(viewModel));
    }

    private static void addCat(ManagePetController controller) {
        controller.add("Mochi", "CAT", "Tabby", "2", "FEMALE", List.of(), "", false, true, false,
                "75", "", "Brown", "Short", true);
    }
}
