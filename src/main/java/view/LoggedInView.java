package view;

import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;

import javax.swing.*;
import java.awt.*;

public class LoggedInView extends JPanel implements LoggedInViewModelListener {
    private final JButton logoutButton = new JButton("Log out");

    public LoggedInView(LoggedInViewModel viewModel, LogoutController logoutController) {
        viewModel.addListener(this);

        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);

        c.gridy = 1;
        add(logoutButton, c);

        logoutButton.addActionListener(e -> logoutController.execute());
    }

    @Override
    public void loggedInStateChanged(LoggedInState state) {
        String name = state.getUsername();
    }
}