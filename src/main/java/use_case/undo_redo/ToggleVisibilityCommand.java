package use_case.undo_redo;
import entity.Layer;
import java.util.Objects;
public final class ToggleVisibilityCommand implements EditCommand {
    private final Layer layer;
    private boolean applied;
    public ToggleVisibilityCommand(Layer layer) { this.layer = Objects.requireNonNull(layer); }
    public void execute() {
        if (applied) throw new IllegalStateException("Already applied");
        layer.toggleLayer(); applied = true;
    }
    public void undo() {
        if (!applied) throw new IllegalStateException("Not applied");
        layer.toggleLayer(); applied = false;
    }
}
