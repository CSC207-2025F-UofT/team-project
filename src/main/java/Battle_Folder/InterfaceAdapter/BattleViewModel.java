package Battle_Folder.InterfaceAdapter;

import java.util.ArrayList;
import java.util.List;

/** Subject: holds what the view needs to draw, and notifies observers when it changes. */
public class BattleViewModel {

    public static String VIEW_NAME = "battle";

    public static class CardState {
        public final String name;
        public final String detail; // cost in hand, charges on the board
        public final String hp;
        public final String atk;
        public final boolean ready;

        public CardState(String name, String detail, String hp, String atk, boolean ready) {
            this.name = name;
            this.detail = detail;
            this.hp = hp;
            this.atk = atk;
            this.ready = ready;
        }
    }

    public static class State {
        public final String[] layout;
        public final CardState[][] cards; // null where there is no card
        public final String blueMana;
        public final String redMana;

        public State(String[] layout, CardState[][] cards, String blueMana, String redMana) {
            this.layout = layout;
            this.cards = cards;
            this.blueMana = blueMana;
            this.redMana = redMana;
        }
    }

    private final List<BattleObserver> observers = new ArrayList<>();
    private State state;

    public State getState() {
        return state;
    }

    public void setState(State newState) {
        state = newState;
        for (BattleObserver observer : observers) {
            observer.onStateChanged(state);
        }
    }

    public void addObserver(BattleObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(BattleObserver observer) {
        observers.remove(observer);
    }
}