package data_visualizer_app.interface_adapter.data_to_visualization;

import java.util.ArrayList;
import java.util.List;

/** Holds the graph view's state and tells the view when it changes. */
public class DataToVisualizationViewModel {
  public static final String VIEW_NAME = "data to visualization";

  private final List<DataToVisualizationViewModelListener> listeners = new ArrayList<>();
  private DataToVisualizationState state = new DataToVisualizationState();

  public DataToVisualizationState getState() {
    return state;
  }

  public void setState(DataToVisualizationState state) {
    this.state = state;
  }

  public void addListener(DataToVisualizationViewModelListener listener) {
    listeners.add(listener);
  }

  /** Tells every listener that the state changed. */
  public void notifyStateChanged() {
    for (DataToVisualizationViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
