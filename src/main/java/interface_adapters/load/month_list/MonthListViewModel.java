package interface_adapters.load.month_list;

import java.util.ArrayList;

public class MonthListViewModel {
    private final ArrayList<MonthListViewModelListener> listeners = new ArrayList<>();

    private MonthListState state = new MonthListState();

    public void addListener(MonthListViewModelListener listener) {
        listeners.add(listener);
    }

    public MonthListState getState() {
        return this.state;
    }

    public void setState(MonthListState state) {
        this.state = state;
    }

    public void notifyStateChanged() {
        for (MonthListViewModelListener listener : listeners) {
            listener.monthListChanged();
        }
    }
}
