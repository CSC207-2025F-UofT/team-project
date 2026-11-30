package entity;

import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.Supplier;

/** Chronological positions let the home screen replay the same edits as the individual editors. */
public interface EditTimeline {
  long undoOrder();
  long redoOrder();
  long lastEdit();
  void undo();
  void redo();

  static EditTimeline combine(Supplier<Collection<EditTimeline>> sources) {
    return new EditTimeline() {
      private Optional<EditTimeline> latestUndo() {
        return sources.get().stream().filter(t -> t.undoOrder() > 0)
            .max(Comparator.comparingLong(EditTimeline::undoOrder));
      }

      private Optional<EditTimeline> latestRedo() {
        long branch = lastEdit();
        return sources.get().stream().filter(t -> t.redoOrder() > branch)
            .max(Comparator.comparingLong(EditTimeline::redoOrder));
      }

      public long undoOrder() { return latestUndo().map(EditTimeline::undoOrder).orElse(0L); }
      public long redoOrder() { return latestRedo().map(EditTimeline::redoOrder).orElse(0L); }
      public long lastEdit() {
        return sources.get().stream().mapToLong(EditTimeline::lastEdit).max().orElse(0);
      }
      public void undo() { latestUndo().ifPresent(EditTimeline::undo); }
      public void redo() { latestRedo().ifPresent(EditTimeline::redo); }
    };
  }
}
