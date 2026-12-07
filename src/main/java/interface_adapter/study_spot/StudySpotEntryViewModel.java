package interface_adapter.study_spot;

import interface_adapter.ViewModel;

/**
 * The view model behind the "Race for a seat" button. Its state is true
 * while the player is at Robarts in a game that is still going. The
 * StudySpotPresenter sets it, and every StudySpotPanel listens and
 * redraws itself.
 *
 * It is not a screen of its own, so its name is never shown as a card.
 */
public class StudySpotEntryViewModel extends ViewModel<Boolean> {

    public StudySpotEntryViewModel() {
        super("study spot entry");
        setState(false);
    }
}
