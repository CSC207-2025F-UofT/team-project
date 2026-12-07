package adapters.saveUser;

import uses.saveUser.SaveUserInputBoundary;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Controller for the save use case, which writes the logged-in user's collections to the database:
 * turns the view's request into input data.
 */
public final class SaveUserController {
    private final SaveUserInputBoundary interactor;
    private final Executor executor;

    public SaveUserController(SaveUserInputBoundary interactor) {
        // Saving reaches the database, so it runs off the Event Dispatch Thread.
        this(interactor, Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "save-user-controller");
            thread.setDaemon(true);
            return thread;
        }));
    }

    SaveUserController(SaveUserInputBoundary interactor, Executor executor) {
        this.interactor = interactor;
        this.executor = executor;
    }

    public void execute() {
        executor.execute(interactor::execute);
    }
}
