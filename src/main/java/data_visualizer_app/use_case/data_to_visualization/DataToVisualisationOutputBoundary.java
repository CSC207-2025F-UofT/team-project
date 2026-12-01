package data_visualizer_app.use_case.data_to_visualization;

public interface DataToVisualisationOutputBoundary {

    void prepareSuccessView(DataToVisualisationOutputData outputData);

    void prepareFailView(String errorMessage);
}
