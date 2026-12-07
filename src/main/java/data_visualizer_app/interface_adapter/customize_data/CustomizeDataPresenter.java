package data_visualizer_app.interface_adapter.customize_data;

import data_visualizer_app.interface_adapter.ViewManagerModel;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationState;
import data_visualizer_app.interface_adapter.data_to_visualization.DataToVisualizationViewModel;
import data_visualizer_app.use_case.customize_data.CategoryOptionsOutputData;
import data_visualizer_app.use_case.customize_data.CustomizeDataOutputBoundary;
import data_visualizer_app.use_case.customize_data.CustomizeDataOutputData;

/**
 * Puts the use case result into the view model so the view can show it. After the styles are
 * applied, it returns to the graph and tells it which column to colour by.
 */
public class CustomizeDataPresenter implements CustomizeDataOutputBoundary {
  private final CustomizeDataViewModel customizeDataViewModel;
  private final DataToVisualizationViewModel dataToVisualizationViewModel;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates the presenter.
   *
   * @param customizeDataViewModel the view model of the customize screen
   * @param dataToVisualizationViewModel the view model of the graph screen
   * @param viewManagerModel switches between screens
   */
  public CustomizeDataPresenter(
      CustomizeDataViewModel customizeDataViewModel,
      DataToVisualizationViewModel dataToVisualizationViewModel,
      ViewManagerModel viewManagerModel) {
    this.customizeDataViewModel = customizeDataViewModel;
    this.dataToVisualizationViewModel = dataToVisualizationViewModel;
    this.viewManagerModel = viewManagerModel;
  }

  @Override
  public void prepareSuccessView(CustomizeDataOutputData outputData) {
    final CustomizeDataState state = new CustomizeDataState();
    state.setColumnName(outputData.getColumnName());
    state.setColourByCategory(outputData.getColourByCategory());
    state.setShapeByCategory(outputData.getShapeByCategory());
    state.setCategoryOptions(customizeDataViewModel.getState().getCategoryOptions());
    state.setStatusMessage(
        "Applied styles to "
            + outputData.getColourByCategory().size()
            + " categories in column \""
            + outputData.getColumnName()
            + "\".");
    state.setErrorMessage(null);

    customizeDataViewModel.setState(state);
    customizeDataViewModel.notifyStateChanged();

    // Colour the graph by the column the user just customized, then show the graph.
    final DataToVisualizationState graphState = dataToVisualizationViewModel.getState();
    graphState.setCategoryColumn(outputData.getColumnName());
    dataToVisualizationViewModel.setState(graphState);
    prepareSwitchToGraphView();
  }

  @Override
  public void prepareFailView(String errorMessage) {
    final CustomizeDataState state = customizeDataViewModel.getState();
    state.setErrorMessage(errorMessage);

    customizeDataViewModel.setState(state);
    customizeDataViewModel.notifyStateChanged();
  }

  @Override
  public void prepareCategoryOptionsView(CategoryOptionsOutputData outputData) {
    final CustomizeDataState state = customizeDataViewModel.getState();
    state.setCategoryOptions(outputData.getValuesByColumn());
    state.setStatusMessage("");
    state.setErrorMessage(null);

    customizeDataViewModel.setState(state);
    customizeDataViewModel.notifyStateChanged();
  }

  @Override
  public void prepareSwitchToGraphView() {
    viewManagerModel.setState(DataToVisualizationViewModel.VIEW_NAME);
    viewManagerModel.notifyViewChanged();
  }
}
