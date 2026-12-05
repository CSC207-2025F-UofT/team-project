package interface_adapter.profile;

import use_case.export_stats.ExportStatsOutputBoundary;
import use_case.export_stats.ExportStatsOutputData;

/**
 * The Presenter for the Export Stats Use Case. Shows a popup on the Profile
 * screen saying where the image was saved, or why it wasn't.
 */
public class ExportStatsPresenter implements ExportStatsOutputBoundary {

    private final ProfileViewModel profileViewModel;

    /**
     * Creates the presenter for the Export Stats use case.
     *
     * @param profileViewModel the Profile screen's view model
     */
    public ExportStatsPresenter(ProfileViewModel profileViewModel) {
        this.profileViewModel = profileViewModel;
    }

    @Override
    public void prepareSuccessView(ExportStatsOutputData outputData) {
        final ProfileState state = profileViewModel.getState();
        state.setMessage("Saved your stats card to:\n" + outputData.getFilePath());
        profileViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ProfileState state = profileViewModel.getState();
        state.setError(errorMessage);
        profileViewModel.notifyStateChanged();
    }
}
