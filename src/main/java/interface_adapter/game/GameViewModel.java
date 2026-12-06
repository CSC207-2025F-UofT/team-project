package interface_adapter.game;

import interface_adapter.welcomeMenu.WelcomeViewModelListener;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

/**
 * View model for the Game View
 */
public class GameViewModel {
    private GameState state = new GameState();
    private final PropertyChangeSupport support;
    //private final List<WelcomeViewModelListener> listeners = new ArrayList<>();
    public static final String VIEW_NAME = "game";

    public GameViewModel() {
        this.support = new PropertyChangeSupport(this);
    }

    public GameState getState() {
        return this.state;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void firePropertyChanged() {
        support.firePropertyChange("state", null, this);
    }

//    public void notifyStateChanged() {
//        for (WelcomeViewModelListener listener : listeners) {
//            listener.stateChanged();
//        }
//    }
}
