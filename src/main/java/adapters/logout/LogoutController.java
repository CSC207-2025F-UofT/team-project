package adapters.logout;

import uses.logout.LogoutInputBoundary;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public final class LogoutController {
    private final LogoutInputBoundary interactor;
    private final Executor executor;

    public LogoutController(LogoutInputBoundary interactor) {
        // Logging out saves to the database, so it runs off the Event Dispatch Thread.
        this(interactor, Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "logout-controller");
            thread.setDaemon(true);
            return thread;
        }));
    }

    LogoutController(LogoutInputBoundary interactor, Executor executor) {
        this.interactor = interactor;
        this.executor = executor;
    }

    public void execute() {
        executor.execute(interactor::execute);
    }
}
