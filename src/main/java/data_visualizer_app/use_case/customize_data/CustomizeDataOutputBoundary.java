package data_visualizer_app.use_case.customize_data;

/**
 * Output boundary for the customize data use case.
 */
public interface CustomizeDataOutputBoundary
{
    void prepareSuccessView(CustomizeDataOutputData outputData);

    void prepareFailView(String errorMessage);

    void prepareCategoryOptionsView(CategoryOptionsOutputData outputData);

    void prepareSwitchToGraphView();
}
