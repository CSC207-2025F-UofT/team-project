package view;

import java.util.ArrayList;
import java.util.List;

//solves problem of editing fields courses and programs for tutors!!!
public class ItemList extends ArrayList<String> {

    public Memento createMemento() {
        return new Memento(this);
    }

    public void restore(Memento memento) {
        clear();
        addAll(memento.items);
    }

    public static class Memento {
        private final List<String> items;

        private Memento(List<String> items) {
            this.items = new ArrayList<>(items);
        }
    }
}