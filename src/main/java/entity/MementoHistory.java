package entity;

import java.util.ArrayDeque;
import java.util.Deque;

/** Keeps the most recent 100 immutable snapshots for one working copy. */
final class MementoHistory<T> {
  private final Deque<T> past = new ArrayDeque<>();
  private final Deque<T> future = new ArrayDeque<>();

  void record(T before) {
    if (past.size() == 100) { past.removeLast(); }
    past.push(before);
    future.clear();
  }

  boolean canUndo() { return !past.isEmpty(); }
  boolean canRedo() { return !future.isEmpty(); }

  T undo(T current) {
    future.push(current);
    return past.pop();
  }

  T redo(T current) {
    past.push(current);
    return future.pop();
  }
}
