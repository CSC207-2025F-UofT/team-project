package use_case.card_history;

/** Operations on the local history of a single study set. */
public interface CardHistory {
  boolean canUndo(String setId);
  boolean canRedo(String setId);
  void undo(String setId);
  void redo(String setId);
}
