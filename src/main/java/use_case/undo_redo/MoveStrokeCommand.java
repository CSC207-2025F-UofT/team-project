package use_case.undo_redo;

import entity.Stroke;
import java.awt.geom.Point2D;
import java.util.List;
import java.util.Objects;

/** Stores exact point snapshots, avoiding rounding drift across undo/redo. */
public final class MoveStrokeCommand implements EditCommand {
    private final Stroke stroke;
    private final List<Point2D.Double> before;
    private final java.util.List<Point2D.Double> after = new java.util.ArrayList<>();
    private boolean applied;
    public MoveStrokeCommand(Stroke stroke, double dx, double dy) {
        this.stroke = Objects.requireNonNull(stroke);
        before = stroke.getPoints();
        for (Point2D.Double p : before) after.add(new Point2D.Double(p.x + dx, p.y + dy));
    }
    public void execute() {
        if (applied) throw new IllegalStateException("Already applied");
        stroke.replacePoints(after);
        applied = true;
    }
    public void undo() {
        if (!applied) throw new IllegalStateException("Not applied");
        stroke.replacePoints(before);
        applied = false;
    }
}
