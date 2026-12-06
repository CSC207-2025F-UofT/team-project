package data_visualizer_app.interface_adapter.export;

import data_visualizer_app.use_case.export.SaveDataOutputBoundary;
import data_visualizer_app.use_case.export.SaveDataOutputData;

/**
 * Presenter for the Export use case.
 * Formats the output from the Interactor and updates the ViewModel.
 */
public class SaveDataPresenter implements SaveDataOutputBoundary {

    /** The view model to update. */
    private final SaveDataViewModel saveDataViewModel;

    /**
     * Constructs the presenter.
     *
     * @param saveDataViewModel the view model
     */
    public SaveDataPresenter(SaveDataViewModel saveDataViewModel) {
        this.saveDataViewModel = saveDataViewModel;
    }

    /**
     * Prepares the success state in the view model.
     *
     * @param outputData the success data from the interactor
     */
    @Override
    public void prepareSuccessView(SaveDataOutputData outputData) {
        saveDataViewModel.setState(new SaveDataState(outputData.getMessage(), true));
        saveDataViewModel.notifyExportCompleted();
    }

    /**
     * Prepares the failure state in the view model.
     *
     * @param error the error message from the interactor
     */
    @Override
    public void prepareFailView(String error) {
        saveDataViewModel.setState(new SaveDataState(error, false));
        saveDataViewModel.notifyExportCompleted();
    }
}
