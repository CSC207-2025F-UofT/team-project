package app;

import data_access.InMemoryUserDataAccessObject;
import entity.Cuber;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import view.LoggedInView;
import view.LoginView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;

public class AppBuilder {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel views = new JPanel(cardLayout);

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final LoginViewModel loginViewModel = new LoginViewModel();

    private final InMemoryUserDataAccessObject userDataAccess = new InMemoryUserDataAccessObject();

    private LoginController loginController;

    public AppBuilder() {
        // Must exist before any view is shown. It listens to viewManagerModel.
        new ViewManager(views, cardLayout, viewManagerModel);
    }

    /** TEMPORARY: lets you test login before Sign Up exists. Delete once Sign Up works. */
    public AppBuilder addDemoUser() {
        userDataAccess.save(new Cuber("demo", "password123"));
        return this;
    }

    public AppBuilder addLoginUseCase() {
        LoginOutputBoundary presenter = new LoginPresenter(loginViewModel, viewManagerModel);
        LoginInputBoundary interactor = new LoginInteractor(userDataAccess, presenter);
        loginController = new LoginController(interactor);
        return this;
    }

    public AppBuilder addLoginView() {
        LoginView loginView = new LoginView(loginViewModel, loginController);
        views.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoggedInView() {
        views.add(new LoggedInView(), LoggedInView.VIEW_NAME);
        return this;
    }

    public JFrame build() {
        JFrame frame = new JFrame("CUBLE");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(views);
        frame.setSize(400, 300);
        frame.setLocationRelativeTo(null);

        viewManagerModel.setActiveView(LoginViewModel.VIEW_NAME);
        return frame;
    }
}