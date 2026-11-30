package use_case.edit_study_set;

/** Undo and redo operations scoped to a working set or a user's collection. */
public interface LocalHistory {
  boolean canUndo(String scope);
  boolean canRedo(String scope);
  void undo(String scope);
  void redo(String scope);
}
