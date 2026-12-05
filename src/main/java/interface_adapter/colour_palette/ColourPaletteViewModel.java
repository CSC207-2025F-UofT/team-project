package interface_adapter.colour_palette;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for generating and saving the colour palette.
 */
public class ColourPaletteViewModel {

    private final List<ColourPaletteViewModelListener> listeners = new ArrayList<>();

    private ColourPaletteState state = new ColourPaletteState();

    public ColourPaletteState getState() {
        return this.state;
    }

    public void setState(ColourPaletteState state) {
        this.state = state;
    }

    public void addListener(ColourPaletteViewModelListener listener) {
        listeners.add(listener);
    }

    public void removeListener(ColourPaletteViewModelListener listener) {
        listeners.remove(listener);
    }

    public void notifyStateChanged() {
        for (ColourPaletteViewModelListener listener : new ArrayList<>(listeners)) {
            listener.stateChanged();
        }
    }
}
