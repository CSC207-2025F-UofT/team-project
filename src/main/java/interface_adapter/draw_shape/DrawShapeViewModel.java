package interface_adapter.draw_shape;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for drawing and moving shapes on the canvas.
 */
public class DrawShapeViewModel {

    private final List<DrawShapeViewModelListener> listeners = new ArrayList<>();

    private DrawShapeState state = new DrawShapeState();

    public DrawShapeState getState() {
        return this.state;
    }

    public void setState(DrawShapeState state) {
        this.state = state;
    }

    public void addListener(DrawShapeViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (DrawShapeViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
