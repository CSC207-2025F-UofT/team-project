package interface_adapter.remove_pet;

import use_case.remove_pet.RemovePetOutputBoundary;

public class RemovePetPresenter implements RemovePetOutputBoundary {
    private final RemovePetViewModel viewModel;

    public RemovePetPresenter(RemovePetViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(String petID){
        final RemovePetState state = viewModel.getState();
        state.setRemovedPetId(petID);
        state.setError(null);
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailureView(String message){
        final RemovePetState state = viewModel.getState();
        state.setRemovedPetId(null);
        state.setError(message);
        viewModel.firePropertyChanged();
    }
}

