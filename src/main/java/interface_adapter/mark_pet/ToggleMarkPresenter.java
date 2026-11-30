package interface_adapter.mark_pet;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import interface_adapter.list_marked_pets.MarkedCardData;
import interface_adapter.list_marked_pets.MarkedState;
import interface_adapter.list_marked_pets.MarkedViewModel;
import use_case.mark_pet.ToggleMarkOutputBoundary;

/**
 * Updates the marked cats the screens know about after a Mark button press.
 */
public class ToggleMarkPresenter implements ToggleMarkOutputBoundary {
    private final MarkedViewModel viewModel;

    /**
     * Creates the presenter.
     *
     * @param viewModel the model the Marked page and the Mark buttons listen to
     */
    public ToggleMarkPresenter(MarkedViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void presentMarkChanged(String petId, boolean marked) {
        final MarkedState old = viewModel.getState();
        final Set<String> ids = new LinkedHashSet<>(old.getMarkedIds());
        final List<MarkedCardData> cards = new ArrayList<>(old.getCards());
        if (marked) {
            ids.add(petId);
        } else {
            ids.remove(petId);
            cards.removeIf(card -> card.getPetId().equals(petId));
        }
        final MarkedState state = new MarkedState();
        state.setMarkedIds(ids);
        state.setCards(cards);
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
}
