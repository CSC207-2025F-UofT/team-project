package view;

import interface_adapter.calendar.CalendarViewModel;

import javax.swing.*;
import java.awt.*;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

import static view.CalendarCellFactory.*;

public class CalendarView2 {
    private final JPanel grid;
    private final CalendarViewModel viewModel;
    private YearMonth month = YearMonth.now();

    public CalendarView2() {
        grid = new JPanel();
        viewModel = new CalendarViewModel();

        grid.setLayout(new GridLayout(0, 7, 2, 2));
        refresh();
    }

    public JPanel getGrid() {
        return grid;
    }

    private void refresh() {
        grid.removeAll();
        populateNavigationBar();
        populateTitle(month);
        populateBody(month);
        grid.revalidate();
        grid.repaint();
    }

    private void shiftMonth(int delta) {
        month = month.plusMonths(delta);
        refresh();
    }

    private void populateNavigationBar() {
        grid.add(makeButton("View", () -> {}));
        grid.add(makeButton("Search", () -> {}));
        grid.add(makeEmpty());
        grid.add(makeEmpty());
        grid.add(makeButton("Import", () -> {}));
        grid.add(makeButton("<", () -> shiftMonth(-1)));
        grid.add(makeButton(">", () -> shiftMonth(1)));
    }
    private void populateTitle(YearMonth month) {
        // meow meow small 3 letter month nom
        grid.add(makeTitle(month.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)));
        // fiwst twee s emptyyy
        for (int i = 0; i < 5 ; i++) {
            grid.add(makeEmpty());
        }
        grid.add(makeTitle(String.valueOf(month.getYear())));
    }

    private void populateBody(YearMonth month) {

        String[] days = { "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};

        for (String day : days) {
            grid.add(makeTitle(day));
        }

        int daysBeforeSunday = month.atDay(1).getDayOfWeek().getValue() % 7;

        for (int i = 0; i < daysBeforeSunday; i++) {
            grid.add(makeEmpty());
        }
        for (int i = 1; i <= month.lengthOfMonth(); i++) {
            String date = month.atDay(i).toString();
            grid.add(makeDate(i,
                    viewModel.eventCount(date),
                    () -> viewModel.addEvent(date),
                    () -> viewModel.removeEvent(date)));
        }
    }    public static void main(String[] args) {
        JFrame frame = new JFrame("Calendar");
        frame.add(new CalendarView2().getGrid(), BorderLayout.CENTER);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }
}