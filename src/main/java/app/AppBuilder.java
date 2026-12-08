package app;

import Battle_Folder.Entities.Board;
import Battle_Folder.Interface.BattleView;
import Battle_Folder.InterfaceAdapter.BattleController;
import Battle_Folder.InterfaceAdapter.BattlePresenter;
import Battle_Folder.InterfaceAdapter.BattleViewModel;
import Battle_Folder.UseCase.BattleInteractor;
import home.entities.CardInfoFactory;
import entity.UserFactory;
import frameworks_and_drivers.*;
import frameworks_and_drivers.data_access.GitHubAPI;
import home.entities.DisplayBoard;
import home.interface_adapter.editDecks.EnterDeckController;
import home.interface_adapter.editDecks.EnterDeckPresenter;
import home.interface_adapter.editDecks.EnterDeckViewModel;
import home.interface_adapter.queue.EnterQueueController;
import home.interface_adapter.start_game.StartGameController;
import home.interface_adapter.start_game.StartGamePresenter;
import home.socket.Client;
import home.use_case.editDeck.EditDeckInteractor;
import home.use_case.editDeck.EditDeckOutputData;
import home.use_case.queue.EnterQueueInputBoundary;
import home.use_case.queue.EnterQueueInteractor;
import home.use_case.queue.EnterQueueSocketBoundary;
import home.use_case.queue.EnterQueueSocketInteractor;
import home.use_case.start_game.StartGameInputBoundary;
import home.use_case.start_game.StartGameInteractor;
import home.use_case.start_game.StartGameOutputBoundary;
import home.views.DecksView;
import home.views.HomeView;
import interface_adapter.ViewManagerModel;
import interface_adapter.confirm_email.ConfirmEmailController;
import interface_adapter.confirm_email.ConfirmEmailPresenter;
import interface_adapter.confirm_email.ConfirmEmailViewModel;
import interface_adapter.data_access.DeckDataAccessObject;
import interface_adapter.data_access.FileAccessInterface;
import interface_adapter.data_access.UserDataAccessObject;
import interface_adapter.forgot_password.ForgotPasswordController;
import interface_adapter.forgot_password.ForgotPasswordPresenter;
import interface_adapter.forgot_password.ForgotPasswordViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.register.RegisterPresenter;
import interface_adapter.register.RegisterViewModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.register.RegisterController;
import interface_adapter.login.LoginPresenter;

import interface_adapter.reset_password.ResetPasswordController;
import interface_adapter.reset_password.ResetPasswordPresenter;
import interface_adapter.reset_password.ResetPasswordViewModel;
import use_case.UserSession;
import use_case.confirm_email.ConfirmEmailInputBoundary;
import use_case.confirm_email.ConfirmEmailInteractor;
import use_case.confirm_email.ConfirmEmailOutputBoundary;
import use_case.data_access.DeckDataAccessInterface;
import use_case.data_access.UserDataAccessInterface;
import use_case.forgot_password.ForgotPasswordInputBoundary;
import use_case.forgot_password.ForgotPasswordInteractor;
import use_case.forgot_password.ForgotPasswordOutputBoundary;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInteractor;
import use_case.password_hasher.PasswordHasher;
import use_case.register.PendingRegistration;
import use_case.register.RegisterInputBoundary;
import use_case.register.RegisterInteractor;
import use_case.register.RegisterOutputBoundary;
import use_case.login.LoginOutputBoundary;
import use_case.reset_password.ResetPasswordInputBoundary;
import use_case.reset_password.ResetPasswordInteractor;
import use_case.reset_password.ResetPasswordOutputBoundary;
import use_case.userid_hasher.UserIDHasher;
import use_case.verification.VerificationService;

import javax.swing.*;
import java.awt.*;


public class AppBuilder{

    private final JPanel mainPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    final ViewManagerModel viewManagerModel = new ViewManagerModel();
    ViewManager viewManager = new ViewManager(mainPanel, cardLayout, viewManagerModel);

    private EnterDeckViewModel enterDeckViewModel;
    private EnterDeckController enterDeckController;
    private EditDeckInteractor editDeckInteractor;
    private DecksView enterDeckView;

    private VerificationService verificationService = new VerificationService(new MailjetEmailSender());
    private PendingRegistration pendingRegistration = new PendingRegistration();
    private PasswordHasher passwordHasher = new PBKDF2Hasher();
    private UserIDHasher userIDHasher = new PBKDF2Hasher();
    private UserSession userSession = new UserSession();

    private FileAccessInterface gitHubAPI = new GitHubAPI();
    private UserFactory userFactory = new UserFactory();
    private CardInfoFactory cardInfoFactory = new CardInfoFactory();

    private UserDataAccessInterface userDataAccessObject = new UserDataAccessObject(gitHubAPI, userFactory);
    private DeckDataAccessInterface deckDataAccessObject = new DeckDataAccessObject(gitHubAPI, cardInfoFactory);


    private LoginView loginView;
    private LoginViewModel loginViewModel;

    private RegisterView registerView;
    private RegisterViewModel registerViewModel;

    private ConfirmEmailView confirmEmailView;
    private ConfirmEmailViewModel confirmEmailViewModel;

