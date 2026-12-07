package interface_adapter.trip_memories;

import use_case.trip_memories.ViewTripMemoriesOutputData;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;


public class ViewTripMemoriesViewModel {
  private final PropertyChangeSupport support =
      new PropertyChangeSupport(this);

  private ViewTripMemoriesOutputData data;
  private String error = "";

  public ViewTripMemoriesOutputData getData() {
    return data;
  }

  public String getError() {
    return error;
  }

  public void setData(ViewTripMemoriesOutputData data) {
    this.data = data;
    this.error = "";
    support.firePropertyChange("memories", null, this);
  }

  public void setError(String error) {
    this.data = null;
    this.error = error;
    support.firePropertyChange("memories", null, this);
  }

  public void clear() {
    this.data = null;
    this.error = "";
    support.firePropertyChange("memories", null, this);
  }

  public void addPropertyChangeListener(
      PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}
