package interface_adapter.movie_details;

import java.util.ArrayList;
import java.util.List;

/** Stores the current movie details state and notifies listeners of changes. */
public class MovieDetailsViewModel {
  public static final String VIEW_NAME = "movie details";

  private MovieDetailsState state = new MovieDetailsState();
  private final List<MovieDetailsViewModelListener> listeners = new ArrayList<>();

  public MovieDetailsState getState() {
    return state;
  }

  public void setState(MovieDetailsState state) {
    this.state = state;
  }

  public void addListener(MovieDetailsViewModelListener listener) {
    listeners.add(listener);
  }

  /** Tells each registered listener to read the current state. */
  public void notifyStateChanged() {
    for (MovieDetailsViewModelListener listener : listeners) {
      listener.stateChanged();
    }
  }
}
