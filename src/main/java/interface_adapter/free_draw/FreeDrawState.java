package interface_adapter.free_draw;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The state for the Free Draw View Model.
 */
public class FreeDrawState {
    // What the user has currently chosen in the toolbar
    private String activeLayerId;
    private String currentColour = "#000000";
    private double currentWidth = 3.0;

    // Every stroke that has been drawn
    private final List<DrawnStroke> drawnStrokes = new ArrayList<>();

    // The names of the layers on the canvas, for the Layers list
    private List<String> layerNames = new ArrayList<>();

    private boolean hasUnsavedChanges;
    private String error;

    public String getActiveLayerId() {
        return activeLayerId;
    }

    public void setActiveLayerId(String activeLayerId) {
        this.activeLayerId = activeLayerId;
    }

    public String getCurrentColour() {
        return currentColour;
    }

    public void setCurrentColour(String currentColour) {
        this.currentColour = currentColour;
    }

    public double getCurrentWidth() {
        return currentWidth;
    }

    public void setCurrentWidth(double currentWidth) {
        this.currentWidth = currentWidth;
    }

    public List<String> getLayerNames() {
        return Collections.unmodifiableList(layerNames);
    }

    public void setLayerNames(List<String> layerNames) {
        this.layerNames = new ArrayList<>(layerNames);
    }

    public void clearDrawnStrokes() { drawnStrokes.clear(); }

    public List<DrawnStroke> getDrawnStrokes() {
        return Collections.unmodifiableList(drawnStrokes);
    }

    public void addDrawnStroke(String layerId, String strokeId, String colour, double width,
                               List<Point2D.Double> points) {
        drawnStrokes.removeIf(stroke -> stroke.getStrokeId().equals(strokeId));
        drawnStrokes.add(new DrawnStroke(layerId, strokeId, colour, width, points));
    }

    // Replaces the points of the stroke with the given id (used after a stroke is moved)
    public void moveDrawnStroke(String strokeId, List<Point2D.Double> newPoints) {
        for (int i = 0; i < drawnStrokes.size(); i++) {
            final DrawnStroke old = drawnStrokes.get(i);
            if (old.getStrokeId().equals(strokeId)) {
                drawnStrokes.set(i, new DrawnStroke(old.getLayerId(), strokeId, old.getColour(),
                        old.getWidth(), newPoints));
                return;
            }
        }
    }

    public boolean hasUnsavedChanges() {
        return hasUnsavedChanges;
    }

    public void setHasUnsavedChanges(boolean hasUnsavedChanges) {
        this.hasUnsavedChanges = hasUnsavedChanges;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    /**
     * The display data for one stroke
     */
    public static class DrawnStroke {
        private final String layerId;
        private final String strokeId;
        private final String colour;
        private final double width;
        private final List<Point2D.Double> points;

        public DrawnStroke(String layerId, String strokeId, String colour, double width,
                           List<Point2D.Double> points) {
            this.layerId = layerId;
            this.strokeId = strokeId;
            this.colour = colour;
            this.width = width;
            this.points = new ArrayList<>(points);
        }

        public String getLayerId() { return layerId; }

        public String getStrokeId() { return strokeId; }

        public String getColour() {
            return colour;
        }

        public double getWidth() {
            return width;
        }

        public List<Point2D.Double> getPoints() {
            return Collections.unmodifiableList(points);
        }

        // Whether (x, y) is on this stroke's line
        public boolean isNear(double x, double y) {
            final double reach = width / 2 + 5;
            if (points.size() == 1) {
                return points.get(0).distance(x, y) <= reach;
            }
            for (int i = 1; i < points.size(); i++) {
                final Point2D.Double a = points.get(i - 1);
                final Point2D.Double b = points.get(i);
                if (Line2D.ptSegDist(a.x, a.y, b.x, b.y, x, y) <= reach) {
                    return true;
                }
            }
            return false;
        }
    }
}
