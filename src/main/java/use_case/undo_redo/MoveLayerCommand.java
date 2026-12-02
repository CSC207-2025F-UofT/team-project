package use_case.undo_redo;

import java.util.Objects;

import entity.Layer;

/**
 * Moves a layer and restores its previous position on undo.
 */
public class MoveLayerCommand implements EditCommand {
    private final Layer layer;
    private final int newX;
    private final int newY;

    private int oldX;
    private int oldY;
    private boolean initialized;
    private boolean applied;

    public MoveLayerCommand(Layer layer, int newX, int newY) {
        this.layer = Objects.requireNonNull(
                layer, "Layer cannot be null.");
        this.newX = newX;
        this.newY = newY;
    }

    @Override
    public void execute() {
        if (applied) {
            throw new IllegalStateException(
                    "Command has already been executed.");
        }

        if (!initialized) {
            oldX = layer.getX();
            oldY = layer.getY();
            initialized = true;
        }

        layer.setPosition(newX, newY);
        applied = true;
    }

    @Override
    public void undo() {
        if (!applied) {
            throw new IllegalStateException(
                    "Command has not been executed.");
        }

        layer.setPosition(oldX, oldY);
        applied = false;
    }
}