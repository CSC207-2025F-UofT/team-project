package interface_adapter.doctor_calendar;

import java.util.ArrayList;
import java.util.List;

public class CalendarViewModel {
    public static final String TITLE_LABEL = "Calendar";
    public static final String APPOINTMENT_TITLE_LABEL = "Appointment Detail";

    private final List<CalendarViewModelListener> listeners = new ArrayList<>();

    public static final String VIEW_NAME = "Calendar View";

    private DoctorCalendarState state = new DoctorCalendarState();

    public DoctorCalendarState getState() {
        return this.state;
    }

    public void setState(DoctorCalendarState state) {
        this.state = state;
    }

    public void addListener(CalendarViewModelListener listener) {
        listeners.add(listener);
    }

    public void notifyStateChanged() {
        for (CalendarViewModelListener listener : listeners) {
            listener.stateChanged();
        }
    }
}
