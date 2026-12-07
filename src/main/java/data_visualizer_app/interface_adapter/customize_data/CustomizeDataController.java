package data_visualizer_app.interface_adapter.customize_data;

import data_visualizer_app.use_case.customize_data.CustomizeDataInputBoundary;
import data_visualizer_app.use_case.customize_data.CustomizeDataInputData;
import java.util.Map;

/** Turns the view's input into input data and runs the customize data use case. */
public class CustomizeDataController {
  private final CustomizeDataInputBoundary customizeDataInteractor;

  public CustomizeDataController(CustomizeDataInputBoundary customizeDataInteractor) {
    this.customizeDataInteractor = customizeDataInteractor;
  }

  /**
   * Sends the user's colour and shape choices to the use case.
   *
   * @param columnName the column whose values are the categories
   * @param colourByCategory category to colour as "#RRGGBB"
   * @param shapeByCategory category to shape name
   */
  public void execute(
      String columnName,
      Map<String, String> colourByCategory,
      Map<String, String> shapeByCategory) {
    final CustomizeDataInputData inputData =
        new CustomizeDataInputData(columnName, colourByCategory, shapeByCategory);
    customizeDataInteractor.execute(inputData);
  }

  public void loadCategoryOptions() {
    customizeDataInteractor.loadCategoryOptions();
  }

  public void switchToGraphView() {
    customizeDataInteractor.switchToGraphView();
  }
}
