package interface_adapter.patient_calendar;

import java.util.ArrayList;
import java.util.List;

public class PatientCalendarViewModel {
    public static final String VIEW_NAME = "patient calendar";

    private final List<PatientCalendarViewModelListener> listeners = new ArrayList<>();

    private PatientCalendarState state = new PatientCalendarState();

    public PatientCalendarState getState() {
        return state;
    }

    public void setState(PatientCalendarState state) {
        this.state = state;
    }

    public void addListener(PatientCalendarViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (PatientCalendarViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
