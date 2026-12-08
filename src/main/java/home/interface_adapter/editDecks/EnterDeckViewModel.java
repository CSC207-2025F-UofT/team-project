
package home.interface_adapter.editDecks;

import java.util.ArrayList;
import java.util.List;

/**
 * Subject: holds what the deck screen needs to draw,
 * and notifies observers when it changes.
 */
public class EnterDeckViewModel {

    public static String VIEW_NAME = "edit deck";

    /** One card as text, ready to draw. */
    public static class CardState {

        public final String quickName;
        public final String name;
        public final String stats;
        public final String cost;
        public final String description;

        public CardState(
                String quickName,
                String name,
                String stats,
                String cost,
                String description) {

            this.quickName = quickName;
            this.name = name;
            this.stats = stats;
            this.cost = cost;
            this.description = description;
        }
    }

    public static class State {

        public final String[] layout;
        public final CardState[][] slots;
        public final CardState[] monsters;
        public final CardState[] spells;
        public final String message;

        public State(
                String[] layout,
                CardState[][] slots,
                CardState[] monsters,
                CardState[] spells,
                String message) {

            this.layout = layout;
            this.slots = slots;
            this.monsters = monsters;
            this.spells = spells;
            this.message = message;
        }
    }

    public interface Observer {
        void onStateChanged(State state);
    }

    private final List<Observer> observers = new ArrayList<>();

    private State state;

    public State getState() {
        return state;
    }

    public void setState(State newState) {
        state = newState;

        for (Observer observer : observers) {
            observer.onStateChanged(state);
        }
    }

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }
}
