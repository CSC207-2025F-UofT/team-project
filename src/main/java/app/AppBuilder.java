package app;

import data_access.InMemoryUserDataAccessObject;
import entity.Cuber;
import interface_adapter.ViewManagerModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupViewModel;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.login.LoginOutputBoundary;
import use_case.signup.SignupInputBoundary;
import use_case.signup.SignupInteractor;
import use_case.signup.SignupOutputBoundary;
import view.LoggedInView;
import view.LoginView;
import view.SignupView;
import view.ViewManager;

import javax.swing.*;
import java.awt.*;

public class AppBuilder {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel views = new JPanel(cardLayout);

    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final LoginViewModel loginViewModel = new LoginViewModel();
    private final SignupViewModel signupViewModel = new SignupViewModel();

    private final InMemoryUserDataAccessObject userDataAccess = new InMemoryUserDataAccessObject();

    private LoginController loginController;
    private SignupController signupController;

    public AppBuilder() {
        // Must exist before any view is shown. It listens to viewManagerModel.
        new ViewManager(views, cardLayout, viewManagerModel);
    }

    public AppBuilder addLoginUseCase() {
        LoginOutputBoundary presenter = new LoginPresenter(loginViewModel, viewManagerModel);
        LoginInputBoundary interactor = new LoginInteractor(userDataAccess, presenter);
        loginController = new LoginController(interactor);
        return this;
    }

    public AppBuilder addSignupUseCase() {
        SignupOutputBoundary presenter =
                new SignupPresenter(signupViewModel, loginViewModel, viewManagerModel);
        SignupInputBoundary interactor = new SignupInteractor(userDataAccess, presenter);
        signupController = new SignupController(interactor);
        return this;
    }

    public AppBuilder addLoginView() {
        LoginView loginView = new LoginView(loginViewModel, loginController);
        views.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addSignupView() {
        views.add(new SignupView(signupViewModel, signupController), SignupViewModel.VIEW_NAME);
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