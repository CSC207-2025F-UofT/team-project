package data_visualizer_app.use_case.customize_data;

/**
 * Input boundary for the customize data use case.
 */
public interface CustomizeDataInputBoundary
{
    void execute(CustomizeDataInputData inputData);

    /** Finds the columns and category values the user can choose from. */
    void loadCategoryOptions();

    void switchToGraphView();
}
