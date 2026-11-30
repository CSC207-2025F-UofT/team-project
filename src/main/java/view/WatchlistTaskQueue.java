package view;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Orders account reads and edits across watchlist screens, including when a screen is reopened. */
final class WatchlistTaskQueue {
    private final Map<String, CompletableFuture<Void>> pending = new HashMap<>();
    private final ExecutorService workers = Executors.newCachedThreadPool(task -> {
        Thread thread = new Thread(task, "watchlist");
        thread.setDaemon(true);
        return thread;
    });

    synchronized void execute(String username, Runnable task) {
        CompletableFuture<Void> previous = pending.getOrDefault(username, CompletableFuture.completedFuture(null));
        // An unsuccessful operation must still release the next operation for this account.
        CompletableFuture<Void> next = previous.handleAsync((result, error) -> {
            task.run();
            return null;
        }, workers);
        pending.put(username, next);
        next.whenComplete((result, error) -> removeIfFinished(username, next));
    }

    private synchronized void removeIfFinished(String username, CompletableFuture<Void> finished) {
        pending.remove(username, finished);
    }
}
