package interface_adapter.dashboard;

import interface_adapter.login.LoginViewModelListener;

import java.util.ArrayList;
import java.util.List;

public class DashboardViewModel {

    private final List<DashboardViewModelListener> listeners = new ArrayList<>();

    private DashboardState state = new DashboardState();

    public static final String VIEW_NAME = "dashboard";
    public static final String DASHBOARD_TITLE = "Dashboard";

    public DashboardState getState(){
        return this.state;
    }

    public void setState(DashboardState state){
        this.state = state;
    }

    public void addListener(DashboardViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (DashboardViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
