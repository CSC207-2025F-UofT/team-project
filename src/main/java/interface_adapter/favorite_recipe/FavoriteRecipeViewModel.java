package interface_adapter.favorite_recipe;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class FavoriteRecipeViewModel {

    private FavoriteRecipeState state =
            new FavoriteRecipeState();

    private final PropertyChangeSupport support =
            new PropertyChangeSupport(this);

    public FavoriteRecipeState getState() {
        return state;
    }

    public void setState(FavoriteRecipeState state) {
        this.state = state;
    }

    public void firePropertyChanged() {
        support.firePropertyChange("state", null, state);
    }

    public void addPropertyChangeListener(
            PropertyChangeListener listener) {

        support.addPropertyChangeListener(listener);
    }

    public void removePropertyChangeListener(
            PropertyChangeListener listener) {

        support.removePropertyChangeListener(listener);
    }
}

