package interface_adapter.list_marked_pets;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import use_case.list_marked_pets.ListMarkedPetsOutputBoundary;
import use_case.list_marked_pets.MarkedPetSummary;

/**
 * Turns the marked cats into card text and hands it to the view model.
 */
public class ListMarkedPetsPresenter implements ListMarkedPetsOutputBoundary {
    private final MarkedViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the model the Marked page listens to
     */
    public ListMarkedPetsPresenter(MarkedViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void presentMarkedPets(List<MarkedPetSummary> pets) {
        final List<MarkedCardData> cards = new ArrayList<>();
        final Set<String> ids = new LinkedHashSet<>();
        for (MarkedPetSummary pet : pets) {
            cards.add(toCard(pet));
            ids.add(pet.getPetId());
        }
        final MarkedState state = new MarkedState();
        state.setCards(cards);
        state.setMarkedIds(ids);
        if (cards.isEmpty()) {
            state.setMessage("You have not marked any cats yet. Press Mark on a cat you like.");
        }
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void presentLoginRequired() {
        final MarkedState state = new MarkedState();
        state.setNeedsLogin(true);
        state.setMessage("Log in to mark cats and to see the ones you marked.");
        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    private MarkedCardData toCard(MarkedPetSummary pet) {
        final String age = pet.getReportedAge().isEmpty()
                ? (pet.getAgeYears() == 1 ? "1 year old" : pet.getAgeYears() + " years old") : pet.getReportedAge();
        final String summary = capitalize(pet.getSpecies()) + ", " + pet.getBreed() + ", " + age;
        return new MarkedCardData(pet.getPetId(), pet.getName(), summary,
                "Status: " + capitalize(pet.getStatus()), pet.getPhotoPath(), pet.getOrganization(), pet.getWebsite());
    }

    private String capitalize(String text) {
        return text.substring(0, 1) + text.substring(1).toLowerCase();
    }
}
