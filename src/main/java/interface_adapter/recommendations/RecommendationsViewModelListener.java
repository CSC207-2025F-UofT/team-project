package interface_adapter.recommendations;

/** Something that redraws when the recommendations state changes. */
public interface RecommendationsViewModelListener {

  /** Called after the recommendations state changes. */
  void stateChanged();
}
