package view;

import java.awt.BorderLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import data_access.InMemoryUserDataAccessObject;
import data_access.InMemoryUserSession;
import data_access.Pbkdf2PasswordHasher;
import entity.User;
import interface_adapter.home.HomeViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInteractor;
import java.nio.file.Path;
import data_access.FileUserDataAccessObject;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import use_case.signup.SignupInteractor;

/**
 * Runs a standalone login/logout demonstration.
 */
public class AuthenticationPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(AuthenticationPreview::createWindow);
    }

    private static void createWindow() {
        FileUserDataAccessObject users = new FileUserDataAccessObject(
                Path.of("local_data", "auth-preview", "users.csv"));
        Pbkdf2PasswordHasher hasher = new Pbkdf2PasswordHasher();

        if (users.findByEmail("demo@example.com") == null) {
            users.save(new User(
                    "demo-user",
                    "Demo User",
                    "demo@example.com",
                    hasher.hash("DemoPassword123")));
        }

        LoginViewModel loginViewModel = new LoginViewModel();
        HomeViewModel homeViewModel = new HomeViewModel();
        ViewManagerModel viewManagerModel = new ViewManagerModel();

        LoginPresenter loginPresenter = new LoginPresenter(
                loginViewModel, homeViewModel, viewManagerModel, users);

        LoginInteractor loginInteractor = new LoginInteractor(
                users, hasher, users, loginPresenter);

        LoginController loginController =
                new LoginController(loginInteractor);

        LogoutPresenter logoutPresenter = new LogoutPresenter(
                loginViewModel, homeViewModel, viewManagerModel);


        LogoutInteractor logoutInteractor =
                new LogoutInteractor(users, logoutPresenter);
        LogoutController logoutController =
                new LogoutController(logoutInteractor);

        LoginView loginView =
                new LoginView(loginViewModel, loginController);
        SignupViewModel signupViewModel = new SignupViewModel();

        SignupPresenter signupPresenter = new SignupPresenter(
                signupViewModel,
                loginViewModel,
                viewManagerModel
        );

        SignupInteractor signupInteractor = new SignupInteractor(
                users,
                hasher,
                signupPresenter
        );

        SignupController signupController =
                new SignupController(signupInteractor);

        SignupView signupView = new SignupView(
                signupViewModel,
                signupController,
                viewManagerModel
        );

        loginView.setSignupAction(() -> {
            signupViewModel.getState().setErrorMessage("");
            signupViewModel.notifyStateChanged();
            viewManagerModel.setState(SignupViewModel.VIEW_NAME);
            viewManagerModel.notifyViewChanged();
        });


        // A temporary home page for testing, not the team's HomeView.
        JPanel homePanel = new JPanel(new BorderLayout(10, 10));
        JLabel greetingLabel = new JLabel();
        JButton logoutButton = new JButton("Log Out");

        homePanel.add(greetingLabel, BorderLayout.CENTER);
        homePanel.add(logoutButton, BorderLayout.SOUTH);

        homeViewModel.addListener(() -> {
            User user = homeViewModel.getState().getUser();
            greetingLabel.setText(
                    user == null
                            ? ""
                            : "Hello, " + user.getDisplayName() + "!");
        });

        logoutButton.addActionListener(event -> {
            int choice = JOptionPane.showConfirmDialog(
                    homePanel,
                    "Are you sure you want to log out?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                logoutController.execute();
                greetingLabel.setText("");
            }
        });

        AuthenticationViewManager viewManager =
                new AuthenticationViewManager(viewManagerModel);

        viewManager.addView(LoginViewModel.VIEW_NAME, loginView);
        viewManager.addView(SignupViewModel.VIEW_NAME, signupView);
        viewManager.addView(HomeViewModel.VIEW_NAME, homePanel);

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        JFrame frame = new JFrame("Login / Logout Preview");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setContentPane(viewManager);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}