package interface_adapter.activity_recommendation;

import use_case.activity_recommendation.GetRecommendationsOutputBoundary;
import use_case.activity_recommendation.GetRecommendationsOutputData;

import java.util.Collections;

public class GetRecommendationsPresenter
        implements GetRecommendationsOutputBoundary {

    private final ActivityRecommendationsViewModel viewModel;

    public GetRecommendationsPresenter(
            ActivityRecommendationsViewModel viewModel) {

        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            GetRecommendationsOutputData outputData) {

        viewModel.setDestination(
                outputData.getDestination());

        viewModel.setRecommendations(
                outputData.getRecommendations());

        viewModel.setError("");
        viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String error) {

        viewModel.setDestination("");
        viewModel.setRecommendations(
                Collections.emptyList());

        viewModel.setError(error);
        viewModel.firePropertyChanged();
    }
}
