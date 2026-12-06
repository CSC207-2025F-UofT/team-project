package data_visualizer_app.use_case.filter;

public interface ApplyOperationOutputBoundary {
    void prepareSuccessView(ApplyOperationOutputData outputData);

    void prepareFailView(String errorMessage);

    void prepareSwitchToGraphView();
}
