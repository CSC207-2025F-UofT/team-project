package interface_adapter.profile;

import use_case.delete_stamp.DeleteStampOutputBoundary;
import use_case.delete_stamp.DeleteStampOutputData;

/**
 * Presenter for the Delete Stamp use case: confirms the deletion on the Profile and asks for the
 * Profile to be reloaded, so the stats and stamp tree no longer include the deleted stamp.
 */
public class DeleteStampPresenter implements DeleteStampOutputBoundary {

    private final ProfileViewModel profileViewModel;

    /**
     * Creates the presenter for the Delete Stamp use case.
     *
     * @param profileViewModel the Profile screen's view model
     */
    public DeleteStampPresenter(ProfileViewModel profileViewModel) {
        this.profileViewModel = profileViewModel;
    }

    @Override
    public void prepareSuccessView(DeleteStampOutputData outputData) {
        final ProfileState state = profileViewModel.getState();
        state.setMessage("Deleted your " + outputData.getDishName() + " stamp.");
        state.setRefreshNeeded(true);
        profileViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ProfileState state = profileViewModel.getState();
        state.setError(errorMessage);
        state.setRefreshNeeded(true);
        profileViewModel.notifyStateChanged();
    }
}
