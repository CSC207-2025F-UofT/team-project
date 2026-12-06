package views;

import interface_adapter.ViewManagerModel;
import interface_adapter.book_appointment.BookAppointmentState;
import interface_adapter.book_appointment.BookAppointmentViewModel;
import interface_adapter.view_times.ViewTimesState;
import interface_adapter.view_times.ViewTimesViewModel;
import interface_adapter.view_times.ViewTimesViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;


public class ViewTimesView extends JPanel implements ViewTimesViewModelListener {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH);
    private static final int NOON = 12;
    private static final int COLUMNS = 4;

    private final ViewTimesViewModel viewTimesViewModel;
    private final ViewManagerModel viewManagerModel;
    private final BookAppointmentViewModel bookAppointmentViewModel;

    private final JLabel dateLabel = new JLabel("", SwingConstants.CENTER);
    private final JPanel slotsPanel = new JPanel();

    public ViewTimesView(ViewTimesViewModel viewTimesViewModel, ViewManagerModel viewManagerModel,
                         BookAppointmentViewModel bookAppointmentViewModel) {
        this.viewTimesViewModel = viewTimesViewModel;
        this.viewManagerModel = viewManagerModel;
        this.bookAppointmentViewModel = bookAppointmentViewModel;
        this.viewTimesViewModel.addListener(this);

        final JButton backButton = new JButton("< Back to calendar");
        backButton.addActionListener(e -> {
            viewManagerModel.setState(PatientCalendarView.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });

        dateLabel.setFont(dateLabel.getFont().deriveFont(Font.BOLD, 16f));

        final JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        top.add(backButton, BorderLayout.WEST);
        top.add(dateLabel, BorderLayout.CENTER);

        slotsPanel.setLayout(new BoxLayout(slotsPanel, BoxLayout.Y_AXIS));
        slotsPanel.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        final JScrollPane scrollPane = new JScrollPane(slotsPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        this.setLayout(new BorderLayout());
        this.add(top, BorderLayout.NORTH);
        this.add(scrollPane, BorderLayout.CENTER);

        drawSlots(viewTimesViewModel.getState());
    }

    @Override
    public void stateChanged() {
        final ViewTimesState state = viewTimesViewModel.getState();

        if (state.getErrorMessage() != null) {
            JOptionPane.showMessageDialog(this, state.getErrorMessage());
            state.setErrorMessage(null);
        }

        drawSlots(state);
    }

    private void drawSlots(ViewTimesState state) {
        slotsPanel.removeAll();

        final LocalDate date = state.getDate();
        dateLabel.setText(date == null ? "" : date.format(DATE_FORMAT));

        final LocalDateTime[] times = state.getTimes();
        final boolean addedMorning = addSection("Morning", times, true);
        final boolean addedAfternoon = addSection("Afternoon", times, false);

        if (!addedMorning && !addedAfternoon) {
            final JLabel none = new JLabel("No times available on this day. Please choose another day.");
            none.setAlignmentX(Component.LEFT_ALIGNMENT);
            slotsPanel.add(none);
        }

        slotsPanel.revalidate();
        slotsPanel.repaint();
    }

    private boolean addSection(String heading, LocalDateTime[] times, boolean morning) {
        if (times == null) {
            return false;
        }

        final JPanel grid = new JPanel(new GridLayout(0, COLUMNS, 8, 8));
        for (LocalDateTime time : times) {
            if (time == null || (time.getHour() < NOON) != morning) {
                continue;
            }
            final JButton timeButton = new JButton(time.format(TIME_FORMAT));
            timeButton.addActionListener(e -> selectTime(time));
            grid.add(timeButton);
        }

        if (grid.getComponentCount() == 0) {
            return false;
        }

        final JLabel label = new JLabel(heading);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        grid.setAlignmentX(Component.LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(Integer.MAX_VALUE, grid.getPreferredSize().height));

        slotsPanel.add(label);
        slotsPanel.add(Box.createVerticalStrut(6));
        slotsPanel.add(grid);
        slotsPanel.add(Box.createVerticalStrut(14));
        return true;
    }

    private void selectTime(LocalDateTime time) {
        viewTimesViewModel.getState().setSelectedTime(time);

        final BookAppointmentState bookAppointmentState = bookAppointmentViewModel.getState();
        bookAppointmentState.setSelectedTime(time);
        bookAppointmentState.setErrorMessage(null);
        bookAppointmentViewModel.notifyStateChanged();

        viewManagerModel.setState(BookAppointmentViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();
    }

}