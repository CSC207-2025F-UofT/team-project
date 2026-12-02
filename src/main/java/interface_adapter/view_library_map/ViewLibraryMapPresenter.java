package interface_adapter.view_library_map;

import use_case.view_library_map.ViewLibraryMapOutputBoundary;
import use_case.view_library_map.ViewLibraryMapOutputData;

import java.util.List;

public class ViewLibraryMapPresenter
        implements ViewLibraryMapOutputBoundary {

    private final ViewLibraryMapViewModel viewModel;

    public ViewLibraryMapPresenter(
            ViewLibraryMapViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            ViewLibraryMapOutputData outputData) {

        viewModel.setError(null);

        viewModel.setMatchedLocation(
                outputData.getMatchedLocation());

        viewModel.setAllLocations(
                outputData.getAllLocations());

        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        viewModel.setError(errorMessage);
        viewModel.setMatchedLocation(null);
        viewModel.setAllLocations(List.of());

        viewModel.firePropertyChanged();
    }
}
