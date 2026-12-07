package adapters.login;

import uses.login.LoginInputBoundary;
import uses.login.LoginInputData;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Controller for the log-in use case, which checks a username and password and starts the user's
 * session: turns the view's request into input data.
 */
public class LoginController {
    private final LoginInputBoundary interactor;
    private final Executor executor;

    public LoginController(LoginInputBoundary boundary) {
        // Log-in reaches the database, so it runs off the Event Dispatch Thread.
        this(boundary, Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "login-controller");
            thread.setDaemon(true);
            return thread;
        }));
    }

    LoginController(LoginInputBoundary boundary, Executor executor) {
        this.interactor = boundary;
        this.executor = executor;
    }

    public void execute(String username, String password) {
        LoginInputData data = new LoginInputData(username, password);
        executor.execute(() -> interactor.execute(data));
    }
}
