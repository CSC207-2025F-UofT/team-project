package View.Exercise_Views;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Serializes exercise API calls off the Swing Event Dispatch Thread. */
public final class ExerciseApiWorker {
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "exercise-api");
        thread.setDaemon(true);
        return thread;
    });

    private ExerciseApiWorker() { }

    public static void execute(Runnable task) {
        WORKER.execute(task);
    }
}

