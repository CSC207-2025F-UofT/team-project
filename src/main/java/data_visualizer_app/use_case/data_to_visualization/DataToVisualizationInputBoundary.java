package data_visualizer_app.use_case.data_to_visualization;

/** What the controller can ask the data to visualization use case to do. */
public interface DataToVisualizationInputBoundary {

  void execute(DataToVisualizationInputData inputData);

  void switchToCustomizeView();

  void switchToFilterView();
}
