package view;
//TESTING YJ 4

import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;

import javax.swing.*;

public class LoggedInView extends JPanel implements LoggedInViewModelListener {
    private final LoggedInViewModel loggedInViewModel;
    private final JLabel welcomeLabel = new JLabel();
    private LogoutController logoutController;

    public LoggedInView(LoggedInViewModel loggedInViewModel){
        this.loggedInViewModel = loggedInViewModel;
        loggedInViewModel.addListener(this);

        final JButton logout = new JButton("Logout");

        logout.addActionListener(evt -> logoutController.execute());

        this.add(welcomeLabel);
        this.add(logout);
    }

    @Override
    public void stateChanged() {
        welcomeLabel.setText("Welcome, " + loggedInViewModel.getState().getUsername());
    }

    public void setLogoutController(LogoutController logoutController){
        this.logoutController = logoutController;
    }

}
