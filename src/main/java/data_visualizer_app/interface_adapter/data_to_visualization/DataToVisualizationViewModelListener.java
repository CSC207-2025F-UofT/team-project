package data_visualizer_app.interface_adapter.data_to_visualization;

/** Something that is told when the graph state changes, such as the view. */
public interface DataToVisualizationViewModelListener {
  /** Called after the state has changed. */
  void stateChanged();
}
