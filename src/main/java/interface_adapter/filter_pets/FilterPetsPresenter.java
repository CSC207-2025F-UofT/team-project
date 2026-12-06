package interface_adapter.filter_pets;

import use_case.filter_pets.FilterPetsOutputBoundary;
import use_case.filter_pets.FilterPetsOutputData;

public class FilterPetsPresenter implements FilterPetsOutputBoundary {
    private final FilterPetsViewModel viewModel;

    public FilterPetsPresenter(FilterPetsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(FilterPetsOutputData outputData) {
        FilterPetsState state = viewModel.getState(); // current state
        state.setPets(outputData.getFilteredPets());
        state.setBreedOptions(outputData.getAvailableBreeds());
        state.setSelectedBreed(outputData.getSelectedBreed());
        state.setSelectedSize(outputData.getSelectedSize());
        state.setSelectedAgeGroup(outputData.getSelectedAgeGroup());
        state.setSelectedGender(outputData.getSelectedGender());
        state.setErrorMessage(null);
        viewModel.setState(state);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        FilterPetsState state = viewModel.getState();
        state.setErrorMessage(errorMessage);
        viewModel.setState(state);
    }
}