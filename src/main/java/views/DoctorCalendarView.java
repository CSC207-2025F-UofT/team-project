package views;

import interface_adapter.doctor_calendar.CalendarViewModel;

import javax.swing.*;

public class DoctorCalendarView extends JPanel {
    private CalendarViewModel calendarViewModel;

    public DoctorCalendarView(CalendarViewModel calendarViewModel) {
        this.calendarViewModel = calendarViewModel;
    }
}
