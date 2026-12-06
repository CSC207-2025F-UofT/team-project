package use_case.undo_redo;

import entity.Layer;
import java.util.Objects;

public class ToggleVisibilityCommand implements EditCommand {
    private final Layer layer;

    public ToggleVisibilityCommand(Layer layer) {
        this.layer = Objects.requireNonNull(layer);
    }

    @Override
    public void execute() {
        layer.toggleLayer();
    }

    @Override
    public void undo() {
        layer.toggleLayer();
    }
}