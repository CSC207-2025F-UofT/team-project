package app;

import data_access.FileUserDataAccessObject;
import entity.UserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.logout.LogoutPresenter;
import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupPresenter;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.function.Consumer;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import use_case.PasswordService;
import use_case.login.LoginInteractor;
import use_case.logout.LogoutInteractor;
import use_case.signup.SignupInteractor;
import view.FontScaleManager;
import view.LoggedInView;
import view.LoginView;
import view.SignupView;
import view.ViewManager;


/**
 * Connects the account screens and provides the workspace for the signed-in user.
 * The account screens and navigation adapt the course's
 * <a href="https://github.com/CSC207-2026F-UofT/ca-login">Clean Architecture login lab</a>.
 */
public final class AccountAppBuilder {
    private final JPanel screens = new JPanel(new CardLayout());
    private final FontScaleManager fontScaleManager = new FontScaleManager();

    public AccountAppBuilder(FileUserDataAccessObject users, PasswordService passwords) {
        this(users, passwords, null, username -> {
        });
    }

    public AccountAppBuilder(FileUserDataAccessObject users, PasswordService passwords,
                             JComponent workspace, Consumer<String> onSessionChanged) {
        ViewManagerModel navigation = new ViewManagerModel();
        new ViewManager(screens, (CardLayout) screens.getLayout(), navigation);
        LoginViewModel loginModel = new LoginViewModel();
        SignupViewModel signupModel = new SignupViewModel();
        LoggedInViewModel signedInModel = new LoggedInViewModel();

        LoginView login =
                new LoginView(
                        loginModel,
                        () -> {
                            loginModel.setState(new LoginState());
                            loginModel.notifyStateChanged();
                            signupModel.setState(new SignupState());
                            signupModel.notifyStateChanged();
                            navigation.setState(SignupViewModel.VIEW_NAME);
                            navigation.notifyViewChanged();
                        });
        SignupView signup = new SignupView(signupModel);
        LoggedInView signedIn = new LoggedInView(signedInModel, workspace, () -> {
            onSessionChanged.accept(users.getCurrentUsername());
            fontScaleManager.applyCurrentScale(screens);
        });

        login.setLoginController(
                new LoginController(
                        new LoginInteractor(
                                users, new LoginPresenter(navigation, signedInModel, loginModel), passwords)));
        signup.setSignupController(
                new SignupController(
                        new SignupInteractor(
                                users,
                                new SignupPresenter(navigation, signupModel, loginModel),
                                new UserFactory(),
                                passwords)));
        signedIn.setLogoutController(
                new LogoutController(
                        new LogoutInteractor(
                                users, new LogoutPresenter(navigation, signedInModel, loginModel))));

        login.setName("screen.login");
        signup.setName("screen.signup");
        signedIn.setName("screen.session");
        screens.add(login, LoginViewModel.VIEW_NAME);
        screens.add(signup, SignupViewModel.VIEW_NAME);
        screens.add(signedIn, LoggedInViewModel.VIEW_NAME);
        screens.setPreferredSize(workspace == null ? new Dimension(620, 480) : new Dimension(1000, 700));
        navigation.setState(LoginViewModel.VIEW_NAME);
        navigation.notifyViewChanged();
    }

    /**
     * Also lets tests exercise real Swing forms without creating an OS window.
     */
    public JPanel buildPanel() {
        return screens;
    }

    /**
     * Attaches the accessibility Settings menu bar to the application frame.
     */
    public void attachMenuBar(JFrame frame) {
        frame.setJMenuBar(fontScaleManager.createMenuBar(frame));
    }

    public JFrame build() {
        JFrame frame = new JFrame("Research Paper Manager");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        attachMenuBar(frame);
        frame.setContentPane(screens);
        frame.pack();
        frame.setMinimumSize(frame.getSize());
        frame.setLocationRelativeTo(null);
        return frame;
    }
}
