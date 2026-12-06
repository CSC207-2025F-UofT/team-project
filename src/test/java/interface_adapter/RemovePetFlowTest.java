package interface_adapter;

import interface_adapter.remove_pet.RemovePetController;
import interface_adapter.remove_pet.RemovePetPresenter;
import interface_adapter.remove_pet.RemovePetViewModel;
import org.junit.jupiter.api.Test;
import use_case.remove_pet.RemovePetInteractor;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class RemovePetFlowTest {
    // verifies successful removal and the subsequent failure
    // when attempting to remove the same pet agian
    @Test
    void testRemovePetFlow() {
        Set<String> pets = new HashSet<>(Set.of("P001", "P002"));
        RemovePetViewModel viewModel = new RemovePetViewModel();
        RemovePetPresenter presenter = new RemovePetPresenter(viewModel);
        RemovePetInteractor interactor = new RemovePetInteractor(pets::remove, presenter);
        RemovePetController controller = new RemovePetController(interactor);

        //Remove an existing pet.
        controller.removePet("P001");

        assertFalse(pets.contains("P001"));
        assertTrue(pets.contains("P002"));
        assertEquals("P001", viewModel.getState().getRemovedPetId());
        assertNull(viewModel.getState().getError());
        assertNull(viewModel.getState().getError());

        // Attempt to remove the same pet again.
        controller.removePet("P001");

        assertNull(viewModel.getState().getRemovedPetId());
        assertEquals("Pet P001 was not found.", viewModel.getState().getError());
    }

    // verifies that a data access failure is reported to the view model
    @Test
    void testDataAccessFailure() {
        RemovePetViewModel viewModel = new RemovePetViewModel();
        RemovePetPresenter presenter = new RemovePetPresenter(viewModel);

        RemovePetInteractor interactor =
                new RemovePetInteractor(petId -> {
                    throw new IllegalStateException("Network error");
                }, presenter);

        RemovePetController controller =
                new RemovePetController(interactor);

        controller.removePet("P001");

        assertNull(viewModel.getState().getRemovedPetId());
        assertNotNull(viewModel.getState().getError());
    }
}

