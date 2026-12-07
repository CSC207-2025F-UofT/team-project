package interface_adapter.midterm;

import interface_adapter.ViewModel;

/**
 * The view model behind the "Sit the midterm" button. The
 * MidtermPresenter says whether there is a midterm to sit here, and
 * every MidtermPanel listens and redraws itself.
 *
 * It is not a screen of its own, so its name is never shown as a card.
 */
public class MidtermEntryViewModel extends ViewModel<MidtermEntryState> {

    public MidtermEntryViewModel() {
        super("midterm entry");
        setState(new MidtermEntryState());
    }
}
