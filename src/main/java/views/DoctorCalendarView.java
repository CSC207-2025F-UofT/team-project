package views;

import interface_adapter.doctor_calendar.CalendarViewModel;
import interface_adapter.doctor_calendar.CalendarViewModelListener;
import interface_adapter.doctor_calendar.DoctorCalendarState;
import interface_adapter.doctor_calendar.ViewDoctorCalendarController;
import interface_adapter.logout.LogoutController;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class DoctorCalendarView extends JPanel implements CalendarViewModelListener {
    private static final String[] WEEK_DAYS = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

    private final CalendarViewModel calendarViewModel;

    private ViewDoctorCalendarController viewDoctorCalendarController;
    private LogoutController logoutController;

    private final JComboBox<YearMonth> monthBox = new JComboBox<>();
    private final JPanel calendarPanel = new JPanel(new GridLayout(0, 7));

    private boolean updatingMonthBox = false;

    public DoctorCalendarView(CalendarViewModel calendarViewModel) {
        this.calendarViewModel = calendarViewModel;
        this.calendarViewModel.addListener(this);

        final YearMonth now = YearMonth.now();
        for (int i = -12; i <= 12; i++) {
            monthBox.addItem(now.plusMonths(i));
        }
        monthBox.setSelectedItem(now);

        monthBox.addActionListener(e -> {
            if (!updatingMonthBox && viewDoctorCalendarController != null) {
                final YearMonth selected = (YearMonth) monthBox.getSelectedItem();
                final String username = calendarViewModel.getState().getUsername();
                viewDoctorCalendarController.execute(username, selected);
            }
        });

        final JButton logoutButton = new JButton("Log Out");
        logoutButton.addActionListener(e -> {
            if (logoutController != null) {
                logoutController.execute();
            }
        });

        final JLabel title = new JLabel(CalendarViewModel.TITLE_LABEL, SwingConstants.CENTER);
        final JPanel top = new JPanel(new BorderLayout());
        top.add(logoutButton, BorderLayout.WEST);
        top.add(title, BorderLayout.CENTER);
        top.add(monthBox, BorderLayout.EAST);

        this.setLayout(new BorderLayout());
        this.add(top, BorderLayout.NORTH);
        this.add(calendarPanel, BorderLayout.CENTER);

        drawCalendar(calendarViewModel.getState());

        this.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                final DoctorCalendarState state = calendarViewModel.getState();
                if (viewDoctorCalendarController != null && state.getUsername() != null) {
                    viewDoctorCalendarController.execute(state.getUsername(), state.getCurrentMonth());
                }
            }
        });
    }

    public void stateChanged() {
        DoctorCalendarState state = calendarViewModel.getState();

        if (state.getUserError() != null) {
            JOptionPane.showMessageDialog(this, state.getUserError());
            state.setUserError(null);
            return;
        }

        updatingMonthBox = true;
        final YearMonth month = state.getCurrentMonth();
        if (((DefaultComboBoxModel<YearMonth>) monthBox.getModel()).getIndexOf(month) == -1) {
            monthBox.addItem(month);
        }
        monthBox.setSelectedItem(month);
        updatingMonthBox = false;

        drawCalendar(state);
    }

    private void drawCalendar(DoctorCalendarState state) {
        calendarPanel.removeAll();

        for (String day : WEEK_DAYS) {
            calendarPanel.add(new JLabel(day, SwingConstants.CENTER));
        }

        final YearMonth month = state.getCurrentMonth();

        final int blanks = month.atDay(1).getDayOfWeek().getValue() % 7;
        for (int i = 0; i < blanks; i++) {
            calendarPanel.add(new JPanel());
        }

        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            final LocalDate date = month.atDay(day);

            final JPanel cell = new JPanel();
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));
            cell.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            cell.add(new JLabel(String.valueOf(day)));

            final List<String[]> appointments = state.getAppointmentMap().get(date);
            if (appointments != null) {
                for (String[] info : appointments) {
                    final JButton button = new JButton(info[0]);
                    button.addActionListener(e -> showDetail(info));
                    cell.add(button);
                }
            }

            calendarPanel.add(cell);
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private void showDetail(String[] info) {
        JOptionPane.showMessageDialog(this, info[0] + "\n\n" + info[1],
                CalendarViewModel.APPOINTMENT_TITLE_LABEL, JOptionPane.INFORMATION_MESSAGE);
    }

    public void setViewDoctorCalendarController(ViewDoctorCalendarController viewDoctorCalendarController) {
        this.viewDoctorCalendarController = viewDoctorCalendarController;
    }

    public void setLogoutController(LogoutController logoutController) {
        this.logoutController = logoutController;
    }
}
