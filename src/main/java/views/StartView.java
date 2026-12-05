package views;

import interface_adapter.ViewManagerModel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.Dimension;

public class StartView extends JPanel {
    final JButton doctorSignIn = new JButton("Doctor Sign-in");
    final JButton bookAppointment = new JButton("Book an Appointment");

    private final ViewManagerModel viewManagerModel;

    public StartView(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;

        Dimension buttonSize = new Dimension(200, 30);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(Box.createVerticalStrut(125));
        this.add(doctorSignIn);
        this.add(Box.createVerticalStrut(30));
        this.add(bookAppointment);
        doctorSignIn.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        bookAppointment.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        doctorSignIn.setPreferredSize(buttonSize);
        doctorSignIn.setMaximumSize(buttonSize);
        bookAppointment.setPreferredSize(buttonSize);
        bookAppointment.setMaximumSize(buttonSize);

        doctorSignIn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewManagerModel.setState("login");
                viewManagerModel.notifyViewChanged();
            }
        });

        bookAppointment.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewManagerModel.setState("patient calendar");
                viewManagerModel.notifyViewChanged();
            }
        });

    }

}
