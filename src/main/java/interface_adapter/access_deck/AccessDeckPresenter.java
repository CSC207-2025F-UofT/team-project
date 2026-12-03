package interface_adapter.access_deck;

import use_case.access_deck.AccessDeckOutputBoundary;
import use_case.access_deck.AccessDeckOutputData;

public class AccessDeckPresenter implements AccessDeckOutputBoundary {
    private final AccessDeckViewModel viewModel;

    public AccessDeckPresenter(AccessDeckViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(AccessDeckOutputData outputData) {
        viewModel.setSuccess(outputData.getDeckId(), outputData.getDeckName());
    }

    @Override
    public void prepareFailView(String error) {
        viewModel.setError(error);
    }
}
