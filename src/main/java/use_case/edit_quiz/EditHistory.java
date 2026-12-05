package use_case.edit_quiz;

import entity.Quiz;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Earlier states of the draft, newest on top.
 */
public class EditHistory {
    private final Deque<Quiz> snapshots = new ArrayDeque<>();

    public void push(Quiz snapshot) {
        snapshots.push(snapshot);
    }

    /**
     * Returns the most recent state and forgets it.
     *
     * @throws java.util.NoSuchElementException if there is nothing to undo
     */
    public Quiz pop() {
        return snapshots.pop();
    }

    public boolean canUndo() {
        return !snapshots.isEmpty();
    }

    public void clear() {
        snapshots.clear();
    }
}
