package interface_adapter.don_note;

import use_case.don_note.DonNoteOutputBoundary;
import use_case.don_note.DonNoteOutputData;

/** Puts what the don has to say into the view model for the game screen. */
public class DonNotePresenter implements DonNoteOutputBoundary {

    private final DonNoteViewModel donNoteViewModel;

    public DonNotePresenter(DonNoteViewModel donNoteViewModel) {
        this.donNoteViewModel = donNoteViewModel;
    }

    @Override
    public void prepareNoteView(DonNoteOutputData outputData) {
        DonNoteState state = new DonNoteState();
        state.setText(outputData.getText());
        state.setWorried(outputData.isWorried());
        donNoteViewModel.setState(state);
        donNoteViewModel.firePropertyChanged();
    }
}
