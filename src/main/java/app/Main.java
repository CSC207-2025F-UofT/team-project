package app;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import data_access.MongoUserDataAccessObject;
import entity.User;
import use_case.login.LoginInteractor;
import use_case.signup.SignupInteractor;
import views.LandingView;
import views.LoginView;
import views.MapView;

import javax.swing.*;
import java.awt.*;

/** Builds the app (database -> data access -> use cases -> views) and switches between screens. */
public class Main {
    private static final String DATABASE_NAME = "StravaClone"; // MongoDB names are case-sensitive
    private static final String APP_NAME = "StravaClone";

    private final JFrame frame = new JFrame(APP_NAME);
    private final SignupInteractor signupInteractor;
    private final LoginInteractor loginInteractor;

    private Main(SignupInteractor signupInteractor, LoginInteractor loginInteractor) {
        this.signupInteractor = signupInteractor;
        this.loginInteractor = loginInteractor;
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    }

    public static void main(String[] args) {
        String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.isBlank()) {
            System.err.println("MONGODB_URI is not set. Add it to your run configuration's environment variables.");
            return;
        }

        MongoClient client = MongoClients.create(uri);
        MongoUserDataAccessObject userDataAccess =
                new MongoUserDataAccessObject(client.getDatabase(DATABASE_NAME));
        SignupInteractor signupInteractor = new SignupInteractor(userDataAccess);
        LoginInteractor loginInteractor = new LoginInteractor(userDataAccess);

        SwingUtilities.invokeLater(() -> {
            Main app = new Main(signupInteractor, loginInteractor);
            app.showLogin();
            app.frame.setVisible(true);
        });
    }

    /** Screen 1: sign up / log in. A successful login goes to the landing page. */
    private void showLogin() {
        frame.setTitle(APP_NAME);
        show(new LoginView(signupInteractor, loginInteractor, this::showLanding));
    }

    /** Screen 2: the landing page for a logged-in user. */
    private void showLanding(User user) {
        frame.setTitle(APP_NAME + " - " + user.username());
        show(new LandingView(user, () -> showMap(user), this::showLogin));
    }

    /** Screen 3: Atilla's map, with a Back button that returns to the landing page. */
    private void showMap(User user) {
        JButton backButton = new JButton("Back");
        backButton.addActionListener(e -> showLanding(user));
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topBar.add(backButton);

        JPanel screen = new JPanel(new BorderLayout());
        screen.add(topBar, BorderLayout.NORTH);
        screen.add(new MapView(), BorderLayout.CENTER);
        show(screen);
    }

    /** Replaces whatever is in the window with the given screen. */
    private void show(JPanel screen) {
        frame.setContentPane(screen);
        frame.pack();
        frame.setLocationRelativeTo(null);
    }
}
