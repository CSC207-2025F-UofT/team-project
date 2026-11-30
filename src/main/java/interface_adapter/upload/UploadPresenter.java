package interface_adapter.upload;

import use_case.upload.UploadOutputBoundary;
import use_case.upload.UploadOutputData;

/**
 * The Presenter for the Upload Use Case.
 */
public class UploadPresenter implements UploadOutputBoundary {

    private final UploadViewModel uploadViewModel;

    /**
     * Creates an UploadPresenter with given view model.
     * @param uploadViewModel The view model for the Upload View.
     */
    public UploadPresenter(UploadViewModel uploadViewModel) {
        this.uploadViewModel = uploadViewModel;
    }

    /**
     * Clears the form and shows a confirmation message, so the user can upload another photo.
     * @param outputData The output data.
     */
    @Override
    public void prepareSuccessView(UploadOutputData outputData) {
        final UploadState state = new UploadState();
        state.setSuccessMessage("\"" + outputData.getTitle() + "\" was uploaded.");
        uploadViewModel.setState(state);
        uploadViewModel.notifyStateChanged();
    }

    /**
     * Shows the error message and keeps what the user entered, so they can fix it.
     * @param errorMessage The explanation of the failure.
     */
    @Override
    public void prepareFailView(String errorMessage) {
        final UploadState state = uploadViewModel.getState();
        state.setError(errorMessage);
        uploadViewModel.notifyStateChanged();
    }
}
