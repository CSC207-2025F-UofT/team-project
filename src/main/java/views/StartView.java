package views;

import interface_adapter.ViewManagerModel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StartView extends JPanel {
    final JButton doctorSignIn = new JButton("Doctor Sign-in");
    final JButton bookAppointment = new JButton("Book an Appointment");

    private final ViewManagerModel viewManagerModel;

    public StartView(ViewManagerModel viewManagerModel) {
        this.viewManagerModel = viewManagerModel;

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(Box.createVerticalStrut(100));
        this.add(doctorSignIn);
        this.add(Box.createVerticalStrut(30));
        this.add(bookAppointment);

        doctorSignIn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewManagerModel.setState("login");
                viewManagerModel.notifyViewChanged();
            }
        });

    }

}
