package interface_adapter.list_marked_pets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import interface_adapter.mark_pet.ToggleMarkController;
import interface_adapter.mark_pet.ToggleMarkPresenter;
import use_case.list_marked_pets.MarkedPetSummary;

class MarkedAdaptersTest {
    private final MarkedViewModel viewModel = new MarkedViewModel();

    private MarkedPetSummary pet(String id, String name, int age) {
        return new MarkedPetSummary(id, name, "CAT", "Tabby", age, "AVAILABLE", "photo.png");
    }

    @Test
    void listPresenterBuildsCardsAndRemembersTheMarkedIds() {
        new ListMarkedPetsPresenter(viewModel).presentMarkedPets(List.of(pet("1", "Miso", 2), pet("2", "Kiki", 1)));

        final MarkedState state = viewModel.getState();
        assertEquals(2, state.getCards().size());
        assertEquals("Cat, Tabby, 2 years old", state.getCards().get(0).getSummary());
        assertEquals("Cat, Tabby, 1 year old", state.getCards().get(1).getSummary());
        assertEquals("Status: Available", state.getCards().get(0).getStatus());
        assertEquals("photo.png", state.getCards().get(0).getPhotoPath());
        assertEquals(Set.of("1", "2"), state.getMarkedIds());
        assertEquals("", state.getMessage());
        assertFalse(state.isNeedsLogin());
    }

    @Test
    void listPresenterSaysSoWhenNothingIsMarked() {
        new ListMarkedPetsPresenter(viewModel).presentMarkedPets(List.of());

        assertTrue(viewModel.getState().getMessage().contains("not marked any cats"));
    }

    @Test
    void loginRequiredIsShownByBothPresenters() {
        new ListMarkedPetsPresenter(viewModel).presentLoginRequired();
        assertTrue(viewModel.getState().isNeedsLogin());
        assertTrue(viewModel.getState().getMessage().startsWith("Log in"));

        final MarkedViewModel other = new MarkedViewModel();
        new ToggleMarkPresenter(other).presentLoginRequired();
        assertTrue(other.getState().isNeedsLogin());
    }

    @Test
    void togglePresenterAddsAndRemovesTheMark() {
        final ToggleMarkPresenter presenter = new ToggleMarkPresenter(viewModel);
        new ListMarkedPetsPresenter(viewModel).presentMarkedPets(List.of(pet("1", "Miso", 2)));

        presenter.presentMarkChanged("2", true);
        assertEquals(Set.of("1", "2"), viewModel.getState().getMarkedIds());

        presenter.presentMarkChanged("1", false);
        assertEquals(Set.of("2"), viewModel.getState().getMarkedIds());
        assertTrue(viewModel.getState().getCards().isEmpty());
        assertTrue(viewModel.getState().getMessage().contains("not marked any cats"));
    }

    @Test
    void listenersAreToldAboutEveryChange() {
        final List<String> told = new ArrayList<>();
        viewModel.addListener(() -> told.add("changed"));

        new ToggleMarkPresenter(viewModel).presentMarkChanged("1", true);

        assertEquals(1, told.size());
    }

    @Test
    void controllersPassTheirArgumentsToTheUseCases() {
        final List<String> calls = new ArrayList<>();
        new ListMarkedPetsController(calls::add).list("ada");
        new ToggleMarkController(input -> calls.add(input.getAdopterId() + ":" + input.getPetId()))
                .toggle("ada", "7");

        assertEquals(List.of("ada", "ada:7"), calls);
    }
}
