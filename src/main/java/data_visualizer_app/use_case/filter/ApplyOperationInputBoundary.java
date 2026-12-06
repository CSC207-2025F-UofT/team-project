package data_visualizer_app.use_case.filter;

public interface ApplyOperationInputBoundary {
    void execute(ApplyOperationInputData inputData);

    /** Shows the current working set without changing it. */
    void loadCurrentData();

    void switchToGraphView();
}
