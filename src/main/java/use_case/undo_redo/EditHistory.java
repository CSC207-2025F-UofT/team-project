package use_case.undo_redo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public class EditHistory {
    private final Deque<EditCommand> undoStack = new ArrayDeque<>();
    private final Deque<EditCommand> redoStack = new ArrayDeque<>();
    private final List<Runnable> listeners = new ArrayList<>();

    public void addListener(Runnable listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    private void notifyListeners() {
        for (Runnable listener : new ArrayList<>(listeners)) {
            listener.run();
        }
    }

    public void execute(EditCommand command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        notifyListeners();
    }

    public boolean undo() {
        if (!canUndo()) {
            return false;
        }

        EditCommand command = undoStack.peek();
        command.undo();
        undoStack.pop();
        redoStack.push(command);
        notifyListeners();
        return true;
    }

    public boolean redo() {
        if (!canRedo()) {
            return false;
        }

        EditCommand command = redoStack.peek();
        command.execute();
        redoStack.pop();
        undoStack.push(command);
        notifyListeners();
        return true;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
        notifyListeners();
    }
}