package app;

import entity.UserFactory;
import frameworks_and_drivers.*;
import frameworks_and_drivers.data_access.GitHubAPI;
import interface_adapter.ViewManagerModel;
import interface_adapter.confirm_email.ConfirmEmailController;
import interface_adapter.confirm_email.ConfirmEmailPresenter;
import interface_adapter.confirm_email.ConfirmEmailViewModel;
import interface_adapter.data_access.FileAccessInterface;
import interface_adapter.data_access.UserDataAccessObject;
import interface_adapter.forgot_password.ForgotPasswordViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.register.RegisterPresenter;
import interface_adapter.register.RegisterViewModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.register.RegisterController;
import interface_adapter.login.LoginPresenter;

import use_case.confirm_email.ConfirmEmailInputBoundary;
import use_case.confirm_email.ConfirmEmailInteractor;
import use_case.confirm_email.ConfirmEmailOutputBoundary;
import use_case.data_access.UserDataAccessInterface;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.password_hasher.PasswordHasher;
import use_case.register.PendingRegistration;
import use_case.register.RegisterInputBoundary;
import use_case.register.RegisterInteractor;
import use_case.register.RegisterOutputBoundary;
import use_case.login.LoginOutputBoundary;
import use_case.userid_hasher.UserIDHasher;
import use_case.verification.VerificationService;

import javax.swing.*;
import java.awt.*;


public class AppBuilder{

    private final JPanel mainPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(mainPanel, cardLayout, viewManagerModel);

    private VerificationService verificationService = new VerificationService(new MailjetEmailSender());
    private PendingRegistration pendingRegistration = new PendingRegistration();
    private PasswordHasher passwordHasher = new PBKDF2Hasher();
    private UserIDHasher userIDHasher = new PBKDF2Hasher();

    private FileAccessInterface gitHubAPI = new GitHubAPI();
    private UserFactory userFactory = new UserFactory();

    private UserDataAccessInterface userDataAccessObject = new UserDataAccessObject(gitHubAPI, userFactory);


    private LoginView loginView;
    private LoginViewModel loginViewModel;

    private RegisterView registerView;
    private RegisterViewModel registerViewModel;

    private ConfirmEmailView confirmEmailView;
    private ConfirmEmailViewModel confirmEmailViewModel;

    private ForgotPasswordView forgotPasswordView;
    private ForgotPasswordViewModel forgotPasswordViewModel;

    public AppBuilder(){
        mainPanel.setLayout(cardLayout);
    }

    public AppBuilder addTempView(){
        mainPanel.add(new JPanel(), "after main");
        mainPanel.add(new JPanel(), "after confirmEmail");
        return this;
    }

    public AppBuilder addLoginView(){
        loginViewModel = new LoginViewModel();
        this.loginView = new LoginView(loginViewModel);
        mainPanel.add(loginView, LoginViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addRegisterView(){
        registerViewModel = new RegisterViewModel();
        this.registerView = new RegisterView(registerViewModel);
        mainPanel.add(registerView, RegisterViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addConfirmEmailView(){
        confirmEmailViewModel = new ConfirmEmailViewModel();
        this.confirmEmailView = new ConfirmEmailView(confirmEmailViewModel);
        mainPanel.add(confirmEmailView, confirmEmailViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addForgotPasswordView(){
        forgotPasswordViewModel = new ForgotPasswordViewModel();
        this.forgotPasswordView = new ForgotPasswordView(forgotPasswordViewModel);
        mainPanel.add(forgotPasswordView, forgotPasswordViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginUseCase(){
        final LoginOutputBoundary loginPresenter = new LoginPresenter(viewManagerModel, registerViewModel,  loginViewModel);
        final LoginInputBoundary loginInteractor = new LoginInteractor(loginPresenter, userDataAccessObject, passwordHasher);

        final LoginController loginController = new LoginController(loginInteractor);
        loginView.setLoginController(loginController);
        return this;
    }

    public AppBuilder addRegisterUseCase(){
        final RegisterOutputBoundary registerPresenter = new RegisterPresenter(registerViewModel, viewManagerModel);
        final RegisterInputBoundary registerInteractor = new RegisterInteractor(registerPresenter, verificationService,
                pendingRegistration, passwordHasher, userIDHasher, userDataAccessObject);
        RegisterController registerController = new RegisterController(registerInteractor);
        registerView.setRegisterController(registerController);
        return this;
    }

    public AppBuilder addConfirmEmailUseCase(){
        final ConfirmEmailOutputBoundary confirmEmailPresenter = new ConfirmEmailPresenter(confirmEmailViewModel,
                viewManagerModel, registerViewModel);
        final ConfirmEmailInputBoundary confirmEmailInteractor = new ConfirmEmailInteractor(confirmEmailPresenter,
                verificationService, pendingRegistration, userDataAccessObject, userFactory);
        ConfirmEmailController confirmEmailController = new ConfirmEmailController(confirmEmailInteractor);
        confirmEmailView.setConfirmEmailController(confirmEmailController);
        return this;
    }

    public JFrame build() {
        final JFrame application = new JFrame("");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        application.add(mainPanel);

        viewManagerModel.setState(LoginViewModel.VIEW_NAME);
        viewManagerModel.notifyViewChanged();

        return application;
    }
}