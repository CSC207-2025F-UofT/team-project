package views;

import interface_adapter.view_times.ViewTimesController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * A plain date picker for patients. It holds no appointment data: it draws the
 * selected month, and when the patient clicks a day it passes that date to the
 * controller, which loads the times and switches to the view that shows them.
 */
public class PatientCalendarView extends JPanel {
    public static final String VIEW_NAME = "patient calendar";
    private static final String TITLE = "Choose a Date";
    private static final String[] WEEK_DAYS = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
    private static final int MONTHS_AHEAD = 12;

    private static final Color TODAY_BORDER_COLOR = new Color(0x1A73E8);
    private static final Color HOVER_COLOR = new Color(0xE8F0FE);

    private ViewTimesController viewTimesController;

    private final JComboBox<YearMonth> monthBox = new JComboBox<>();
    private final JPanel calendarPanel = new JPanel(new GridLayout(0, 7));

    public PatientCalendarView() {
        // Patients book forward, so offer this month and the next twelve
        final YearMonth now = YearMonth.now();
        for (int i = 0; i <= MONTHS_AHEAD; i++) {
            monthBox.addItem(now.plusMonths(i));
        }
        monthBox.setSelectedItem(now);

        // Changing the month is purely a UI change: just redraw, no use case needed
        monthBox.addActionListener(e -> drawCalendar((YearMonth) monthBox.getSelectedItem()));

        final JLabel title = new JLabel(TITLE, SwingConstants.CENTER);
        final JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.CENTER);
        top.add(monthBox, BorderLayout.EAST);

        this.setLayout(new BorderLayout());
        this.add(top, BorderLayout.NORTH);
        this.add(calendarPanel, BorderLayout.CENTER);

        drawCalendar(now);
    }

    private void drawCalendar(YearMonth month) {
        calendarPanel.removeAll();

        for (String day : WEEK_DAYS) {
            calendarPanel.add(new JLabel(day, SwingConstants.CENTER));
        }

        final int blanks = month.atDay(1).getDayOfWeek().getValue() % 7;
        for (int i = 0; i < blanks; i++) {
            calendarPanel.add(new JPanel());
        }

        final LocalDate today = LocalDate.now();

        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            final LocalDate date = month.atDay(day);
            final boolean isPast = date.isBefore(today);

            final JPanel cell = new JPanel();
            cell.setLayout(new BoxLayout(cell, BoxLayout.Y_AXIS));

            final JLabel dayLabel = new JLabel(String.valueOf(day));
            cell.add(dayLabel);

            if (date.equals(today)) {
                cell.setBorder(BorderFactory.createLineBorder(TODAY_BORDER_COLOR, 2));
            } else {
                cell.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            }

            if (isPast) {
                // Past days can't be booked: grey them out and leave them unclickable
                dayLabel.setEnabled(false);
            } else {
                final Color normal = cell.getBackground();
                cell.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                cell.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        selectDate(date);
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        cell.setBackground(HOVER_COLOR);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        cell.setBackground(normal);
                    }
                });
            }

            calendarPanel.add(cell);
        }

        calendarPanel.revalidate();
        calendarPanel.repaint();
    }

    private void selectDate(LocalDate date) {
        if (viewTimesController != null) {
            viewTimesController.execute(date);
        }
    }

    public String getViewName() {
        return VIEW_NAME;
    }

    public void setViewTimesController(ViewTimesController viewTimesController) {
        this.viewTimesController = viewTimesController;
    }
}