package views;

import interface_adapter.patient_calendar.PatientCalendarViewModel;
import interface_adapter.patient_calendar.PatientCalendarViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;

public class PatientCalendarView implements PatientCalendarViewModelListener {
    private static final String[] WEEK_DAYS = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    private final PatientCalendarViewModel patientCalendarViewModel;

    private final JComboBox<YearMonth> monthBox = new JComboBox<>();
    private final JPanel calendarPanel = new JPanel(new GridLayout(0, 7));
    private boolean updatingMonthBox = false;


    public PatientCalendarView(PatientCalendarViewModel patientCalendarViewModel) {
        this.patientCalendarViewModel = patientCalendarViewModel;
        this.patientCalendarViewModel.addListener(this);

        final YearMonth now = YearMonth.now();
        for (int i = -12; i <= 12; i++) {
            monthBox.addItem(now.plusMonths(i));
        }

    }

    @Override
    public void stateChanged() {

    }
}
