package views;

import interface_adapter.ViewManagerModel;
import interface_adapter.book_appointment.BookAppointmentViewModel;
import interface_adapter.book_appointment.BookAppointmentState;
import interface_adapter.book_appointment.BookAppointmentController;
import interface_adapter.book_appointment.BookAppointmentViewModelListener;
import interface_adapter.view_times.ViewTimesViewModel;


import javax.swing.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class BookAppointmentView extends JPanel implements BookAppointmentViewModelListener {
    private static final DateTimeFormatter SELECTED_TIME_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a", Locale.ENGLISH);

    private final BookAppointmentViewModel bookAppointmentViewModel;
    private final ViewManagerModel viewManagerModel;

    private final JLabel selectedTimeLabel = new JLabel();
    private final JLabel errorField = new JLabel();

    private final JTextField nameField = new JTextField(15);
    private final JTextField emailField = new JTextField(15);
    private final JTextField reasonField = new JTextField(15);
    private final JTextField phoneNumberField = new JTextField(15);

    private final JButton bookAppointment = new JButton("Book Appointment");
    private final JButton backButton = new JButton("< Back to times");

    private BookAppointmentController bookAppointmentController = null;



    public BookAppointmentView(BookAppointmentViewModel bookAppointmentViewModel,
                               ViewManagerModel viewManagerModel) {
        this.bookAppointmentViewModel = bookAppointmentViewModel;
        this.viewManagerModel = viewManagerModel;
        this.bookAppointmentViewModel.addListener(this);

        final JPanel namePanel = createFieldPanel("Full Name", nameField);
        final JPanel emailPanel = createFieldPanel("Email", emailField);
        final JPanel reasonPanel = createFieldPanel("Reason", reasonField);
        final JPanel phoneNumberPanel = createFieldPanel("Phone Number", phoneNumberField);

        final JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.add(backButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(bookAppointment);
        buttonPanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        selectedTimeLabel.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        errorField.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(Box.createVerticalStrut(40));
        this.add(selectedTimeLabel);
        this.add(Box.createVerticalStrut(20));
        this.add(namePanel);
        this.add(Box.createVerticalStrut(10));
        this.add(emailPanel);
        this.add(Box.createVerticalStrut(10));
        this.add(reasonPanel);
        this.add(Box.createVerticalStrut(10));
        this.add(phoneNumberPanel);
        this.add(Box.createVerticalStrut(10));
        this.add(errorField);
        this.add(Box.createVerticalStrut(20));
        this.add(buttonPanel);

        bookAppointment.addActionListener(e -> {
            final BookAppointmentState state = bookAppointmentViewModel.getState();

            state.setName(nameField.getText());
            state.setEmail(emailField.getText());
            state.setReason(reasonField.getText());
            state.setPhoneNumber(phoneNumberField.getText());

            bookAppointmentViewModel.setState(state);

            bookAppointmentController.execute(state.getName(), state.getEmail(), state.getReason(),
                    state.getPhoneNumber(), state.getSelectedTime());
        });

        backButton.addActionListener(e -> {
            viewManagerModel.setState(ViewTimesViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });

        stateChanged();
    }

    private static JPanel createFieldPanel(String label, JTextField field) {
        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel(label));
        panel.add(field);
        panel.setMaximumSize(panel.getPreferredSize());
        panel.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        return panel;
    }

    public void setBookAppointmentController(BookAppointmentController bookAppointmentController) {
        this.bookAppointmentController = bookAppointmentController;
    }

    @Override
    public void stateChanged() {
        final BookAppointmentState state = bookAppointmentViewModel.getState();

        final LocalDateTime selectedTime = state.getSelectedTime();
        selectedTimeLabel.setText(selectedTime == null ? ""
                : "Booking for " + selectedTime.format(SELECTED_TIME_FORMAT));
        errorField.setText(state.getErrorMessage());

        if (state.getSuccessMessage() != null) {
            JOptionPane.showMessageDialog(this, state.getSuccessMessage());
            state.setSuccessMessage(null);
            nameField.setText("");
            emailField.setText("");
            reasonField.setText("");
            phoneNumberField.setText("");
        }
    }
}
