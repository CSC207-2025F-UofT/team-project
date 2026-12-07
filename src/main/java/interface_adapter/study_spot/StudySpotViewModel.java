package interface_adapter.study_spot;

import interface_adapter.ViewModel;

/**
 * The view model behind the race screen. The StudySpotPresenter changes
 * its state and the StudySpotView listens for the changes.
 */
public class StudySpotViewModel extends ViewModel<StudySpotState> {

    public StudySpotViewModel() {
        super("study_spot");
        setState(new StudySpotState());
    }
}
