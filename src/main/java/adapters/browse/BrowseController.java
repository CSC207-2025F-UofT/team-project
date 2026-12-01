package adapters.browse;

import uses.browse.BrowseInputBoundary;
import uses.browse.BrowseInputData;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class BrowseController {
    private final BrowseInputBoundary interactor;
    private final ExecutorService executor;

    public BrowseController(BrowseInputBoundary interactor) {
        this.interactor = interactor;
        this.executor = Executors.newSingleThreadExecutor(task -> {
            Thread thread = new Thread(task, "browse-controller");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void loadFirstBlock(int blockSize) {
        executor.execute(() -> interactor.execute(new BrowseInputData(blockSize, true)));
    }

    public void loadNextBlock(int blockSize) {
        executor.execute(() -> interactor.execute(new BrowseInputData(blockSize, false)));
    }
}
