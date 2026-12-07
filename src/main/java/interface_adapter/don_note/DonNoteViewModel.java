package interface_adapter.don_note;

import interface_adapter.ViewModel;

/**
 * The view model behind the don's note. The DonNotePresenter changes its
 * state and the DonNotePanel on the game screen listens for the changes.
 *
 * It is not a screen of its own, so its name is never shown as a card.
 */
public class DonNoteViewModel extends ViewModel<DonNoteState> {

    public DonNoteViewModel() {
        super("don note");
        setState(new DonNoteState());
    }
}
