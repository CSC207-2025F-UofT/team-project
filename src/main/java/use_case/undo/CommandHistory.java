package use_case.undo;

import java.util.ArrayList;

/**
 * Remembers the commands that were run, so the most recent one can be undone.
 */
public class CommandHistory {

    private final ArrayList<Command> boxes = new ArrayList<>();

    /**
     * Runs the command and remembers it.
     */
    public void run(Command box) {
        box.execute();
        boxes.add(box);
    }

    /**
     * Undoes the most recent command.
     * @return false if there was nothing to undo
     */
    public boolean undoLast() {
        if (boxes.isEmpty()) {
            return false;
        }
        int lastIndex = boxes.size() - 1;
        Command box = boxes.remove(lastIndex);
        box.undo();
        return true;
    }
}