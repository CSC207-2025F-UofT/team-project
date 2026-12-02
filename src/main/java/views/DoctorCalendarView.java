package views;

import interface_adapter.doctor_calendar.CalendarViewModel;
import interface_adapter.doctor_calendar.CalendarViewModelListener;
import interface_adapter.doctor_calendar.DoctorCalendarState;

import javax.swing.*;

public class DoctorCalendarView extends JPanel implements CalendarViewModelListener {
    private final CalendarViewModel calendarViewModel;

    public DoctorCalendarView(CalendarViewModel calendarViewModel) {
        this.calendarViewModel = calendarViewModel;
        this.calendarViewModel.addListener(this);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    }

    public void stateChanged() {
        DoctorCalendarState state = calendarViewModel.getState();
    }

}
