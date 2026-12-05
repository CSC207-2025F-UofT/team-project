package data_visualizer_app.interface_adapter.customize_data;

import data_visualizer_app.use_case.customize_data.CustomizeDataInputBoundary;
import data_visualizer_app.use_case.customize_data.CustomizeDataInputData;

import java.util.Map;

/**
 * Turns the view's input into input data and runs the customize data use case.
 */
public class CustomizeDataController
{
    private final CustomizeDataInputBoundary customizeDataInteractor;

    public CustomizeDataController(CustomizeDataInputBoundary customizeDataInteractor)
    {
        this.customizeDataInteractor = customizeDataInteractor;
    }

    public void execute(String columnName,
                        Map<String, String> colourByCategory,
                        Map<String, String> shapeByCategory)
    {
        final CustomizeDataInputData inputData =
                new CustomizeDataInputData(columnName, colourByCategory, shapeByCategory);
        customizeDataInteractor.execute(inputData);
    }

    public void loadCategoryOptions()
    {
        customizeDataInteractor.loadCategoryOptions();
    }

    public void switchToGraphView()
    {
        customizeDataInteractor.switchToGraphView();
    }
}
