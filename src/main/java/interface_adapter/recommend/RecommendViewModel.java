package interface_adapter.recommend;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Shared by the questionnaire view and the recommendation view.
 * Both register as listeners and re-render when the state changes.
 */
public class RecommendViewModel {

  // View names, used by the ViewManager to switch screens
  public static final String QUESTIONNAIRE_VIEW = "questionnaire";
  public static final String RECOMMENDATION_VIEW = "recommendation";

  public static final String STATE_PROPERTY = "state";

  private RecommendState state = new RecommendState();
  private final PropertyChangeSupport support = new PropertyChangeSupport(this);

  public RecommendState getState() {
    return state;
  }

  public void setState(RecommendState state) {
    this.state = state;
  }

  /** Notifies listeners that the recommendation state changed. */
  public void firePropertyChanged() {
    support.firePropertyChange(STATE_PROPERTY, null, state);
  }

  /** Registers a listener that is told whenever the recommendation state changes. */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}