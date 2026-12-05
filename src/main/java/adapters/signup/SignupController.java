package adapters.signup;

import uses.signup.SignupInputBoundary;
import uses.signup.SignupInputData;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SignupController {
    private final SignupInputBoundary inputBoundary;

    // Sign-up reaches the database, so it runs off the Event Dispatch Thread.
    private final ExecutorService executor = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "signup-controller");
        thread.setDaemon(true);
        return thread;
    });

    public SignupController(SignupInputBoundary inputBoundary) {
        this.inputBoundary = inputBoundary;
    }

    public void execute(String username, String password, String repeatPassword) {
        SignupInputData inputData = new SignupInputData(username, password, repeatPassword);
        executor.execute(() -> inputBoundary.execute(inputData));
    }
}