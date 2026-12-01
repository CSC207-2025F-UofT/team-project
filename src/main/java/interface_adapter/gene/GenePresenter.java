package interface_adapter.gene;

import use_case.gene.GeneOutputBoundary;
import use_case.gene.GeneOutputData;

public class GenePresenter implements GeneOutputBoundary {

    private final GeneViewModel viewModel;

    public GenePresenter(GeneViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(GeneOutputData outputData) {

        GeneState state = new GeneState(
                outputData.getGenes(),
                outputData.getMessage(),
                "");

        viewModel.setState(state);
        viewModel.firePropertyChanged();

        if (outputData.isDataChanged()) {
            viewModel.fireGeneDataChanged();
        }
    }

    @Override
    public void prepareFailView(String errorMessage) {

        GeneState oldState = viewModel.getState();

        GeneState newState = new GeneState(
                oldState.getGenes(),
                "",
                errorMessage);

        viewModel.setState(newState);
        viewModel.firePropertyChanged();
    }
}