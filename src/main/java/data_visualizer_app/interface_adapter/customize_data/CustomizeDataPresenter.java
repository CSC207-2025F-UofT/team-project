package data_visualizer_app.interface_adapter.customize_data;

import data_visualizer_app.use_case.customize_data.CustomizeDataOutputBoundary;
import data_visualizer_app.use_case.customize_data.CustomizeDataOutputData;

/**
 * Puts the use case result into the view model so the view can show it.
 */
public class CustomizeDataPresenter implements CustomizeDataOutputBoundary
{
    private final CustomizeDataViewModel customizeDataViewModel;

    public CustomizeDataPresenter(CustomizeDataViewModel customizeDataViewModel)
    {
        this.customizeDataViewModel = customizeDataViewModel;
    }

    @Override
    public void prepareSuccessView(CustomizeDataOutputData outputData)
    {
        final CustomizeDataState state = new CustomizeDataState();
        state.setColumnName(outputData.getColumnName());
        state.setColourByCategory(outputData.getColourByCategory());
        state.setShapeByCategory(outputData.getShapeByCategory());
        state.setErrorMessage(null);

        customizeDataViewModel.setState(state);
        customizeDataViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage)
    {
        final CustomizeDataState state = customizeDataViewModel.getState();
        state.setErrorMessage(errorMessage);

        customizeDataViewModel.setState(state);
        customizeDataViewModel.notifyStateChanged();
    }
}
