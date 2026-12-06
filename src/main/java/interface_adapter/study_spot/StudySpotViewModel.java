package interface_adapter.study_spot;

import interface_adapter.ViewModel;

public class StudySpotViewModel extends ViewModel<StudySpotState> {

    public StudySpotViewModel() {
        super("study_spot");
        setState(new StudySpotState());
    }
}