package views;

import interface_adapter.ViewManagerModel;
import interface_adapter.book_appointment.BookAppointmentViewModel;
import interface_adapter.book_appointment.BookAppointmentState;
import interface_adapter.book_appointment.BookAppointmentController;
import interface_adapter.book_appointment.BookAppointmentViewModelListener;


import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class BookAppointmentView extends JPanel implements BookAppointmentViewModelListener {
    private final BookAppointmentViewModel bookAppointmentViewModel;

    private final JLabel errorField = new JLabel();

    private final JTextField nameField = new JTextField(15);
    private final JTextField reasonField = new JTextField(15);
    private final JTextField phoneNumberField = new JTextField(15);

    private final JButton bookAppointment = new JButton("Book Appointment");

    private BookAppointmentController bookAppointmentController = null;



    public BookAppointmentView(BookAppointmentViewModel bookAppointmentViewModel) {
        this.bookAppointmentViewModel = bookAppointmentViewModel;
//        this.bookAppointmentViewModel.addListener(this);

        JPanel namePanel = new JPanel();
        JPanel reasonPanel = new JPanel();
        JPanel phoneNumberPanel = new JPanel();
        JPanel buttonPanel = new JPanel();

        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
        namePanel.add(new JLabel("Full Name"));
        namePanel.add(nameField);
        namePanel.setMaximumSize(namePanel.getPreferredSize());
        namePanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        reasonPanel.setLayout(new BoxLayout(reasonPanel, BoxLayout.Y_AXIS));
        reasonPanel.add(new JLabel("Reason"));
        reasonPanel.add(reasonField);
        reasonPanel.setMaximumSize(reasonPanel.getPreferredSize());
        errorField.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        reasonPanel.add(errorField);
        reasonPanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        phoneNumberPanel.setLayout(new BoxLayout(phoneNumberPanel, BoxLayout.Y_AXIS));
        phoneNumberPanel.add(new JLabel("Phone Number"));
        phoneNumberPanel.add(phoneNumberField);
        phoneNumberPanel.setMaximumSize(namePanel.getPreferredSize());
        phoneNumberPanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        final JButton bookAppointment = new JButton("Book Appointment");

        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.add(bookAppointment);
        buttonPanel.setAlignmentX(JComponent.CENTER_ALIGNMENT);


        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(Box.createVerticalStrut(100));
        this.add(namePanel);
        this.add(Box.createVerticalStrut(20));
        this.add(reasonPanel);
        this.add(Box.createVerticalStrut(10));
        this.add(phoneNumberPanel);
        this.add(Box.createVerticalStrut(10));
        this.add(errorField);
        this.add(Box.createVerticalStrut(20));
        this.add(buttonPanel);

        bookAppointment.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                final BookAppointmentState state = bookAppointmentViewModel.getState();

                state.setName(nameField.getText());
                state.setReason(reasonField.getText());
                state.setPhoneNumber(phoneNumberField.getText());

                bookAppointmentViewModel.setState(state);

                bookAppointmentController.execute(state.getName(), state.getReason(), state.getPhoneNumber());

            }
        });

    }
    @Override
    public void stateChanged() {errorField.setText(bookAppointmentViewModel.getState().getErrorMessage()); }
}