    private ForgotPasswordView forgotPasswordView;
    private ForgotPasswordViewModel forgotPasswordViewModel;

    private ResetPasswordView resetPasswordView;
    private ResetPasswordViewModel resetPasswordViewModel;

    private HomeView homeView;

    private BattleView battleView;
    private BattleViewModel battleViewModel;

    private Client client;

    public AppBuilder(){
        mainPanel.setLayout(cardLayout);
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

    public AppBuilder addResetPasswordView(){
        resetPasswordViewModel = new ResetPasswordViewModel();
        resetPasswordView = new ResetPasswordView(resetPasswordViewModel);
        mainPanel.add(resetPasswordView, ResetPasswordViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addHomeView() {
        this.homeView = new HomeView();
        mainPanel.add(homeView, HomeView.VIEW_NAME);
        return this;
    }
    public AppBuilder addEnterDeckUseCase(){
        if (userSession.getCurrentUser() == null){return this;}
        enterDeckViewModel = new EnterDeckViewModel();
        editDeckInteractor = new EditDeckInteractor(new DisplayBoard(),
                new DeckDataAccessObject(gitHubAPI, cardInfoFactory), new EnterDeckPresenter(enterDeckViewModel, viewManagerModel));
        enterDeckController = new EnterDeckController(editDeckInteractor);
        enterDeckView = new DecksView(enterDeckViewModel,
                enterDeckController, userSession.getCurrentUser().getUsername());

        return this;
    }

    public AppBuilder addBattleView() {
        this.battleViewModel = new BattleViewModel();
        BattlePresenter presenter = new BattlePresenter(this.battleViewModel);
        BattleInteractor interactor = new BattleInteractor(new Board(), presenter);
        BattleController controller = new BattleController(interactor);
        String[] cards1 = {"Skit and Biscuit", "Flint", "Eliza", "Boris", "Eir", "Heathrow"};
        String [] cards2 = {"Nathaniel", "Henry", "Jax", "Cleo", "Joey", "Melany"};
        String[] cards3 = {"Battle Training", "Chain Lightning", "Hex"};
        String[] cards4 = {"Healing Spring", "Smite", "Firebolt"};
        this.battleView = new BattleView(this.battleViewModel, controller, cards1, cards2, cards3, cards4);
        mainPanel.add(battleView, BattleViewModel.VIEW_NAME);
        return this;
    }

    public AppBuilder addLoginUseCase(){
        final LoginOutputBoundary loginPresenter = new LoginPresenter(viewManagerModel, registerViewModel,
                loginViewModel, forgotPasswordViewModel);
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
                viewManagerModel, registerViewModel, forgotPasswordViewModel);
        final ConfirmEmailInputBoundary confirmEmailInteractor = new ConfirmEmailInteractor(confirmEmailPresenter,
                verificationService, pendingRegistration, userDataAccessObject, userFactory, userSession);
        ConfirmEmailController confirmEmailController = new ConfirmEmailController(confirmEmailInteractor);
        confirmEmailView.setConfirmEmailController(confirmEmailController);
        return this;
    }


    public AppBuilder addForgotPasswordUseCase(){
        final ForgotPasswordOutputBoundary forgotPasswordPresenter = new ForgotPasswordPresenter(forgotPasswordViewModel,
                viewManagerModel);
        final ForgotPasswordInputBoundary forgotPasswordInteractor = new ForgotPasswordInteractor(forgotPasswordPresenter,
                userDataAccessObject, verificationService, userSession);
        ForgotPasswordController forgotPasswordController = new ForgotPasswordController(forgotPasswordInteractor);
        forgotPasswordView.setForgotPasswordController(forgotPasswordController);
        return this;
    }

    public AppBuilder addResetPasswordUseCase(){
        final ResetPasswordOutputBoundary resetPasswordPresenter = new ResetPasswordPresenter(resetPasswordViewModel,
                viewManagerModel, forgotPasswordViewModel);
        final ResetPasswordInputBoundary resetPasswordInteractor = new ResetPasswordInteractor(resetPasswordPresenter,
                passwordHasher, userDataAccessObject, userSession);
        ResetPasswordController resetPasswordController = new ResetPasswordController(resetPasswordInteractor);
        resetPasswordView.setResetPasswordController(resetPasswordController);
        return this;
    }


    public AppBuilder addStartGameUseCase(Client client) {
        this.client = client;
        final StartGameOutputBoundary startGamePresenter = new StartGamePresenter(viewManagerModel, battleViewModel);
        final StartGameInputBoundary startGameInteractor = new StartGameInteractor(startGamePresenter);
        StartGameController startGameController = new StartGameController(startGameInteractor);
        client.setStartGameController(startGameController);
        client.listenForMessages();
        return this;
    }

    public AppBuilder addEnterQueueUseCase() {
        final EnterQueueSocketBoundary socketInteractor = new EnterQueueSocketInteractor(this.client);
        final EnterQueueInputBoundary interactor = new EnterQueueInteractor(socketInteractor);
        final EnterQueueController controller = new EnterQueueController(interactor);
        this.homeView.addEnterQueueUseCase(controller);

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