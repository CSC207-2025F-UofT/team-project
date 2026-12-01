package interface_adapter.gene;

import use_case.gene.GeneInteractionOutputBoundary;
import use_case.gene.GeneInteractionOutputData;

public class GeneInteractionPresenter
        implements GeneInteractionOutputBoundary {

    private final GeneInteractionViewModel viewModel;

    public GeneInteractionPresenter(
            GeneInteractionViewModel viewModel) {

        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            GeneInteractionOutputData outputData) {

        GeneInteractionState state =
                new GeneInteractionState(
                        outputData.getInteractions(),
                        outputData.getMessage(),
                        "");

        viewModel.setState(state);
        viewModel.firePropertyChanged();

        if (outputData.isDataChanged()) {
            viewModel.fireInteractionDataChanged();
        }
    }

    @Override
    public void prepareFailView(String errorMessage) {

        GeneInteractionState oldState =
                viewModel.getState();

        GeneInteractionState newState =
                new GeneInteractionState(
                        oldState.getInteractions(),
                        "",
                        errorMessage);

        viewModel.setState(newState);
        viewModel.firePropertyChanged();
    }
}